//
//  SelectionButtons.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 30/11/2023.
//

import SwiftUI

struct AdTypeToggleButton: View {
    @Binding var selectedAdType: AdType
    @Namespace var namespace
    
    var body: some View {
        AdTypeButton()
            .regularShadow(color: .darkBeige.opacity(0.4), radius: 10)
    }
    
    @ViewBuilder
    private func AdTypeButton() -> some View {
        HStack(spacing: 0) {
            ForEach(AdType.allCases, id: \.self) { adType in
                AdTypeItem(adType: adType)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .background(Color.white)
        .cornerRadius(16)
    }
    
    @ViewBuilder
    private func AdTypeItem(adType: AdType) -> some View {
        Button {
            withAnimation {
                self.selectedAdType = adType
            }
        } label: {
            Text(adType.title)
                .padding([.horizontal, .vertical], 18)
                .frame(maxWidth: .infinity)
                .foregroundStyle(selectedAdType == adType ? .white : .regularOrange)
                .font(selectedAdType == adType ? .poppinsBold(size: 16) : .poppinsRegular(size: 16))
                .background (
                    ZStack {
                        if self.selectedAdType == adType {
                            Rectangle()
                                .fill(LinearGradient.brown)
                                .cornerRadius(16, corners: selectedAdType == .foundAPet ? [.topLeft, .bottomLeft] : [.topRight, .bottomRight])
                                .matchedGeometryEffect(id: "underline", in: namespace, properties: .frame)
                        }
                    }
                )
                .background(.white.opacity(0.001))
                .frame(maxWidth: .infinity)
        }
        .buttonStyle(.plain)
    }
}

struct SelectionButtons_Previews: PreviewProvider {
    static var previews: some View {
        AdTypeToggleButton(selectedAdType: .constant(.foundAPet))
    }
}
