//
//  AddVIew.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/05/2023.
//

import SwiftUI

struct AdTypeSelectionView: View {
    @EnvironmentObject var userVM: UserViewModel
    @State private var selectedDotIndex = 0
    @Binding var adIn: AdCreate
    private var selectedAdType: AdType { adIn.adType }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 24) {
            ForEach(AdType.allCases, id: \.self) { adType in
                Button {
                    adIn.adType = adType
                } label: {
                    VStack(spacing: 8) {
                        Text("I'm looking for")
                            .font(.poppinsMedium(size: 24))
                        
                        Text(adType == .lostMyPet ? "PET" : "OWNER")
                            .font(.poppinsBold(size: 36))
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .foregroundColor(adType == selectedAdType ? Color.white : Color.regularOrange)
                    .padding()
                    .background(
                        RoundedRectangle(cornerRadius: 20).strokeBorder(Color.white, lineWidth: 1)
                            .background(BackgroundColor(adType: adType))
                            .cornerRadius(20, corners: .allCorners)
                    )
                }     .buttonStyle(.plain)
            }
        }
        .padding(.vertical)
    }
    
    @ViewBuilder
    private func BackgroundColor(adType: AdType) -> some View {
        if adType == selectedAdType {
            LinearGradient.brown
        } else {
            Color.white
        }
    }
}

struct AdTypeSelectionView_Previews: PreviewProvider {
    @State static var selectedAdType: AdType? = .lostMyPet
    static var previews: some View {
        let adIn = AdCreate()
        NavigationView {
            AdTypeSelectionView(adIn: .constant(adIn))
        }
    }
}


