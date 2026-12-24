//
//  UpdateTimeLabel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/05/2023.
//

import SwiftUI

struct UpdateTimeLabel: View {
    var ad: Ad
    
    var body: some View {
        VStack {
            HStack {
                Image.clock
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .fontWeight(.semibold)
                    .frame(width: 20, height: 20)
                    .padding(.leading, 16)
                Text(DateFormatter.formattedDateDescription(ad.createdAt))
                    .font(.poppinsMedium(size: 14))
                    .padding(.trailing, 21)
            }
            .foregroundColor(.white)
            .padding(.vertical, 21)
            .background(
                Rectangle()
                    .fill(Color.black)
                    .background(.ultraThinMaterial.opacity(0.8))
                    .cornerRadius(20, corners: [.bottomLeft, .topRight])
                    .opacity(0.45)
                
            )
            Spacer()
        }
    }
}

struct NotificationTimeLabel: View {
    var notifiedPetAd: NotifiedAd
    
    var body: some View {
        VStack {
            HStack {
                Image.clock
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .fontWeight(.semibold)
                    .frame(width: 20, height: 20)
                    .padding(.leading, 16)
                Text(DateFormatter.formattedDateDescription(notifiedPetAd.advertisement.createdAt))
                    .font(.poppinsMedium(size: 14))
                    .padding(.trailing, 21)
            }
            .foregroundColor(.white)
            .padding(.vertical, 21)
            .background(
                Rectangle()
                    .fill(Color.black)
                    .background(.ultraThinMaterial.opacity(0.8))
                    .cornerRadius(20, corners: [.bottomLeft, .topRight])
                    .opacity(0.45)
            )
        }
    }
}

struct UpdateTimeLabel_Previews: PreviewProvider {
    static var previews: some View {
        HStack {
            UpdateTimeLabel(ad: Ad.defaultData[0])
            NotificationTimeLabel(notifiedPetAd: NotifiedAd.defaultData[0])
        }
    }
}
