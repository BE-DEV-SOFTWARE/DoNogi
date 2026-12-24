//
//  Language.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 01/09/2023.
//

import SwiftUI

//FIXME: Change this to localisedStringKeys, cause now its throwing errors
enum Language: String, CaseIterable, Codable {
    case english = "EN"
    case polish = "PL"
    
    var name: LocalizedStringKey { LocalizedStringKey(languagesNameString) }
    var image: Image { Image(self.languagesNameString) }
    
    // Dictionary for language names
    private var languagesNameString: String {
        switch self {
        case .english:
            return "English"
        case .polish:
            return "Polish"
        }
    }
    
    static var deviceLanguage: Self {
        let deviceLanguage = Locale.preferredLanguages.first ?? "pl"
        let languageRawValue = deviceLanguage.starts(with: "pl") ? "PL" : "EN"
        return Self(rawValue: languageRawValue) ?? .polish
    }
    
    var identifier: String { self.rawValue }
}


