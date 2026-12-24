//
//  Role.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 15/10/2023.
//

import Foundation

enum Role: String, Decodable {
    case visitor
    case user
    case moderator
    case admin
}
