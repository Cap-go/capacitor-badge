import Foundation
import UserNotifications

public struct BadgeConfig {
    public let persist: Bool
    public let autoClear: Bool

    public init(persist: Bool = true, autoClear: Bool = false) {
        self.persist = persist
        self.autoClear = autoClear
    }
}

public enum BadgeError: LocalizedError {
    case negativeCount

    public var errorDescription: String? {
        switch self {
        case .negativeCount:
            return "count must be greater than or equal to 0."
        }
    }
}

@objc public class Badge: NSObject {
    public static let storageKey = "capgo.badge.count"

    private let config: BadgeConfig
    private let userDefaults: UserDefaults
    private let badgeApplier: (Int, @escaping (Error?) -> Void) -> Void
    private let lock = NSLock()
    private var currentCount: Int

    public init(
        config: BadgeConfig = BadgeConfig(),
        userDefaults: UserDefaults = .standard,
        badgeApplier: ((Int, @escaping (Error?) -> Void) -> Void)? = nil
    ) {
        self.config = config
        self.userDefaults = userDefaults
        self.badgeApplier = badgeApplier ?? { count, completion in
            UNUserNotificationCenter.current().setBadgeCount(count, withCompletionHandler: completion)
        }
        if config.persist, userDefaults.object(forKey: Badge.storageKey) != nil {
            self.currentCount = max(0, userDefaults.integer(forKey: Badge.storageKey))
        } else {
            self.currentCount = 0
        }
        super.init()
    }

    public func get() -> Int {
        lock.lock()
        defer { lock.unlock() }
        return currentCount
    }

    public func set(count: Int, completion: @escaping (Error?) -> Void) {
        guard count >= 0 else {
            completion(BadgeError.negativeCount)
            return
        }

        badgeApplier(count) { [weak self] error in
            if let error = error {
                completion(error)
                return
            }
            self?.storeCount(count)
            completion(nil)
        }
    }

    public func increase(completion: @escaping (Error?) -> Void) {
        let nextCount = get() + 1
        set(count: nextCount, completion: completion)
    }

    public func decrease(completion: @escaping (Error?) -> Void) {
        let current = get()
        let nextCount = current > 0 ? current - 1 : 0
        set(count: nextCount, completion: completion)
    }

    public func clear(completion: @escaping (Error?) -> Void) {
        set(count: 0, completion: completion)
    }

    public func restoreBadgeIfNeeded() {
        if config.autoClear {
            clear { _ in }
        } else if config.persist, userDefaults.object(forKey: Badge.storageKey) != nil {
            let saved = get()
            badgeApplier(saved) { _ in }
        }
    }

    public func handleDidBecomeActive() {
        guard config.autoClear else {
            return
        }
        clear { _ in }
    }

    public func isSupported() -> Bool {
        return true
    }

    public func checkPermissions(completion: @escaping (String) -> Void) {
        UNUserNotificationCenter.current().getNotificationSettings { settings in
            let state: String
            switch settings.authorizationStatus {
            case .authorized, .provisional, .ephemeral:
                state = settings.badgeSetting == .disabled ? "denied" : "granted"
            case .denied:
                state = "denied"
            case .notDetermined:
                state = "prompt"
            @unknown default:
                state = "prompt"
            }
            completion(state)
        }
    }

    public func requestPermissions(completion: @escaping (String?, Error?) -> Void) {
        UNUserNotificationCenter.current().requestAuthorization(options: [.badge]) { [weak self] _, error in
            if let error = error {
                completion(nil, error)
                return
            }
            self?.checkPermissions { state in
                completion(state, nil)
            }
        }
    }

    private func storeCount(_ count: Int) {
        lock.lock()
        currentCount = count
        if config.persist {
            userDefaults.set(count, forKey: Badge.storageKey)
        }
        lock.unlock()
    }
}
