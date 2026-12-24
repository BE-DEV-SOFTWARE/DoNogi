//
//  SelectPetSizeLabel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI

struct SelectPetSizeLabel: View {
    @Binding var selectedPetSize: PetSize?
    let size: PetSize
    
    var body: some View {
        VStack {
            Divider()
            Button {
                selectedPetSize = selectedPetSize == size ? nil : size
            } label: {
                HStack {
                    CircleSelection(isSelected: selectedPetSize == size ? true : false)
                        .padding(.trailing, 8)
                    size.icon
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 16)
                        .foregroundColor(.regularGray)
                    
                    Text(size.title)
                        .foregroundColor(.regularGray)
                        .font(.poppinsRegular(size: 16))
                    
                    Spacer()
                }
                .frame(maxWidth: .infinity)
                .contentShape(Rectangle())
                .padding(8)
                .cornerRadius(20, corners: .allCorners)
            }.buttonStyle(.plain)
        }
    }
}

#if DEBUG
struct SelectPetSizeLabel_Previews: PreviewProvider {
    private struct ExampleView: View  {
        @State private var selectedPetSize: PetSize?
        
        var body: some View {
            SelectPetSizeLabel(selectedPetSize: $selectedPetSize, size: .small)
        }
    }
    
    static var previews: some View {
        ExampleView()
    }
}
#endif

