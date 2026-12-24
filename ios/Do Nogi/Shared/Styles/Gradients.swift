//
//  BrownGradient.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 29/08/2023.
//

import SwiftUI

extension LinearGradient {
    static let lightBrown = LinearGradient(
        colors: [Color.lightBrown, Color.regularBrown],
        startPoint: .leading,
        endPoint: .trailing
    )

    static let brown = LinearGradient(
        colors: [Color.regularOrange, Color.regularBrown],
        startPoint: .leading,
        endPoint: .trailing
    )
    
    public init(color: Color, startPoint: UnitPoint = .leading, endPoint: UnitPoint = .trailing) {
        self.init(
            colors: [color, color],
            startPoint: startPoint,
            endPoint: endPoint
        )
    }
}
