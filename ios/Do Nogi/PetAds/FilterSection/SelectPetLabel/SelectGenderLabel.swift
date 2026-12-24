//
//  SelectGenderLabel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI

struct SelectGenderLabel: View {
    @Binding var selectedGender: Gender?
    let gender: Gender
    
    var body: some View {
        VStack {
            Divider()
            Button {
                selectedGender = selectedGender == gender ? nil : gender
            } label: {
                HStack {
                    CircleSelection(isSelected: selectedGender == gender ? true : false)
                        .padding(.trailing, 8)
                    gender.icon
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 20)
                        .foregroundColor(gender.color)
                    
                    Text(gender.title)
                        .foregroundColor(.regularGray)
                        .font(.poppinsRegular(size: 16))
                    Spacer()
                }
                .frame(maxWidth: .infinity)
                .contentShape(Rectangle())
                .padding(8)
                .cornerRadius(20, corners: .allCorners)
            }
            .buttonStyle(.plain)
        }
    }
}

struct SelectGenderLabel_Previews: PreviewProvider {
    @State private var selectedPet: PetType?
    
    static var previews: some View {
        ZStack {
            Color.brown.opacity(0.2)
            SelectGenderLabel(selectedGender: .constant(.male), gender: .male)
        }
        .edgesIgnoringSafeArea(.all)
    }
}
