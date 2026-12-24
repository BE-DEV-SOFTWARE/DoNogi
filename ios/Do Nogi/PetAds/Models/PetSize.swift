//
//  PetSize.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI


enum PetSize: String, CaseIterable, Hashable, Equatable, Codable {
    case small
    case medium
    case big

    var title: LocalizedStringKey {
        return LocalizedStringKey(rawValue.capitalized)
       }
    
    var icon: Image {
        //TODO: Define icons for the size or no icon?
        return Image.dot
    }
}
