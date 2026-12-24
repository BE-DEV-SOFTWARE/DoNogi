//
//  Message.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI

struct Message: Identifiable, Decodable, Equatable, Hashable {
    var id: UUID
    var senderId: UUID
    var receiverId: UUID
    var content: String
    var isRead: Bool
    var createdAt: Date
}

struct MessageCreate: Encodable {
    var content: String
}

fileprivate let smsMessages: [String] = [
    "Hi there! How are you?",
    "Don't forget our meeting at 10am.",
    "Happy Birthday! Have a great day!",
    "Can you call me back when you're free?",
    "Let's catch up for coffee this weekend.",
    "Reminder: Doctor's appointment at 3pm today.",
    "Thinking of you and sending good vibes!",
    "Urgent: Please check your email ASAP.",
    "Safe travels! Let me know when you land.",
    "Good night! Talk to you tomorrow."
]


extension Message {
    static var defaultData: [Message] = (0 ..< 10).map { _ in
        Message(
            id: UUID(),
            senderId: UUID(),
            receiverId: UUID(),
            content: smsMessages.randomElement()!, 
            isRead: Bool.random(),
            createdAt: Date()
        )
    }
}
