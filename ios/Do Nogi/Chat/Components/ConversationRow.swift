//
//  InterlocutorCellView.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 15/10/2023.
//

import SwiftUI

struct ConversationRow: View {
    var conversation: Conversation
    
//    var formattedDate: String {
        //TODO: Change the date by value from the API
//        return DateFormatter.stringAccordingToTheDateFormat(Date())
//    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text(conversation.contactUsername)
                .font(conversation.isRead ?? true ? .poppinsMedium(size: 20) : .poppinsBold(size: 20))
                    .foregroundStyle(conversation.isRead ?? true ? LinearGradient(color: .regularGray) : LinearGradient.lightBrown)
                
                Spacer()
                
                HStack {
                    Text(DateFormatter.stringAccordingToTheDateFormat(conversation.lastMessage.createdAt))
                }
                .font(.poppinsMedium(size: 18))
                .foregroundColor(.black.opacity(0.6))
            }
            HStack {
                Text(conversation.lastMessage.content)
                    .multilineTextAlignment(.leading)
                    .font(.poppinsRegular(size: 16))
                    .foregroundStyle(conversation.isRead ?? true ? .regularGray : Color.black )
                
                Spacer()
                
                if !(conversation.isRead ?? true) {
                    Image.pawFilled
                        .frame(width: 28, height: 28)
                        .padding(6)
                }
            }
        }
        .padding(.horizontal, 24)
        .frame(maxWidth: .infinity)
    }
}

struct InterlocutorCellView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            ConversationRow(conversation: Conversation.defaultData[0])
        }
    }
}
