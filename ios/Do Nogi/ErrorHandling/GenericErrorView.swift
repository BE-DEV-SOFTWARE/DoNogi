//
//  GenericErrorView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 02/11/2023.
//

import SwiftUI

struct GenericErrorView: View {
    
    var image: Image {
        if ScreenSize.isHeightLessThan670 {
            return .pleadingDogErrorSE
        }
        return .pleadingDogError
    }
    
    var body: some View {
        VStack {
            image
                .resizable()
                .aspectRatio(contentMode: .fit)
            
            VStack(spacing: 8) {
                Text("Oupsy..!")
                    .font(ScreenSize.isHeightLessThan670 ? .poppinsBold(size: 48) : .poppinsBold(size: 64))
                    .foregroundStyle(LinearGradient.lightBrown)
                
                Text("Something went wrong, please give our team a little moment and try again later!")
                    .font(ScreenSize.isHeightLessThan670 ? .poppinsRegular(size: 14) : .poppinsRegular(size: 16))
                    .foregroundStyle(Color.regularGray)
            }
            .padding(.horizontal, 40)
                            .offset(y: ScreenSize.isHeightLessThan670 ? -30 : 0)
            
            Spacer()
        }
        .edgesIgnoringSafeArea(.top)
    }
}

#Preview {
    AppNavigation()
}
