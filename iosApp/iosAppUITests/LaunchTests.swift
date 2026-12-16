import XCTest

final class LaunchTests: XCTestCase {
    @MainActor
    func testEnglishLoginAndGuest() {
        checkLaunch(
            language: "en", locale: "en_US",
            signIn: "Sign in", register: "Create account", reset: "Forgot password?",
            google: "Sign in with Google", vk: "Sign in with VK",
            browse: "Browse routes without signing in", guest: "Guest"
        )
    }

    @MainActor
    func testRussianLoginAndGuest() {
        checkLaunch(
            language: "ru", locale: "ru_RU",
            signIn: "Войти", register: "Создать аккаунт", reset: "Забыли пароль?",
            google: "Войти через Google", vk: "Войти через VK",
            browse: "Смотреть маршруты без входа", guest: "Гость"
        )
    }

    @MainActor
    private func checkLaunch(
        language: String, locale: String,
        signIn: String, register: String, reset: String,
        google: String, vk: String, browse: String, guest: String
    ) {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launchArguments = ["-AppleLanguages", "(\(language))", "-AppleLocale", locale]
        app.launch()
        defer { app.terminate() }

        XCTAssertTrue(app.buttons[signIn].waitForExistence(timeout: 30), app.debugDescription)
        capture("login-\(language)")
        XCTAssertTrue(app.buttons[register].exists)
        XCTAssertTrue(app.buttons[reset].exists)

        let browseButton = app.buttons[browse]
        if !browseButton.isHittable { app.swipeUp() }
        XCTAssertTrue(app.buttons[vk].exists)
        XCTAssertTrue(app.buttons[google].exists)
        XCTAssertFalse(app.buttons[google].isEnabled)
        XCTAssertTrue(browseButton.isHittable)
        browseButton.tap()

        XCTAssertTrue(app.staticTexts[guest].waitForExistence(timeout: 10), app.debugDescription)
        XCTAssertEqual(app.state, .runningForeground)
        capture("guest-\(language)")
    }

    @MainActor
    private func capture(_ name: String) {
        let attachment = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
