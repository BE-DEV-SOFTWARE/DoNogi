//
//  ChatViewModel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 07/12/2023.
//

import SwiftUI

@MainActor
class ChatViewModel: ObservableObject {
    enum State {
        case na
        case loading
        case success(data: [Conversation])
        case failed(error: Error)
    }
    
    @Published private(set) var state: State = .na
    
    private let service: ConversationService
    
    init(service: ConversationService) {
        self.service = service
    }
    
    func getConversations() async {
        self.state = .loading
        
        do {
            let conversation = try await service.getConversations()
            self.state = .success(data: conversation)
        } catch {
            self.state = .failed(error: error)
        }
    }
}
