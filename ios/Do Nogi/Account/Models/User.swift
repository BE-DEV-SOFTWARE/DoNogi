//
//  User.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 19/07/2023.
//

import Foundation

struct User: Identifiable, Decodable {
    var id: UUID
    var username: String
    var email: String
    var language: Language
    var role: Role
}

extension User {
    static let defaultData = [User(
        id: UUID(),
        username: "john_doe",
        email: "john.doe@example.com",
        language: .english,
        role: .user
    )]
}

struct UserUpdate: Encodable {
    var username: String?
    var language: Language?
}
