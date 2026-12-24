//
//  MessagesView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI


struct ConversationsView: View {
    @StateObject private var chatVM = ChatViewModel(service: ConversationService())
    @State private var isShowingChatView = false
    @State private var selectedConversation: Conversation?
    @State var isMessageUnread = true
    
    var body: some View {
        AuthenticatedView(role: .user) { currentUser  in
            ZStack {
                BackgroundGradient(isUsedForMessagesView: true)
                
                ScrollView {
                    VStack(spacing: 10) {
                        Title()
                        
                        Conversations()
                        
                        Spacer()
                    }
                }
            }
            .task {
                await chatVM.getConversations()
            }
            .background (
                Group {
                    if let selectedConversation {
                        NavigationLink(
                            destination:
                                NavigationView {
                                    ChatView(conversationId: selectedConversation.id)
                                }
                            ,
                            isActive: $isShowingChatView
                        ) {
                            EmptyView()
                        }
                    }
                }
            )
        }
    }
    
    @ViewBuilder
    private func Conversations() -> some View {
        switch chatVM.state {
        case .loading:
            ProgressView()
        case .success(let conversations):
            let sortedConversations = conversations.sorted { $0.lastMessage.createdAt > $1.lastMessage.createdAt }
            
            ForEach(sortedConversations.indices, id: \.self) { index in
                let conversation = sortedConversations[index]
                
                Divider()
                Button {
                    selectedConversation = conversation
                    isShowingChatView = true
                } label : {
                    ConversationRow(conversation: conversation)
                        .background {
                            Color.white.opacity(0.001)
                        }
                }
                .buttonStyle(.plain)
                if index == sortedConversations.indices.last {
                    Divider()
                }
            }
        case .failed(let error):
            Text("Cannot load conversations: \(error.localizedDescription)")
        default:
            Text("This should not happen")
        }
    }
    
    @ViewBuilder
    private func Title() -> some View {
        Text("Messages")
            .font(.poppinsBold(size: 28))
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.leading)
            .padding(.top, ScreenSize.isHeightLessThan670 ? 102 : 32)
    }
}

#if DEBUG
struct MessagesView_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        NavigationView {
            ConversationsView()
        }
        .environmentObject(userVM)
    }
}
#endif
