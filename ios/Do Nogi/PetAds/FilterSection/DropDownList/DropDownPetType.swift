//
//  DropDownPet.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct DropDownPet: View {
    @Binding var isExpanded: Bool
    @Binding var selectedPetType: PetType?
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button{
                withAnimation {
                    isExpanded.toggle()
                }
            }label: {
                DropDownHeader()
            }
            .buttonStyle(.plain)
            if isExpanded {
                Divider()
                PetTypePicker(selectedPetType: $selectedPetType, isUsedForFilter: true)
                    .transition(.identity)
            }
        }
        .padding(18)
        .background(.white)
        .cornerRadius(15, corners: .allCorners, borderColor: .clear)
        .onChange(of: selectedPetType) { _ in
            withAnimation {
                isExpanded.toggle()
            }
        }
    }
    
    @ViewBuilder
    private func DropDownHeader() -> some View  {
        HStack {
            Group {
                if let selectedPetType {
                    selectedPetType.icon
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 25, height: 25)
                        .foregroundColor(selectedPetType.color)
                    Text(selectedPetType.title)
                } else {
                    HStack(spacing: 16) {
                        Image.unknownPetType
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(width: 25, height: 25)
                        Text("Select pet's type")
                    }}
            }
            .font(.poppinsRegular(size: 18))
            .foregroundColor(.regularGray)
            Spacer()
            
            Image.chevronDown
                .resizable()
                .frame(width: 20, height: 12)
                .foregroundColor(.gray)
                .rotation3DEffect(Angle(degrees: isExpanded ? 180.0 : 0.0), axis: (x: 1.0, y: 0.0, z: 0.0))
        }
        .background(Color.white.opacity(0.01))
    }
}

struct DropDownPet_Previews: PreviewProvider {
    static var previews: some View {
        ZStack {
            Color.brown.opacity(0.2)
            DropDownPet(isExpanded: .constant(true), selectedPetType: .constant(nil))
        }
        .edgesIgnoringSafeArea(.all)
    }
}
