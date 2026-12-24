//
//  Pet.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 16/05/2023.
//

import SwiftUI

enum PetType: String, CaseIterable, Hashable, Equatable, Codable {
    case dog
    case cat
    case parrot
    case other
    
    var title: LocalizedStringKey {
        return LocalizedStringKey(rawValue.capitalized)
    }
    
    var icon: Image {
        return Image("\(rawValue.capitalized)Type")
    }
    
    var color: Color {
        switch self {
        case .dog:
            return .lightBlue
        case .cat:
            return .regularOrange.opacity(0.5)
        case .parrot:
            return .basicGreen.opacity(0.8)
        case .other:
            return .regularPink.opacity(0.5)
        }
    }
    
    var hasBreed: Bool {
        self == .cat || self == .dog
    }
}
