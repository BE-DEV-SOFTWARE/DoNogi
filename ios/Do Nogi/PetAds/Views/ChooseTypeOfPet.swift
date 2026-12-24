//
//  ChooseTypeOfPet.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 16/05/2023.
//

import SwiftUI

struct ChooseTypeOfPet: View {
    @Environment(\.dismiss) var dismiss
    @Binding var selectedGender: Gender
    @Binding var selectedPetType: PetType?
    
    var body: some View {
        VStack(alignment: .center, spacing: 24) {
            if !ScreenSize.isHeightLessThan670 {
                Text("Choose type of pet")
                    .font(.poppinsBold(size: 24))
            }
            
            PetTypePicker(selectedPetType: $selectedPetType)
                .padding(.horizontal, 12)
            
            if !ScreenSize.isHeightLessThan670 {
                Text("Choose gender of pet")
                    .font(.poppinsBold(size: 24))
            }

            GenderPetSelection()
            
            Button("Save") {
                dismiss()
            }
            .buttonStyle(Primary(isGradient: true))
            .regularShadow(color: .darkBeige.opacity(0.3))
            .padding()
        }
    }
    
    @ViewBuilder
    private func GenderPetSelection() -> some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: 3)) {
            ForEach(Gender.allCases, id: \.self) {
                GenderPetCell(petGender: $0)
                    .padding(.horizontal, 3)
            }
        }
        .padding(.horizontal)
    }
    
    private func GenderPetCell(petGender: Gender) -> some View {
        Button{
            selectedGender = petGender
        }label: {
            VStack {
                petGender.icon
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(maxWidth: .infinity)
                    .foregroundColor(selectedGender == petGender ? .white : petGender.color)
                    .frame(height: 40)
                
                Text(petGender.title)
                    .foregroundColor(selectedGender == petGender ? .white : .gray)
                    .padding(4)
                    .font(.poppinsRegular(size: 12))
                    .lineLimit(1)
            }
            .buttonStyle(.plain)
            .padding()
            .background(
                RoundedRectangle(cornerRadius: 20)
                    .fill(Color.clear)
                    .background(selectedGender == petGender ? selectedGender.color : Color.white)
            )
            .cornerRadius(20, corners: .allCorners)
            .grayShadow(opacity: 0.5)
        }
        .buttonStyle(NoTapAnimationStyle())
    }
}

struct ChooseTypeOfPet_Previews: PreviewProvider {
    static var previews: some View {
        ChooseTypeOfPet(
            selectedGender: .constant(.female),
            selectedPetType: .constant(.dog)
        )
    }
}
