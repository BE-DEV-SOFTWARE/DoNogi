//
//  PetOwnerSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI

struct PetOwnerPicker: View {
    @Binding var adIn: AdCreate
    private var selectedAdType: AdType { adIn.adType }
    
    var body: some View {
        HStack(spacing: 16) {
            ForEach(AdType.allCases, id: \.self) { adType in
                Button(action: {
                    adIn.adType = adType
                }, label: {
                    Text(adType.title)
                        .font(.poppinsBold(size: 18))
                        .foregroundColor(selectedAdType == adType ? Color.white : Color.regularOrange)
                        .frame(maxWidth: .infinity)
                        .padding(18)
                        .background(
                            Rectangle().strokeBorder(Color.clear, lineWidth: 0)
                                .background(BackgroundColor(adType: adType))
                                .cornerRadius(20, corners: .allCorners)
                        )
                }
                ) .buttonStyle(.plain)
            }
        }
    }
    
    @ViewBuilder
    private func BackgroundColor(adType: AdType) -> some View {
        if selectedAdType == adType {
            LinearGradient.brown
        } else {
            Color.white
        }
    }
}
struct PetOwnerPicker_Previews: PreviewProvider {
    static var previews: some View {
        let adIn = AdCreate(adType: .foundAPet)
        return ZStack {
            Color.gray.opacity(0.1)
            PetOwnerPicker(adIn: .constant(adIn))
        }
    }
}
