//
//  DropDownPetColor.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct DropDownPetColor: View {
    @Binding var isExpanded: Bool
    @Binding var selectedColors: [PetColor]
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button{
                withAnimation {
                    isExpanded.toggle()
                }
            }label: {
                HStack(spacing: 16) {
                    ColorPicker()
                }
                .background(.white)
            }
            .buttonStyle(.plain)
            if isExpanded {
                Divider()
                ColorListView(selectedColors: $selectedColors)
                    .transition(.identity)
            }
        }
        .padding(18)
        .background(.white)
        .cornerRadius(15, corners: .allCorners, borderColor: .clear)
    }
    
    @ViewBuilder
    private func ColorPicker() -> some View {
        HStack {
            if selectedColors.isEmpty {
                Image.droplet
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: 25, height: 25)
                Text("Select pet's colors")
                    .font(.poppinsRegular(size: 18))
                    .foregroundColor(.regularGray)
                Spacer()
            } else {
                HStack(spacing: 4) {
                    ForEach(selectedColors.prefix(3), id: \.self) { color in
                        if color == .white {
                            Circle()
                                .stroke(Color.basicOrange, lineWidth: 2)
                                .background(Circle().fill(color.color))
                        } else {
                            Circle()
                                .fill(color.color)
                        }
                    }
                    .frame(width: 30, height: 30)
                    .padding(.horizontal, 1)
                    if selectedColors.count > 3 {
                        Text("+\(selectedColors.count - 3)")
                            .font(.poppinsRegular(size: 14))
                            .foregroundColor(Color.regularGray)
                    }
                }
            }
            Spacer()
            Image.chevronDown
                .resizable()
                .frame(width: 20, height: 12)
                .foregroundColor(.gray)
                .rotation3DEffect(Angle(degrees: isExpanded ? 180.0 : 0.0), axis: (x: 1.0, y: 0.0, z: 0.0))
        }
    }
}

struct DropDownPetColor_Previews: PreviewProvider {
    static var previews: some View {
        DropDownPetColor(isExpanded: .constant(true), selectedColors: .constant([.black, .blue, .brown]))
    }
}

