//
//  NotifiedPetCard.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 10/12/2023.
//

import SwiftUI

struct NotifiedPetAdCard: View {
    var notifiedPetAd: NotifiedAd
    
    var body: some View {
        ZStack {
            VStack {
                VStack(alignment: .leading, spacing: 8) {
                    GeometryReader { geometry in
                        AsyncImage(url: URL(string: notifiedPetAd.advertisement.pictures.first ?? Ad.defaultData.first?.pictures.first ?? "")) { phase in
                            switch phase {
                            case .empty, .failure:
                                ProgressView()
                                    .frame(width: geometry.size.width, height: 280)
                            case .success(let image):
                                image
                                    .resizable()
                                    .aspectRatio(contentMode: .fill)
                                    .frame(width: geometry.size.width, height: 280)
                                    .clipped()
                                    .cornerRadius(20, corners: [.bottomLeft, .bottomRight])
                                    .overlay(
                                        VStack(alignment: .trailing) {
                                            NotificationTimeLabel(notifiedPetAd: notifiedPetAd)
                                            Spacer()
                                            GenderAndLocation(
                                                displayGenderAndLocationInRow: true,
                                                ad: notifiedPetAd.advertisement,
                                                colorText: Color.white,
                                                location: .locationWhite
                                            )
                                            .padding(10)
                                            .background(Color.black.opacity(0.45))
                                            .cornerRadius(20, corners: [.bottomLeft, .bottomRight])
                                        }
                                    )
                            @unknown default:
                                ProgressView()
                            }
                        }
                    }
                }
            }
            .frame(height: 360)
            .cornerRadius(20, corners: .allCorners)
            
            if  notifiedPetAd.isRead  {
                Rectangle()
                    .fill(Color.gray.opacity(0.6))
                    .frame(height: 357)
                    .cornerRadius(20, corners: .allCorners)
            }
        }
    }
    
    
    
}

#Preview {
    NotifiedPetAdCard(notifiedPetAd: NotifiedAd.defaultData[4])
}
