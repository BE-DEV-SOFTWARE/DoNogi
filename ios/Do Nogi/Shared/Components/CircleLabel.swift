//
//  CircleLabel.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 11/05/2023.
//

import SwiftUI

struct CircleLabel: View {
    @Environment(\.dismiss) private var dismiss
    var isCircled: Bool = true
    var color: Color = .white
    var circleColor: Color = .white
    var icon: Image = .chevronLeft
    var fontWeight: Font.Weight = .bold
    
    var body: some View {
        ZStack {
            isCircled ?
            Circle()
                .fill(circleColor)
                .frame(width: 50, height: 50)
                .regularShadow(color: .darkBeige.opacity(0.2))
            : nil
            icon
                .resizable()
                .scaledToFit()
                .frame(width: 18, height: 18)
                .fontWeight(fontWeight)
                .foregroundColor(color)
        }
        .padding(.vertical)
    }
}
struct UltraThinCircleLabel: View {
    @Environment(\.dismiss) private var dismiss
    var isCircled: Bool = true
    var color: Color = .white
    var circleColor: Color = .white
    var icon: Image = .chevronLeft
    var fontWeight: Font.Weight = .bold
    
    var body: some View {
        ZStack {
                Circle()
                    .fill(circleColor)
                    .frame(width: 50, height: 50)
                    .regularShadow(color: .darkBeige.opacity(0.2))
                    .background(.ultraThinMaterial.opacity(0.6), in: Circle())
            icon
                .resizable()
                .scaledToFit()
                .frame(width: 18, height: 18)
                .fontWeight(fontWeight)
                .foregroundColor(color)
        }
        .padding(.vertical)
    }
}


//button style like profilebutton, backbutton,opacity,
struct CirclePicture_Previews: PreviewProvider {
    static var previews: some View {
        ZStack {
            Text("hjdsfksdfakfdskafs")
//            Color.white
            CircleLabel(isCircled: true, color: .black, circleColor: .white, icon: .chevronRight, fontWeight: .medium)
                .preferredColorScheme(.dark)
        }
    }
}
