//
//  SupportUsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/10/2023.
//

import SwiftUI

struct SupportUsView: View {
    @Binding var isShowingDonationView: Bool
    
    var body: some View {
        ZStack {
            Image.donationBackground
                .resizable()
                .cornerRadius(30, corners: [.bottomLeft, .bottomRight])
            VStack(alignment: .center, spacing: 24) {
                VStack(alignment: .leading, spacing: -10) {
                    Text("Would you like to")
                        .font(.poppinsBold(fontSize: 24))
                    
                    Text("support us?")
                        .font(.poppinsBold(fontSize: 48))
                }
                .offset(x: -10, y: 12)
//                .foregroundStyle(LinearGradient.brownGradient)
                
                Image.dogWithFrisbee
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: 200)
                
                Button {
                    isShowingDonationView.toggle()
                } label: {
                    Text("Donate")
                        .foregroundColor(.white)
                }
                .buttonStyle(Primary(isGradient: true))
                .padding(.horizontal, 16)
                .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
            }
            .padding(.top)
            .frame(maxWidth: .infinity)
        }
        .frame(height: 430)
        .padding(.bottom, 2)
        .padding(.horizontal, 2)
        .background(Rectangle().fill(Color.white).cornerRadius(30, corners: [.bottomLeft, .bottomRight]))
    }
}

struct SupportUsView_Previews: PreviewProvider {
    static var previews: some View {
        SupportUsView(isShowingDonationView: .constant(false))
    }
}
