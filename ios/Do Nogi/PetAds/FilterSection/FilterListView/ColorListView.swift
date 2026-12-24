//
//  ColorListView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct ColorListView: View {
    @Binding var selectedColors: [PetColor]
    
    var body: some View {
        VStack {
            LazyVGrid(columns: Array(repeating: GridItem(), count: 5), spacing: 10) {
                ForEach(PetColor.allCases, id: \.self) { color in
                    Group {
                        if color == .white {
                            RoundedRectangle(cornerRadius: 10).stroke(Color.gray.opacity(0.5))
                                .background(RoundedRectangle(cornerRadius: 10).fill(.white))
                                .frame(width: 56, height: 56)
                        } else {
                            RoundedRectangle(cornerRadius: 10)
                                .fill(color.color)
                                .frame(width: 56, height: 56)
                        }
                    }
                    .accessibilityLabel(color.title)
                    .fixedSize(horizontal: true, vertical: false)
                    .overlay(
                        Group {
                            if selectedColors.contains(color) {
                                Image.pawSolid
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(width: 40, height: 40)
                                    .foregroundColor(isOverlayWhite(color.rawValue) ? .white : Color.regularGray)
                            }
                        }
                    )
                    .onTapGesture {
                        if selectedColors.contains(color) {
                            selectedColors.removeAll { $0 == color }
                        } else {
                            selectedColors.append(color)
                        }
                    }
                }
            }
        }
    }
    
    func isOverlayWhite(_ color: String) -> Bool {
        let whiteForegroundColors = ["blue", "orange", "red", "black", "brown", "pink"]
        return whiteForegroundColors.contains(color)
    }
}

struct ColorListView_Previews: PreviewProvider {
    static var previews: some View {
        ColorListView(selectedColors: .constant([.black, .blue, .brown]))
    }
}

