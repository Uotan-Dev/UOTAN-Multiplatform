import SwiftUI
import ComposeApp

@main
struct iOSApp: App {

    /// 应用启动时注入 Swift 侧系统 Keychain Token 存储实现
    init() {
        BearerTokensStorage.shared.installStore(customStore: KeychainTokenStore())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
