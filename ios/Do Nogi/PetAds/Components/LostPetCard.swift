//
//  LostPetCard.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 27/09/2023.
//

import SwiftUI

struct LostPetCard: View {
    var ad: Ad

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            GeometryReader { geometry in
                PerfImage(imageURL: URL(string: ad.pictures.first!)!)
                    .frame(width: geometry.size.width, height: 450)
                    .clipped()
                    .overlay(
                        VStack(alignment: .trailing) {
                            UpdateTimeLabel(ad: ad)
                            Spacer()
                            GenderAndLocation(
                                displayGenderAndLocationInRow: true,
                                ad: ad,
                                colorText: Color.white,
                                location: .locationWhite
                            )
                            .padding(10)
                            .background(Color.black.opacity(0.45))
                        }
                    )
            }
        }
        .frame(height: 450)
        .background(.white)
        .cornerRadius(20, corners: .allCorners)
    }
}

#Preview {
    LostPetCard(ad: Ad.defaultData[0])
}
