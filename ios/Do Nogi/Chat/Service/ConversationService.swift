//
//  ConversationService.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/12/2023.
//

import SwiftUI

struct ConversationService {
    func getConversations() async throws -> [Conversation] {
        let request = try NetworkManager.shared.createRequest(endpoint: "conversations", method: .get)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func createConversation(adId: UUID) async throws -> InitialConversation {
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/\(adId.uuidString)/conversation", method: .post)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func getConversationById(convId: UUID) async throws -> ConversationSolo {
        let request = try NetworkManager.shared.createRequest(endpoint: "conversations/\(convId.uuidString)", method: .get)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func markConversationAsRead(convId: UUID) async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "conversations/\(convId.uuidString)/read", method: .post)
        return try await NetworkManager.shared.fetch(request: request)
    }
    
    func sendMessage(convId: UUID, messageIn: MessageCreate) async throws -> Message {
        let request = try NetworkManager.shared.createRequest(endpoint: "conversations/\(convId.uuidString)", method: .post, payload: messageIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
}
