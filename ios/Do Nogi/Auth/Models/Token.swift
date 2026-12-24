//
//  Token.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 06/09/2023.
//

import Foundation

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
        self.token = loginResponse.accessToken
        self.refreshToken = loginResponse.refreshToken
    }
}

struct CodeRequest: Encodable {
    var email: String
    var language: Language
}

struct CodeVerification: Encodable {
    var email: String
    var code: String
    var language: Language
}

struct RefreshBody: Encodable {
    var refreshToken: String
}

struct LoginResponse: Decodable {
    var accessToken: String
    var refreshToken: String
    var user: User
}
