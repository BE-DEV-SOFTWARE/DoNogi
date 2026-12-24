//
//  TabItems.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import SwiftUI

enum Tab: String, CaseIterable {
    case home
    case notifications
    case messages
    case profile
    
    var text: LocalizedStringKey {
        switch self {
        case .home:
            return "Home"
        case .notifications:
            return "Notifications"
        case .messages:
            return "Messages"
        case .profile:
            return "Profile"
        }
    }
    
    var positionInNavbar: CGFloat {
        // In the middle there is the add button that take one spot
        switch self {
        case .home:
            0
        case .notifications:
            1
        case .messages:
            3
        case .profile:
            4
        }
    }
    
    var icon: Image {
        switch self {
        case .home:
               return Image.houseHeartRegular
        case .notifications:
               return Image.bellRegular
        case .messages:
               return Image.envelopeRegular
        case .profile:
               return Image.circleUserRegular
        }
    }
}
