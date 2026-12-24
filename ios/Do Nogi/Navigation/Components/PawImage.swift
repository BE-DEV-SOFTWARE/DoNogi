//
//  PawImage.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/11/2023.
//

import SwiftUI

struct PawImage: View {
    @EnvironmentObject private var animationVM: SplashViewAnimationViewModel
    
    var index: Int
    var pawPosition: PawPosition
    
    private var position: CGPoint { pawPosition.position(index: index) }
    
    var body: some View {
        if animationVM.elapsedTime >= Float(index) * animationVM.pawsApprersEvery {
            withAnimation {
                Image.pawSplashScreen
                    .resizable()
                    .foregroundColor(pawPosition.color)
                    .frame(width: 53, height: 53)
                    .position(position)
            }
        }
    }
}

#Preview {
    PawImage(index: 1, pawPosition: .top)
}
