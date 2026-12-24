//
//  SelectColorView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/05/2023.
//

import SwiftUI

struct SelectColorView: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var selectedColors: [PetColor]
    
    var body: some View {
        VStack(alignment: .center, spacing: 14) {
            Text("Choose pet's color")
                .font(.poppinsBold(size: 24))
            
            Text("If your pet has more than one color, choose all colors to increase the chance of finding it.")
                .font(.poppinsRegular(size: 16))
                .foregroundColor(.regularGray)
            
            ColorListView(selectedColors: $selectedColors)
            
            Button("Save") {
                dismiss()
            }
            .regularShadow(color: .darkBeige.opacity(0.3))
            .buttonStyle(Primary(isGradient: true))
        }
        .background(Color.white)
        .padding(.horizontal)
        .padding(.bottom)
    }
}

struct SelectColorView_Previews: PreviewProvider {
    static var previews: some View {
        SelectColorView(selectedColors: .constant([PetColor.black]))
    }
}


