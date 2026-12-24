//
//  AdType.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 20/07/2023.
//

import Foundation
import SwiftUI

enum AdType: String, CaseIterable, Codable, Equatable {
    case lostMyPet
    case foundAPet
    
    var opposite: AdType {
        switch self {
        case .foundAPet:
            .lostMyPet
        case .lostMyPet:
            .foundAPet
        }
    }
    
    var homeViewTitle: LocalizedStringKey {
        switch self {
        case .foundAPet:
            "Recently lost"
        case .lostMyPet:
            "Recently found"
        }
    }
    
    var title: LocalizedStringKey {
        switch self {
        case .foundAPet:
            "I found a pet"
        case .lostMyPet:
            "I lost my pet"
        }
    }
    
    var dateText: LocalizedStringKey {
        switch self {
        case .lostMyPet:
            "Lost on the:"
        case .foundAPet:
            "Found on the:"
        }
    }
    
    var locationText: LocalizedStringKey {
        switch self {
        case .lostMyPet:
            "Lost in..."
        case .foundAPet:
            "Found in..."
        }
    }
}
