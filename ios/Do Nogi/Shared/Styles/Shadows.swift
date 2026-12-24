//
//  GreyShadow.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 05/09/2023.
//

import SwiftUI

extension View {
    func grayShadow(opacity: CGFloat = 1) -> some View {
        self.shadow(color: .semiGray.opacity(opacity), radius: 7, x: 1, y: 3)
    }
    
    func regularShadow(color: Color = .regularOrange, radius: CGFloat = 10, x: CGFloat = 3, y: CGFloat = 3) -> some View {
        self.shadow(color: color, radius: radius, x: x, y: y)
    }
}
