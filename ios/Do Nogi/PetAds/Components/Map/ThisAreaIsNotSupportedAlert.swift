//
//  ThisAreaIsNotSupportedAlert.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/12/2023.
//

import SwiftUI

struct ThisAreIsNotSupportedAlert: View {
    var alertOffset: CGFloat
    
    var body: some View {
        VStack {
            Text("This area is not supported")
                .font(.poppinsSemiBold(size: 16))
                .padding(8)
                .foregroundColor(.white)
                .background(Capsule().fill(LinearGradient.lightBrown))
                .overlay(
                    VStack(spacing: 0) {
                        Image.dogHead
                            .resizable()
                            .frame(width: 44, height: 44)
                        
                        Image.dogPaws
                            .offset(y: -6)
                    }
                        .offset(y: -35)
                )
        }
        .offset(y: alertOffset)
        .mask {
            Rectangle()
                .frame(height: 120)
                .offset(y: -70)
        }
    }
}

#Preview {
    ThisAreIsNotSupportedAlert(alertOffset: 70)
}
