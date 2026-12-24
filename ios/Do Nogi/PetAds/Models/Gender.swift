//
//  Gender.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 13/06/2023.
//

import SwiftUI

enum Gender: String, CaseIterable, Hashable, Equatable, Codable {
    case female
    case male
    case unknown
    
    var title: LocalizedStringKey {
        switch self {
        case .unknown:
            return LocalizedStringKey("Any gender")
        default:
            return LocalizedStringKey(rawValue)
        }
    }
    
    var icon: Image { Image("\(rawValue.capitalized)") }
    
    var color: Color {
        switch self {
        case .female:
            return .regularPink
        case .male:
            return .lightBlue
        case .unknown:
            return .regularGray
        }
    }
}
