//
//  User.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 19/07/2023.
//

import SwiftUI



struct User: Identifiable, Decodable {
    var id: UUID
    var username: String?
    var email: String?
    var language: Language
    //TODO: Add back when SSO will be implemented
//    var provider: AuthType
    var role: Role
}

extension User {
    static let defaultData = [User(
        id: UUID(),
        username: "john_doe",
        email: "john.doe@example.com",
        language: .english,
        role: .visitor
    )]
}

struct VisitorCreate:  Encodable {
    let language: Language = Language.deviceLanguage
    let deviceId: String = UIDevice.current.identifierForVendor!.uuidString
}

struct UserCreate: Encodable {
    var email: String
    var password: String
    var language: Language
    let deviceId: String = UIDevice.current.identifierForVendor!.uuidString
}

struct UserIn: Codable {
    var email: String?
    var password: String?
    var deviceId: String?
}
struct UserUpdate: Encodable {
    var email: String?
    var newPassword: String?
    var language: Language?
}
