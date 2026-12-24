//
//  Conversation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 07/12/2023.
//

import SwiftUI

struct Conversation: Decodable, Hashable, Equatable, Identifiable {
    var id: UUID
    var isRead: Bool?
    var contactUsername: String
    var lastMessage: Message
}

struct ConversationSolo: Decodable, Hashable, Equatable, Identifiable {
    var id: UUID
    var messages: [Message]
    var contactUsername: String
    var advertisement: Ad
}

struct InitialConversation: Decodable, Hashable, Equatable, Identifiable {
    var id: UUID
}

fileprivate let usernames: [String] = [
    "user123",
    "blueSky",
    "sunnyDay2023",
    "nightOwl",
    "happyCamper",
    "travelBug",
    "bookWorm",
    "techGeek",
    "natureLover",
    "fitnessFreak"
]

extension Conversation {
    static let defaultData: [Conversation] = (0 ..< 10).map { _ in
        Conversation(
            id: UUID(),
            isRead: Bool.random(),
            contactUsername: usernames.randomElement()!,
            lastMessage: Message.defaultData.randomElement()!
            )
    }
}


