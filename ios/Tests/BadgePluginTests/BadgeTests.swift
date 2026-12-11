import XCTest
@testable import BadgePlugin

class BadgeTests: XCTestCase {
    private var suiteName = ""
    private var userDefaults = UserDefaults.standard

    override func setUp() {
        super.setUp()
        suiteName = "app.capgo.badge.tests.\(UUID().uuidString)"
        userDefaults = UserDefaults(suiteName: suiteName) ?? .standard
    }

    override func tearDown() {
        userDefaults.removePersistentDomain(forName: suiteName)
        super.tearDown()
    }

    func testSetIncreaseDecreaseAndClear() {
        var appliedCounts: [Int] = []
        let badge = Badge(
            config: BadgeConfig(persist: true, autoClear: false),
            userDefaults: userDefaults,
            badgeApplier: { count, completion in
                appliedCounts.append(count)
                completion(nil)
            }
        )

        XCTAssertEqual(badge.get(), 0)

        let setExp = expectation(description: "set")
        badge.set(count: 3) { error in
            XCTAssertNil(error)
            setExp.fulfill()
        }
        wait(for: [setExp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 3)

        let incExp = expectation(description: "increase")
        badge.increase { error in
            XCTAssertNil(error)
            incExp.fulfill()
        }
        wait(for: [incExp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 4)

        let decExp = expectation(description: "decrease")
        badge.decrease { error in
            XCTAssertNil(error)
            decExp.fulfill()
        }
        wait(for: [decExp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 3)

        let clearExp = expectation(description: "clear")
        badge.clear { error in
            XCTAssertNil(error)
            clearExp.fulfill()
        }
        wait(for: [clearExp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 0)

        let decAtZeroExp = expectation(description: "decrease at zero")
        badge.decrease { error in
            XCTAssertNil(error)
            decAtZeroExp.fulfill()
        }
        wait(for: [decAtZeroExp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 0)

        XCTAssertEqual(appliedCounts, [3, 4, 3, 0, 0])
    }

    func testPersistenceAcrossInstances() {
        let first = Badge(
            config: BadgeConfig(persist: true, autoClear: false),
            userDefaults: userDefaults,
            badgeApplier: { _, completion in completion(nil) }
        )
        let exp = expectation(description: "persist")
        first.set(count: 7) { error in
            XCTAssertNil(error)
            exp.fulfill()
        }
        wait(for: [exp], timeout: 2.0)

        let second = Badge(
            config: BadgeConfig(persist: true, autoClear: false),
            userDefaults: userDefaults,
            badgeApplier: { _, completion in completion(nil) }
        )
        XCTAssertEqual(second.get(), 7)

        let nonPersisting = Badge(
            config: BadgeConfig(persist: false, autoClear: false),
            userDefaults: userDefaults,
            badgeApplier: { _, completion in completion(nil) }
        )
        XCTAssertEqual(nonPersisting.get(), 0)
    }

    func testRejectsNegativeCount() {
        let badge = Badge(
            config: BadgeConfig(persist: false, autoClear: false),
            userDefaults: userDefaults,
            badgeApplier: { _, completion in completion(nil) }
        )
        let exp = expectation(description: "negative")
        badge.set(count: -1) { error in
            XCTAssertNotNil(error)
            exp.fulfill()
        }
        wait(for: [exp], timeout: 2.0)
        XCTAssertEqual(badge.get(), 0)
    }

    func testIsSupported() {
        let badge = Badge()
        XCTAssertTrue(badge.isSupported())
    }
}
