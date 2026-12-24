//
//  SendMessageField.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI

struct SendMessageField: View {
    @Binding var message: String
    var sendMessageAction: () -> Void
    
    var body: some View {
        VStack {
            HStack(spacing: 0) {
//                HStack(spacing: 8) {
//                    //TODO: Provide logic with sending image
//                    Button {} label: {
//                        Image.camera
//                            .resizable()
//                            .aspectRatio(contentMode: .fit)
//                            .frame(width: 20)
//                            .foregroundColor(Color.semiGray)
//                            .padding(.leading, 20)
//                    }
                    TextField("Type your message...", text: $message)
                        .padding()
//                }
                .background(
                    Rectangle().fill(Color.white)
                        .cornerRadius(36, corners: [.topLeft, .bottomLeft], borderColor: Color.gray.opacity(0.5), borderWidth: 2)
                )
                Button {
                    sendMessageAction()
                } label: {
                    VStack {
                        Image(systemName: "paperplane")
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .fontWeight(.semibold)
                            .frame(width: 26, height: 26)
                            .rotationEffect(Angle(degrees: 45))
                            .padding(.trailing, 8)
                            .foregroundColor(.white)
                    }
                    .padding(14)
                    .padding(.horizontal, 2)
                    .background(
                        Rectangle()
                            .fill(
                                LinearGradient.lightBrown
                            )
                            .cornerRadius(36, corners: [.topRight, .bottomRight])
                    )
                }
                .buttonStyle(.plain)
            }
        }
    }
}

struct SendMessageField_Previews: PreviewProvider {
    static var previews: some View {
        SendMessageField(message: .constant("Default message"), sendMessageAction: {})
    }
}
