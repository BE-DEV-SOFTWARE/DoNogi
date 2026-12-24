//
//  LoginBackground.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 21/07/2023.
//

import SwiftUI

struct LoginBackground: View {
    var body: some View {
       BackgroundGradient()
        .overlay(
            Image.loginPetsImage
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(maxHeight: .infinity, alignment: .bottom)
                .ignoresSafeArea()
        )
    }
}

#if DEBUG
struct LoginBackground_Previews: PreviewProvider {
    static var previews: some View {
        LoginBackground()
    }
}
#endif
