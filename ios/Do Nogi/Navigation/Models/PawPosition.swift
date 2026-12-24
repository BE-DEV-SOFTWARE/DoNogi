//
//  PawPosition.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/11/2023.
//

import SwiftUI

enum PawPosition {
    case top
    case bottom
    
    var numberOfPaws: Int {
        switch self {
        case .top: return 5
        case .bottom: return 7
        }
    }
    
    var color: Color {
        switch self {
        case .top: return .regularYellow
        case .bottom: return .creamOrange2
        }
    }
    
    private static let bottomPawPositionScallingFactors: [(x: CGFloat, y: CGFloat)] = [
        (1.3, 1.08),
        (2.2, 1.08),
        (1.7, 1.2),
        (3.2, 1.2),
        (3.5, 1.38),
        (20, 1.38),
        (50, 1.65),
    ]
    private static let topPawPositionScallingFactors: [(x: CGFloat, y: CGFloat)] = [
        (1.15, 3.1),
        (1.15, 4.6),
        (1.5, 4.3),
        (1.4, 9),
        (2, 9),
    ]
    
    func position(index: Int) -> CGPoint {
        guard index < self.numberOfPaws else { fatalError("Paw index out of range for \(self)") }
        switch self {
        case .top: return computeTopPawPosition(for: index)
        case .bottom: return computeBottomPawPosition(for: index)
        }
    }
    
    private func computeBottomPawPosition(for index: Int) ->  CGPoint {
        return CGPoint(
            x: UIScreen.main.bounds.maxX / Self.bottomPawPositionScallingFactors[index].x,
            y: UIScreen.main.bounds.maxY / Self.bottomPawPositionScallingFactors[index].y
        )
    }
    
    private func computeTopPawPosition(for index: Int) -> CGPoint {
        return CGPoint(
            x: UIScreen.main.bounds.maxX / Self.topPawPositionScallingFactors[index].x,
            y: UIScreen.main.bounds.maxY / Self.topPawPositionScallingFactors[index].y
        )
    }
}
