//
//  Animations.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import SwiftUI

//For animation and navigation between home screens
extension AnyTransition {
    static var customTransition: AnyTransition {
        let insertion = AnyTransition.move(edge: .leading)
        let removal = AnyTransition.move(edge: .trailing)
        return .asymmetric(insertion: insertion, removal: removal)
    }
}


