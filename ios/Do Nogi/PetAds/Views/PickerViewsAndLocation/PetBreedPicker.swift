//
//  PetBreedSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI

struct PetBreedPicker: View {
    @State var isShowingPetBreedListView = false
    @Binding var selectedBreed: Breed
    var selectedPetType: PetType
    
    var body: some View {
        Button {
            isShowingPetBreedListView.toggle()
        } label: {
            HStack {
                Image.paw
                    .foregroundColor(.gray.opacity(0.7))
                Text(selectedBreed.displayName)
                    .font(.poppinsRegular(size: 16))
                    .foregroundColor(Color.regularGray)
                Spacer()
                
                Image.chevronRight
                    .foregroundColor(.regularGray)
                    .font(.system(size: 24, weight: .medium))
            }
            .foregroundColor(.lightCreamOrange)
            .frame(maxWidth: .infinity)
            .fixedSize(horizontal: false, vertical: true)
            .padding()
            .frame(height: 63)
            .padding(6)
            .background(RoundedRectangle(cornerRadius: 25).fill(Color.lightCreamOrange))
        }
        .buttonStyle(.plain)
        .fullScreenCover(isPresented: $isShowingPetBreedListView) {
            PetBreedListView(
                selectedBreed: $selectedBreed,
                selectedPetType: selectedPetType
            )
        }
    }
}

struct PetBreedPicker_Previews: PreviewProvider {
    static var previews: some View {
        PetBreedPicker(
            selectedBreed: .constant(.dogPug),
            selectedPetType: .cat
        )
    }
}
