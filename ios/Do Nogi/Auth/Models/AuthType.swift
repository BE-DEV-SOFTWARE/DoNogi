//
//  AuthType.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 10/08/2023.
//

import SwiftUI

enum AuthType: String, Codable {
    case facebook
    case google
    case apple
    case email
    case deviceId
    
    var displayText: LocalizedStringKey {
        return "Connected with \(rawValue.capitalized)"
    }

    var imageName: Image? {
        switch self {
        case .facebook:
            return .facebook
        case .google:
            return .google
        case .apple:
            return .apple
        case .email:
            return .envelope
        case .deviceId:
            return nil
        }
    }
}
