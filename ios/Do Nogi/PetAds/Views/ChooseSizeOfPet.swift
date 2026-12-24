//
//  ChooseSizeOfPet.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 04/08/2023.
//

import SwiftUI

struct ChooseSizeOfPet: View {
    @Binding var selectedSize: PetSize?
    @Environment(\.adaptiveDismiss) var dismiss
    
    var body: some View {
        VStack(spacing: 16) {
            Text("Choose size of pet")
                .font(.poppinsBold(size: 24))
                .padding(.bottom, 24)
            
            ForEach(PetSize.allCases, id: \.self) { petSize in
                PetSizeCell(petSize: petSize)
                    .background(selectedSize == petSize ? Color.regularGray.opacity(0.2) : Color.white)
                    .frame(maxWidth: .infinity)
                    .cornerRadius(20)
                    .shadow(color: .mediumGray.opacity(0.9), radius: 7)
            }
        }
        .padding(.horizontal, 24)
    }
    
    @ViewBuilder
    private func PetSizeCell(petSize: PetSize) -> some View {
        Button {
            selectedSize = petSize
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                dismiss()
            }
        } label: {
            VStack {
                Text(petSize.title)
            }
            .padding(14)
            .font(.poppinsRegular(size: 20))
            .foregroundColor(.regularGray)
            .frame(maxWidth: .infinity)
        }
    }
}

struct ChooseSizeOfPet_Previews: PreviewProvider {
    static var previews: some View {
        ChooseSizeOfPet(selectedSize: .constant(PetSize.big))
    }
}
