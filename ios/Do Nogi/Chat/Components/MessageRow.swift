//
//  MessageRow.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI

struct MessageRow: View {
    let message: Message
    let currentUserID: UUID
    private var isSender: Bool {
        currentUserID == message.senderId
    }
    
    var body: some View {
        HStack {
            if isSender {
                HStack(spacing: 6) {
                    Text(DateFormatter.formattedDateDescription(message.createdAt))
                        .textCase(.lowercase)
                }
                .font(.poppinsRegular(size: 14))
                .foregroundColor(.regularGray)
                Spacer()
                Text(message.content)
                    .font(isSender ? .poppinsMedium(size: 16) : .poppinsRegular(size: 16))
                    .foregroundColor(isSender ? Color.white : Color.black)
                    .padding()
                    .background(
                        RoundedRectangle(cornerRadius: 20)
                            .fill(
                                LinearGradient.lightBrown
                            )
                    )
            } else {
                Text(message.content)
                    .font(.poppinsRegular(size: 16))
                    .foregroundColor(isSender ? Color.white : Color.black)
                    .padding()
                    .background(
                        RoundedRectangle(cornerRadius: 20)
                            .fill(Color.white)
                    )
                Spacer()
                HStack(spacing: 6) {
                    Text("today")
                    Text(DateFormatter.todayTimeToString(message.createdAt))
                }
                .font(.poppinsRegular(size: 14))
                .foregroundColor(.regularGray)
            }
        }
        .padding(.vertical, 8)
    }
}

struct MessageRow_Previews: PreviewProvider {
    static var previews: some View {
        MessageRow(message: Message.defaultData[0], currentUserID: UUID())
    }
}
