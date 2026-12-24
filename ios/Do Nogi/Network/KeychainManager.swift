//
//  KeychainManager.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 25/04/2024.
//

import Foundation
import Security

class KeychainManager {
    private static let tokenKey = "AuthToken"
    private static let refreshTokenKey = "RefreshToken"
    static let shared = KeychainManager()
    
    private init() {}

    func saveToken(token: Token) -> Bool {
        let queryAccessToken = [
            kSecValueData: token.token.data(using: .utf8)!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.tokenKey
        ] as CFDictionary
        let queryRefreshToken = [
            kSecValueData: token.refreshToken.data(using: .utf8)!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.refreshTokenKey
        ] as CFDictionary

        // Try to delete old value if it exists
        SecItemDelete(queryAccessToken)
        SecItemDelete(queryRefreshToken)

        // Add new value to keychain
        let addingAccessTokenStatus = SecItemAdd(queryAccessToken, nil)
        let addingRefreshTokenStatus = SecItemAdd(queryRefreshToken, nil)
        return addingAccessTokenStatus == errSecSuccess && addingRefreshTokenStatus == errSecSuccess
    }

    func getToken() -> Token? {
        let queryAccessToken = [
            kSecReturnData: kCFBooleanTrue!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.tokenKey,
            kSecMatchLimit: kSecMatchLimitOne
        ] as CFDictionary
        
        let queryRefreshToken = [
            kSecReturnData: kCFBooleanTrue!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.refreshTokenKey,
            kSecMatchLimit: kSecMatchLimitOne
        ] as CFDictionary

        var resultAccessToken: AnyObject?
        SecItemCopyMatching(queryAccessToken, &resultAccessToken)
        var resultRefreshToken: AnyObject?
        SecItemCopyMatching(queryRefreshToken, &resultRefreshToken)

        if let dataAccessToken = resultAccessToken as? Data,
           let tokenStr = String(data: dataAccessToken, encoding: .utf8),
           let dataRefreshToken = resultRefreshToken as? Data,
           let refreshTokenStr = String(data: dataRefreshToken, encoding: .utf8)
        {
            return Token(token: tokenStr, refreshToken: refreshTokenStr)
        }

        return nil
    }
    
    func deleteToken() -> Bool {
            let queryAccessToken = [
                kSecClass: kSecClassGenericPassword,
                kSecAttrAccount: Self.tokenKey
            ] as CFDictionary
            let queryRefreshToken = [
                kSecClass: kSecClassGenericPassword,
                kSecAttrAccount: Self.refreshTokenKey
            ] as CFDictionary

            let accessTokenDeletionStatus = SecItemDelete(queryAccessToken)
            let refreshTokenDeletionStatus = SecItemDelete(queryRefreshToken)
            return accessTokenDeletionStatus == errSecSuccess && refreshTokenDeletionStatus == errSecSuccess
        }
        
    func hasToken() -> Bool {
        let queryAccessToken = [
            kSecReturnData: kCFBooleanFalse!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.tokenKey,
            kSecMatchLimit: kSecMatchLimitOne
        ] as CFDictionary
        let queryRefreshToken = [
            kSecReturnData: kCFBooleanFalse!,
            kSecClass: kSecClassGenericPassword,
            kSecAttrAccount: Self.refreshTokenKey,
            kSecMatchLimit: kSecMatchLimitOne
        ] as CFDictionary

        let findingAccessTokenStatus = SecItemCopyMatching(queryAccessToken, nil)
        let findingRefreshTokenStatus = SecItemCopyMatching(queryRefreshToken, nil)
        return findingAccessTokenStatus != errSecItemNotFound && findingRefreshTokenStatus != errSecItemNotFound
    }
}
