//
//  GradientBadge.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 01/09/2023.
//

import SwiftUI

struct GradientBadge: View {
    var number: Int
    var body: some View {
        ZStack {
            Circle()
                .fill(LinearGradient.lightBrown)
                .frame(width: 26, height: 26)
            Text("\(number)")
                .font(.poppinsSemiBold(size: 14))
                .foregroundColor(.white)
        }
        .padding(.bottom, 42)
        .padding(.leading, 30)
    }
}

struct GradientBadge_Previews: PreviewProvider {
    static var previews: some View {
        GradientBadge(number: 1)
    }
}
