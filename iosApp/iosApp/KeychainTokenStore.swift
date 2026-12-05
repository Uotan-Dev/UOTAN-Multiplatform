import Foundation
import Security
import ComposeApp

/// 基于 iOS 系统 Keychain 的 Token 底层键值存储实现, 供 Kotlin iosMain 桥接调用
final class KeychainTokenStore: NSObject, IosTokenKeyValueStore {

    // Keychain 服务标识
    private let service = "com.gustate.uotan.uotan_multiplatform.bearer_tokens"

    /// 读取指定键对应的 UTF-8 字符串
    /// - Parameter key: Keychain 账户键名
    /// - Returns: 读取到的字符串, 不存在或读取失败时返回 nil
    func getString(key: String) -> String? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]

        var item: CFTypeRef?
        let status = SecItemCopyMatching(query as CFDictionary, &item)
        guard status == errSecSuccess, let data = item as? Data else {
            return nil
        }
        return String(data: data, encoding: .utf8)
    }

    /// 写入或原子更新指定键对应的 UTF-8 字符串
    /// - Parameters:
    ///   - key: Keychain 账户键名
    ///   - value: 待保存的字符串
    func putString(key: String, value: String) {
        let data = Data(value.utf8)
        let addQuery: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key,
            kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
            kSecValueData as String: data
        ]

        // 优先尝试新增条目, 已存在时执行原子覆盖更新
        let status = SecItemAdd(addQuery as CFDictionary, nil)
        if status == errSecDuplicateItem {
            let matchQuery: [String: Any] = [
                kSecClass as String: kSecClassGenericPassword,
                kSecAttrService as String: service,
                kSecAttrAccount as String: key
            ]
            let updateAttrs: [String: Any] = [
                kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
                kSecValueData as String: data
            ]
            SecItemUpdate(matchQuery as CFDictionary, updateAttrs as CFDictionary)
        }
    }

    /// 删除指定键对应的 Keychain 条目
    /// - Parameter key: Keychain 账户键名
    func remove(key: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key
        ]
        SecItemDelete(query as CFDictionary)
    }
}
