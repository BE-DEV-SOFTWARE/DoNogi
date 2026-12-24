//
//  BackgroundGradient.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/05/2023.
//

import SwiftUI

struct BackgroundGradient: View {
    var isUsedForMessagesView: Bool = false
    
    var body: some View {
        ZStack {
            if !isUsedForMessagesView {
                Color("YellowTestBackground")
            }
            VStack {
                HStack {
                    Ellipse()
                        .foregroundColor(.basicYellow)
                    Ellipse()
                        .foregroundColor(.basicBrown)
                }
                .opacity(isUsedForMessagesView ? 0.3 : 0.55)
                .frame(height: 188)
                
                Spacer()
                
                if isUsedForMessagesView {
                    Ellipse()
                        .frame(height: 188)
                        .foregroundColor(.white)
                    Ellipse()
                        .frame(height: 188)
                        .foregroundColor(.white)
                }
                Spacer()
                
                HStack {
                    Ellipse()
                        .foregroundColor(.basicYellow)
                    Ellipse()
                        .foregroundColor(.basicBrown)
                }
                .opacity(isUsedForMessagesView ? 0.3 : 0.55)
                .frame(height: 188)
            }
        }
        .blur(radius: 120)
     }
}

#if DEBUG
struct BackgroundGradient_Previews: PreviewProvider {
    static var previews: some View {
        BackgroundGradient()
    }
}
#endif
