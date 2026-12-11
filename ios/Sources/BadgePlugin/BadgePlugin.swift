import Foundation
import UIKit
import Capacitor

@objc(BadgePlugin)
public class BadgePlugin: CAPPlugin, CAPBridgedPlugin {
    private let pluginVersion: String = "9.0.0"

    public let identifier = "BadgePlugin"
    public let jsName = "Badge"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "get", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "set", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "increase", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "decrease", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "clear", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isSupported", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "getPluginVersion", returnType: CAPPluginReturnPromise)
    ]

    private var implementation = Badge()
    private var didBecomeActiveObserver: NSObjectProtocol?

    override public func load() {
        let persist = getConfig().getBoolean("persist", true)
        let autoClear = getConfig().getBoolean("autoClear", false)
        let config = BadgeConfig(persist: persist, autoClear: autoClear)
        implementation = Badge(config: config)
        implementation.restoreBadgeIfNeeded()

        if autoClear {
            didBecomeActiveObserver = NotificationCenter.default.addObserver(
                forName: UIApplication.didBecomeActiveNotification,
                object: nil,
                queue: .main
            ) { [weak self] _ in
                self?.implementation.handleDidBecomeActive()
            }
        }
    }

    deinit {
        if let observer = didBecomeActiveObserver {
            NotificationCenter.default.removeObserver(observer)
        }
    }

    @objc func get(_ call: CAPPluginCall) {
        call.resolve([
            "count": implementation.get()
        ])
    }

    @objc func set(_ call: CAPPluginCall) {
        guard let count = call.getInt("count") else {
            call.reject("count must be provided.")
            return
        }
        guard count >= 0 else {
            call.reject("count must be greater than or equal to 0.")
            return
        }

        implementation.set(count: count) { error in
            if let error = error {
                call.reject(error.localizedDescription)
                return
            }
            call.resolve()
        }
    }

    @objc func increase(_ call: CAPPluginCall) {
        implementation.increase { error in
            if let error = error {
                call.reject(error.localizedDescription)
                return
            }
            call.resolve()
        }
    }

    @objc func decrease(_ call: CAPPluginCall) {
        implementation.decrease { error in
            if let error = error {
                call.reject(error.localizedDescription)
                return
            }
            call.resolve()
        }
    }

    @objc func clear(_ call: CAPPluginCall) {
        implementation.clear { error in
            if let error = error {
                call.reject(error.localizedDescription)
                return
            }
            call.resolve()
        }
    }

    @objc func isSupported(_ call: CAPPluginCall) {
        call.resolve([
            "isSupported": implementation.isSupported()
        ])
    }

    @objc override public func checkPermissions(_ call: CAPPluginCall) {
        implementation.checkPermissions { state in
            call.resolve([
                "display": state
            ])
        }
    }

    @objc override public func requestPermissions(_ call: CAPPluginCall) {
        implementation.requestPermissions { state, error in
            if let error = error {
                call.reject(error.localizedDescription)
                return
            }
            call.resolve([
                "display": state ?? "prompt"
            ])
        }
    }

    @objc func getPluginVersion(_ call: CAPPluginCall) {
        call.resolve([
            "version": self.pluginVersion
        ])
    }
}
