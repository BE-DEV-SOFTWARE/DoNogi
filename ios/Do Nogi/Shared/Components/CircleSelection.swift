//
//  CircleSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 08/06/2023.
//

import SwiftUI

struct CircleSelection: View {
    var isSelected: Bool
    
    var body: some View {
        VStack {
            if isSelected {
                Circle()
                    .stroke(LinearGradient.lightBrown, lineWidth: 2)
                    .frame(width: 25, height: 25)
                    .overlay(
                        Circle()
                            .foregroundStyle(LinearGradient.lightBrown)
                            .frame(width: 15, height: 15)
                    )
            }
            else {
                Circle()
                    .stroke(LinearGradient.lightBrown, lineWidth: 2)
                    .frame(width: 25, height: 25)
            }
        }
    }
}

struct CircleSelection_Previews: PreviewProvider {
    static var previews: some View {
        HStack {
            CircleSelection(isSelected: true)
            CircleSelection(isSelected: false)

        }
    }
}
