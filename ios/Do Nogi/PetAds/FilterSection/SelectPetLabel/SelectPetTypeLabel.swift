//
//  PetItem.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI

struct SelectPetTypeLabel: View {
    @Binding var selectedPetType: PetType?
    let petType: PetType
    var isUsedForFilter: Bool = false
    
    var body: some View {
        VStack {
            Button {
                toggleSelection()
            } label: {
                VStack(alignment: .center) {
                    petType.icon
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 60)
                        .foregroundColor(selectedPetType == petType ? .white : .lightNude)
                    
                    Text(petType.title)
                        .foregroundColor(selectedPetType == petType ? .white : .regularGray)
                        .font(selectedPetType == petType ? .poppinsBold(size: 16) : .poppinsRegular(size: 16))
                }
                .frame(maxWidth: .infinity)
                .padding()
                .background(
                    RoundedRectangle(cornerRadius: 20)
                        .fill(Color.clear)
                        .background(selectedPetType == petType ? petType.color : Color.white)
                )
                .cornerRadius(20, corners: .allCorners)
                .padding(.horizontal, 3)
            }
            .buttonStyle(NoTapAnimationStyle())
            .buttonStyle(.plain)
        }
        .grayShadow(opacity: 0.5)
    }
    
    func toggleSelection() {
        if isUsedForFilter {
            if selectedPetType == petType {
                selectedPetType = nil
            } else {
                selectedPetType = petType
            }
        } else {
            guard selectedPetType != petType else { return }
            selectedPetType = petType
        }
    }
}

#if DEBUG
fileprivate struct ExampleView: View  {
    @State private var selectedPetType: PetType? = .dog
    
    var body: some View {
        SelectPetTypeLabel(
            selectedPetType: $selectedPetType,
            petType: .dog
        )
    }
}
#Preview {
    ExampleView()
}
#endif
