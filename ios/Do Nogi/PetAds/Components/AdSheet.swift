//
//  AdSheet.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 17/07/2023.
//

import SwiftUI

struct AdSheet: View {
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        VStack {
            Image.adDogImage
                .resizable()
                .aspectRatio(contentMode: .fit)
                .padding(.bottom, 8)
            VStack {
                Text("We noticed that you were scrolling a lot to look for lost pet.")
                Text("Do you want to add an ad with the filters you are using?")
                    .font(.poppinsSemiBold(size: 20))
            }
            .font(.poppinsRegular(size: 20))
            .multilineTextAlignment(.center)
            .padding(.bottom, 28)
            
            VStack(spacing: 16) {
                Button { dismiss() } label: {
                    Text("Not now")
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .shadow(color: .gray.opacity(0.4), radius: 7, x: 0, y: 0)
                .buttonStyle(Primary())
                
                Button { dismiss() } label: {
                    Text("Yes, I want to add an ad!")
                }
                .shadow(color: .regularBrown.opacity(0.4), radius: 7, x: 0, y: 0)
                .buttonStyle(Primary(isGradient: true))
            }
        }
        .padding()
        .background(Rectangle().fill(Color.white)
            .cornerRadius(46, corners: [.topLeft, .topRight]))
    }
}

struct AdSheet_Previews: PreviewProvider {
    static var previews: some View {
        AdSheet()
    }
}
