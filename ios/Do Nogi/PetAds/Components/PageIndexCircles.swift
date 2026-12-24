//
//  PageIndexCircles.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/05/2023.
//

import SwiftUI

struct PageIndexCircles: View {
    var selectedDotIndex = 0
    var numberOfDots: Int
    private let selectedColor: Color = .regularBrown
    private let defaultColor: Color = .regularOrange
    
    var body: some View {
        HStack(alignment: .center, spacing: 10) {
            ForEach(0..<numberOfDots - 1, id: \.self) { index in
                Image.circleFill
                    .resizable()
                    .foregroundColor(index <= selectedDotIndex ? selectedColor : defaultColor)
                    .frame(width: index == selectedDotIndex ? 16 : 12, height: index == selectedDotIndex ? 16 : 12)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

struct PageIndexCircles_Previews: PreviewProvider {
    static var previews: some View {
        PageIndexCircles(numberOfDots: 5)
    }
}
