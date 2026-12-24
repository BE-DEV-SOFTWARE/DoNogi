//
//  CustomSwitch.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 18/05/2023.
//

import SwiftUI

struct CustomSwitch: View {
    @State var isOn: Bool = false
    @Namespace private var circleAnimation
    
    var body: some View {
        Button{
            withAnimation {
                isOn.toggle()
            }
        } label: {
            HStack {
                Image.pawSolid
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .padding(6)
                    .foregroundColor(isOn ? .white : .gray)
                    .background(
                        Group {
                            if isOn {
                                Circle()
                                    .fill(LinearGradient.brown)
                                    .matchedGeometryEffect(id: "circleAnimation", in: circleAnimation)
                            } else {
                                Circle()
                                    .fill(Color.gray)
                                    .matchedGeometryEffect(id: "circleAnimation", in: circleAnimation)
                            }
                        }
                    )
                    .frame(maxWidth: .infinity, alignment: isOn ? .trailing : .leading)
            }
        }
        .frame(width: 64, height: 27)
        .padding(6)
        .overlay(
            Button{
                withAnimation {
                    isOn.toggle()
                }
            }label: {
                HStack {
                    Image(isOn ? "PawSolid" : "")
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 22)
                        .padding(6)
                        .foregroundColor(.white)
                        .background(
                            Group {
                                if isOn {
                                    Circle()
                                        .fill(LinearGradient.brown)
                                        .matchedGeometryEffect(id: "circleAnimation", in: circleAnimation)
                                } else {
                                    Circle()
                                        .fill(Color.gray)
                                        .matchedGeometryEffect(id: "circleAnimation", in: circleAnimation)
                                }
                            }
                        )
                        .frame(maxWidth: .infinity, alignment: isOn ? .trailing : .leading)
                }
            }
                .padding(.horizontal, 8)
        )
    }
}

struct CustomSwitch_Previews: PreviewProvider {
    static var previews: some View {
        CustomSwitch(isOn: true)
    }
}
