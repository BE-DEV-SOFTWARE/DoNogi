//
//  Token.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 06/09/2023.
//

import UIKit

struct Token: Decodable {
    private static let type = "Bearer"
    var token: String
    var refreshToken: String
    
    func toString() -> String {
        return "\(Self.type) \(self.token)"
    }
}

extension Token {
    init(from loginResponse: LoginResponse) {
        self.token = loginResponse.token
        self.refreshToken = loginResponse.refreshToken
    }
}

struct LoginCredentials: Encodable {
    var email: String?
    var password: String?
    let deviceId: String = UIDevice.current.identifierForVendor!.uuidString
}

struct RefreshBody: Encodable {
    var refreshToken: String
}

struct LoginResponse: Decodable {
    var token: String
    var refreshToken: String
    var tokenExpiresAt: Date
    var user: User
}
