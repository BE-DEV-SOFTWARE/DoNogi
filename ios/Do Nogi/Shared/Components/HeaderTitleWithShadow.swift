//
//  ShadowEffectAndAddOnImage.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 16/05/2023.
//

import SwiftUI

struct HeaderTitleWithShadow: View {
    var text: LocalizedStringKey = "Let’s find your furry \nfriend!"

    var body: some View {
        VStack {
            Spacer()
            Spacer()
            Text(text)
                .font(.poppinsBold(size: 28))
                .frame(maxWidth: .infinity, alignment: .leading)
                .foregroundColor(.white)
                .padding()
                .background(
                    HStack {
                        Circle()
                            .fill(Color.lightBrown)
                            .frame(width: 200, height: 300)
                            .offset(x: -40, y: -40)
                            .blur(radius: 60)
                        Spacer()
                    }
                )
        }
    }
}

#if DEBUG
struct ShadowEffectAndAdOnImage_Previews: PreviewProvider {
    static var previews: some View {
        HeaderTitleWithShadow()
            .background(.black.opacity(1.0))
    }
}
#endif
