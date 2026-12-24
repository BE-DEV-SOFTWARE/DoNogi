//
//  Breed.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 20/07/2023.
//

import Foundation
import SwiftUI

enum Breed: String, CaseIterable, Codable, Equatable {
    case husky
    case string
    case BostonTerriers
    
    var breedTitle: LocalizedStringKey {
        switch self {
        case .husky:
            return "Husky"
        case .string:
            return "Another pet"
        case .BostonTerriers:
            return "Boston Terriers"
        }
    }
}
