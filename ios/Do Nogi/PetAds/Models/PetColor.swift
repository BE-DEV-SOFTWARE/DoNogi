//
//  Colors.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 23/06/2023.
//

import SwiftUI

enum PetColor: String, CaseIterable, Hashable, Equatable, Codable {
    case white
    case gray
    case black
    case brown
    case orange
    case blue
    case green
    case yellow
    case pink
    case red
   
    
    var title: LocalizedStringKey {
        return LocalizedStringKey(rawValue.capitalized)
    }
    
    var color: Color {
        switch self {
        case .blue:
            return .lightBlue
        case .green:
            return .basicGreen
        case .yellow:
            return .basicYellow
        case .pink:
            return .regularPink
        case .red:
            return .regularRed
        case .white:
            return .gray.opacity(0.1)
        case .gray:
            return .disabledGray
        case .black:
            return .black
        case .brown:
            return .basicBrown
        case .orange:
            return .orangeColor
        }
    }
}
