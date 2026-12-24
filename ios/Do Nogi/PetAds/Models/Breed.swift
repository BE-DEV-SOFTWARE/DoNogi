//
//  Breed.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 20/07/2023.
//

import Foundation
import SwiftUI

enum Breed: String, CaseIterable, Codable, Equatable {
    // Covers the not selected case
    case noBreed
    
    case dogAustralianShepherd
    case dogBeagle
    case dogBoxer
    case dogChihuahua
    case dogCorgi
    case dogDachshund
    case dogDoberman
    case dogGermanShepherd
    case dogGermanWirehairedPointer
    case dogGoldenPoodle
    case dogGoldenRetriever
    case dogHusky
    case dogLabrador
    case dogPug
    case dogRottweiler
    case dogShihTzu
    case dogSpaniel
    case dogYork
    case dogPoodle
    case dogBulldog
    
    case catAbyssinian
    case catAmericanShorthair
    case catBengal
    case catBritishShorthair
    case catCornishRex
    case catExoticShorthair
    case catMaineCoon
    case catPersian
    case catRagdoll
    case catRussianBlue
    case catScottishFold
    case catSelkirkRex
    case catSiamese
    case catSphynx
    case catTurkishAngora
    
    var displayName: LocalizedStringKey {
        if self == .noBreed {
            return "Select pet's breed"
        }
        let displayNameWithoutPrefix = self.rawValue.replacingOccurrences(of: "(dog|cat)", with: "", options: .regularExpression)
        let formattedDisplayName = displayNameWithoutPrefix.replacingOccurrences(of: "([a-z])([A-Z])", with: "$1 $2", options: .regularExpression).capitalized
        return LocalizedStringKey(formattedDisplayName)
    }

    
    func isPetBreed(of petType: PetType) -> Bool {
        return self.rawValue.localizedCaseInsensitiveContains(petType.rawValue)
    }
    
    
    static func getBreeds(of petType: PetType) -> [Self] {
        var breeds = Self.allCases
            .filter { $0.isPetBreed(of: petType) }
            .sorted { $0.rawValue < $1.rawValue }
        breeds.insert(.noBreed, at: 0)
        return breeds
    }
    
    var breedImage: String {
        return self.rawValue
    }
}
