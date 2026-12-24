//
//  DropDownPetBreed.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct DropDownPetBreed: View {
    @Binding var selectedBreed: Breed
    var selectedPetType: PetType
    @State private var isShowingPetBreedListView = false
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button {
                isShowingPetBreedListView.toggle()
            } label: {
                HStack(spacing: 16) {
                    Image.pawGrey
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 25)
                        .foregroundStyle(LinearGradient.lightBrown)
                    
                    Text(selectedBreed.displayName)
                        .font(.poppinsRegular(size: 18))
                        .foregroundColor(.regularGray)
                    
                    Spacer()
                    Image.chevronRight
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 10, height: 20)
                        .fontWeight(.medium)
                        .foregroundColor(.gray)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(.white)
                .buttonStyle(.plain)
            }
         
        }
        .padding(18)
        .background(.white)
        .cornerRadius(15, corners: .allCorners, borderColor: .clear)
        .fullScreenCover(isPresented: $isShowingPetBreedListView) {
            PetBreedListView(
                selectedBreed: $selectedBreed, 
                selectedPetType: selectedPetType
            )
        }
    }
}

struct DropDownPetBreed_Previews: PreviewProvider {
    static var previews: some View {
        DropDownPetBreed(
            selectedBreed: .constant(.dogPug),
            selectedPetType: .dog)
    }
}
