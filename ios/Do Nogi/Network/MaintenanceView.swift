//
//  MaintenanceView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 02/11/2023.
//

import SwiftUI

struct MaintenanceView: View {
    var body: some View {
        ZStack {
            Image.dogDigging
                .resizable()
                .edgesIgnoringSafeArea(.all)
        }
        .overlay(
            VStack(alignment: .leading) {
                Text("Sniffing out fixes!")
                    .font(ScreenSize.isHeightLessThan670 ? .poppinsBold(size: 36) : .poppinsBold(size: 40))
                    .foregroundStyle(LinearGradient.lightBrown)
                
                Text("Currently Do Nogi is under maintenance. Please wait, we will be back soon! 🐾")
                    .font(ScreenSize.isHeightLessThan670 ? .poppinsRegular(size: 16) : .poppinsRegular(size: 18))
                    .foregroundStyle(Color.regularGray)
            }
                .offset(y: 195)
                .padding(.horizontal)
        )
    }
}

#if DEBUG
struct MaintenanceView_Previews: PreviewProvider {
    static var previews: some View {
        Group {
            MaintenanceView()
                .previewDevice(PreviewDevice(rawValue: "iPhone SE (3rd generation)"))
                .previewDisplayName("iPhone SE (3rd generation)")
            
            MaintenanceView()
                .previewDevice(PreviewDevice(rawValue: "iPhone 15"))
                .previewDisplayName("iPhone 15")
            
            MaintenanceView()
                .previewDevice(PreviewDevice(rawValue: "iPhone 14 Pro Max"))
                .previewDisplayName("iPhone 15 Pro Max")
        }
    }
}
#endif
