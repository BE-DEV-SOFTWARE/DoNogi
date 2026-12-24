//
//  DropDownGenderList.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct DropDownPetGender: View {
    @Binding var isExpanded: Bool
    @Binding var selectedGender: Gender?
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button{
                withAnimation {
                    isExpanded.toggle()
                }
            }label: {
                DropDownHeader()
            }
            if isExpanded {
                Button{
                    isExpanded.toggle()
                } label: {
                    GenderListView(selectedGender: $selectedGender)
                }     .buttonStyle(.plain)
                .transition(.identity)
            }
        }
        .buttonStyle(.plain)
        .padding(18)
        .background(.white)
        .cornerRadius(15, corners: .allCorners, borderColor: .clear)
        .onChange(of: selectedGender) { newValue in
            withAnimation {
                isExpanded.toggle()
            }
        }
    }
    
    @ViewBuilder
    private func DropDownHeader() -> some View  {
        HStack {
            Group {
                if let selectedGender {
                    selectedGender.icon
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 25, height: 25)
                        .foregroundColor(selectedGender.color)
                    Text(selectedGender.title)
                } else {
                    HStack(spacing: 16) {
                        Image.unknownGray
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(width: 25, height: 25)
                        Text("Select pet's gender")
                    }
                }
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

struct DropDownPetGender_Previews: PreviewProvider {
    static var previews: some View {
        ZStack {
            Color.brown.opacity(0.2)
            DropDownPetGender(isExpanded: .constant(true), selectedGender: .constant(nil))
        }
        .edgesIgnoringSafeArea(.all)
    }
}

