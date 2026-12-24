//
//  SupportUsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/10/2023.
//

import SwiftUI


struct SupportUsHeader: View {
    @Environment(\.openURL) private var openURL
    @State private var isShowingSupportUsView: Bool = false
    
    var body: some View {
        ZStack {
            Image.donationBackground
                .resizable()
                .frame(height: 450)
                .cornerRadius(30, corners: [.bottomLeft, .bottomRight])
            VStack(alignment: .center, spacing: 24) {
                //TODO: Put this back when donation will be active
//                VStack(alignment: .leading, spacing: -10) {
//                    Text("Would you like to")
//                        .font(.poppinsBold(size: 24, fixed: true))
//
//                    Text("support us?")
//                        .font(.poppinsBold(size: 48, fixed: true))
//                }
//                VStack(alignment: .leading) {
//                    Text("Follow us!")
//                        .font(.poppinsBold(size: 48))
//                }
                Text("Follow us!")
                    .font(.poppinsBold(size: 35))
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 30)
                .frame(maxWidth: .infinity, alignment: .center)
                .foregroundStyle(LinearGradient.lightBrown)
                .padding(.horizontal)
                
                Image.dogWithFrisbee
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: 200)
                //TODO: Put this back when donation will be active
//                Button {
//                    isShowingSupportUsView.toggle()
//                } label: {
//                    Text("Yes, I'd like to help!")
//                }
                Button("Check our social media!") {
                    openURL(Constant.Links.instagram)
                }
                .buttonStyle(Primary(isGradient: true, maxHeight: 54))
                .padding(.horizontal, 28)
                .regularShadow(color: .ctaButtonBrown.opacity(0.6), radius: 8)
            }
            .padding(.top)
            .frame(maxWidth: .infinity)
            
        }
        .padding(.bottom, 2)
        .padding(.horizontal, 2)
        .background(
            Rectangle().fill(
                Color.white).cornerRadius(30, corners: [.bottomLeft, .bottomRight])
        )
        .ignoresSafeArea(edges: .top)
//        .fullScreenCover(isPresented: $isShowingSupportUsView) {
//            DonationView()
//        }
    }
}

#Preview {
    VStack {
        SupportUsHeader()
        Spacer()
    }
    .background(
        Color.orange
    )
}
