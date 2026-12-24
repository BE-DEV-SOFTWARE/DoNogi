//
//  MessagesView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI
import Inject

struct ConversationListView: View {
    @ObservedObject private var iO = Inject.observer
    @StateObject private var chatVM = ConversationListViewModel(service: ConversationService())
    @State private var interlocutor = User.defaultData
    @State private var isShowingChatView = false
    @State var isMessageUnread = true
    @State private var selectedConversation: Conversation?
    
    var body: some View {
        AuthenticatedView(role: .user) { token, currentUser  in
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
                await chatVM.getConversation(token: token)
            }
            .background (
                ZStack {
                    if let selectedConversation {
                        NavigationLink(
                            destination: ChatView(conversation: selectedConversation),
                            isActive: $isShowingChatView
                        ) {
                            EmptyView()
                        }
                    }
                }
            )
        }
        .enableInjection()
    }
    
    @ViewBuilder
      private func Conversations() -> some View {
          switch chatVM.state {
          case .loading:
              ProgressView()
          case .success(let conversations):
              let sortedConversations = conversations.sorted { $0.lastMessage.creationDate > $1.lastMessage.creationDate }
              
              ForEach(sortedConversations.indices, id: \.self) { index in
                  let conversation = sortedConversations[index]
                  
                  Divider()
                  
                  InterlocutorCellView(isRead: conversation.lastMessage.isRead, conversation: conversation)
                      .onTapGesture {
                          selectedConversation = conversation
                          isShowingChatView.toggle()
                          print(conversation)
                      }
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
            .font(.poppinsBold(fontSize: 28))
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.leading)
    }
}

#if DEBUG
struct MessagesView_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        
        NavigationView {
            ConversationListView()
        }
        .environmentObject(userVM)
    }
}
#endif
