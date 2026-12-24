//
//  ChatVIew.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/09/2023.
//

import SwiftUI
import AdaptiveSheet

struct ChatView: View {
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @State private var conversation: ConversationSolo?
    @State private var textfieldInput = ""
    @State private var isShowingChatSettings = false
    @State private var scrollOffset: CGFloat = 0
    @State private var isShowingBluredBackground = false
    @State private var isShowingAdPreview = false
    @State private var showBlockUserAlert = false
    @State private var isShowingToolBarDependingOnError = true
    var conversationId: UUID
    var isOpenedFromDetailedPetAdView = false
    
    // To remove when BE will do its job
    private var sortedMessages: [Message] {
        guard let messages = conversation?.messages else { return [] }
        return messages.sorted(by: { $0.createdAt < $1.createdAt })
    }
    
    private var indexToScrollTo: Int {
        guard let messages = conversation?.messages else { return 0}
        return messages.count - 1
    }
    
    private var messages: [Message] {
        guard let messages = conversation?.messages else { return [] }
        return messages
    }
    
    private var computedOffsetToShowBackground: CGFloat {
        if ScreenSize.isHeightLessThan670 {
            return 58
        } else {
            return 85
        }
    }
    
    var body: some View {
        AuthenticatedView(role: .user) { currentUser in
            ZStack {
                BackgroundGradient()
                VStack {
                    ScrollView(showsIndicators: false) {
                        ScrollViewReader { proxy in
                            ForEach(Array(sortedMessages.enumerated()), id: \.1.id) { (index, message) in
                                //TODO: CurrentUserID to change
                                MessageRow(message: message, currentUserID: currentUser.id)
                                    .listRowSeparator(.hidden)
                                    .listRowBackground(Color.clear)
                                    .id(index)
                                    .padding(.top, index == 0 ? 110 : 0)
                            }
                            .background(
                                ScrollViewObserver()
                            )
                            //FIXME: Not showing the last element
                            .onAppear {
                                let lastIndex = messages.count - 2
                                if lastIndex >= 0 {
                                    proxy.scrollTo(lastIndex, anchor: UnitPoint(x: 0.5, y: 0.99))
                                }
                            }
                            .onChange(of: messages.count) { newValue in
                                withAnimation(.spring()){
                                    proxy.scrollTo(indexToScrollTo,anchor: .top)
                                }
                            }
                        }
                        .padding(.bottom, 95)
                        .listStyle(.insetGrouped)
                    }
                }
                .padding()
                .alert(isPresented: $showBlockUserAlert) {
                    Alert(
                        title: Text("Are you sure you want to block this user?"),
                        primaryButton: .destructive(Text("Yes")) {
                            Task {
                                do {
                                    _ = try await UserService().blockUser( userToBlock: conversation!.contactUsername
                                    )
                                    dismiss()
                                } catch {
                                    errorVM.setContent(error)
                                    errorVM.showBanner()
                                }
                            }
                        },
                        secondaryButton: .cancel(Text("Cancel"))
                    )
                }
                MessageArea()
            }
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    if isShowingToolBarDependingOnError {
                        LeadingToolbarButton()
                    }
                }
                ToolbarItem(placement: .navigation) {
                    if isShowingToolBarDependingOnError {
                        ToolbarContent()
                    }
                }
                //FIXME: fix of block feature in future
//                ToolbarItem(placement: .navigationBarTrailing) {
//                    if isShowingToolBarDependingOnError {
//                        TrailingToolbarButton()
//                    }
//                }
            }
            .navigationBarBackButtonHidden()
            .overlay (
                VStack {
                    PetAdvertisementPreview()
                    Spacer()
                }
                    .background(
                        Rectangle().fill(.ultraThinMaterial.opacity(isShowingBluredBackground ? 1 : 0))
                            .frame(height: ScreenSize.isHeightLessThan670 ? 170 : 210)
                            .edgesIgnoringSafeArea(.top)
                            .frame(maxHeight: .infinity, alignment: .top)
                    )
            )
            .onAppear {
                // Create a timer that fetch the conversation every 30 seconds
                let timer = Timer.scheduledTimer(withTimeInterval: 30.0, repeats: true) { _ in
                    // Avoid reloading conversation when petAd preview sheet is displayed
                    guard !isShowingAdPreview else { return }
                    Task { @MainActor in
                        do {
                            conversation = try await ConversationService().getConversationById(convId: conversationId)
                         try await ConversationService().markConversationAsRead(convId: conversationId)
                        } catch {
                            isShowingToolBarDependingOnError = false
                            errorVM.setContent(error)
                            errorVM.showBanner()
                            dismiss()
                        }
                    }
                }
                // Start the timer immediately
                timer.fire()
            }
            .onTapGesture {
                isShowingChatSettings = false
            }
            .overlay (
                VStack {
                    HStack {
                        Spacer()
                        if isShowingChatSettings {
                            ChatOptionMenu(showBlockUserAlert: $showBlockUserAlert)
                        }
                    }
                    Spacer()
                }
                    .padding()
            )
            //For some reason sheet is not working and is automatically dismissed
            //NavigationLink makes sens from a navigation standpoint (back arrow) and works as expected
            .background {
                if let petAd = conversation?.advertisement {
                    NavigationLink(
                        destination: DetailedPetAdView(
                            isOpenedFromChatView: true,
                            petAd: petAd
                        ),
                        isActive: $isShowingAdPreview
                    ) { EmptyView() }
                }
            }
        }
        .banner(model: errorVM)
    }
    
    
    private func addMessage() {
        if !textfieldInput.isEmpty {
            let messageIn = MessageCreate(content: textfieldInput)
            Task {
                _ = try await ConversationService().sendMessage( convId: conversationId, messageIn: messageIn)
                conversation = try await ConversationService().getConversationById(convId: conversationId)
            }
            textfieldInput = ""
        }
    }
    
    @ViewBuilder
    private func ScrollViewObserver() -> some View {
        GeometryReader { contentGeometry in
            Color.clear.onAppear {
                scrollOffset = contentGeometry.frame(in: .global).minY
            }
            .onChange(of: contentGeometry.frame(in: .global).minY) { newOffset in
                scrollOffset = newOffset
                if newOffset < computedOffsetToShowBackground {
                    withAnimation {
                        isShowingBluredBackground = true
                    }
                } else {
                    withAnimation {
                        isShowingBluredBackground = false
                    }
                }
            }
        }
    }
    
    @ViewBuilder
    private func PetAdvertisementPicture(scaleEffect: CGFloat, cornerRadius: CGFloat) -> some View {
        if let conversation {
            AsyncImage(url: URL(string: conversation.advertisement.pictures.first ?? "")) { image in
                image
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .scaleEffect(scaleEffect)
                    .frame(height: 80)
                    .cornerRadius(cornerRadius, corners: [.topLeft, .bottomLeft])
            } placeholder: {
                Rectangle()
                    .fill(Color.clear)
                    .cornerRadius(16, corners: [.topLeft, .bottomLeft])
            }
        }
    }
    
    @ViewBuilder
    private func PetAdvertisementPreview() -> some View {
        HStack(spacing: 0) {
            PetAdvertisementPicture(scaleEffect: 1, cornerRadius: 16)
            
            Button {
                if isOpenedFromDetailedPetAdView {
                    dismiss()
                } else {
                    isShowingAdPreview = true
                }
            } label: {
                Rectangle()
                    .fill(Color.white.opacity(0.9))
                    .background(.ultraThinMaterial.opacity(0.5))
                    .background(
                        PetAdvertisementPicture(scaleEffect: 2, cornerRadius: 0)
                    )
                    .cornerRadius(16, corners: ((conversation?.advertisement.pictures.first) != nil) ? [.topRight, .bottomRight] : [.allCorners])
                    .overlay(
                        HStack {
                            Text("View pet")
                                .font(.poppinsSemiBold(size: 20))
                                .foregroundStyle(Color.regularGray)
                            
                            Spacer()
                            
                            Image.chevronRight
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .frame(width: 13, height: 24)
                                .fontWeight(.medium)
                                .foregroundStyle(Color.regularGray)
                        }
                            .padding(.horizontal, 16)
                            
                    )
            }.buttonStyle(.plain)
        }
        .overlay(
            Rectangle()
                .fill(Color.clear)
                .cornerRadius(16, corners: .allCorners, borderColor: .white, borderWidth: 4)
        )
        .frame(height: 80)
        .padding(.horizontal, 24)
        .padding(.top)
    }
    
    @ViewBuilder
    private func LeadingToolbarButton() -> some View {
        Button {
            dismiss()
        } label: {
            Image.chevronLeft
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 25, height: 18)
                .fontWeight(.semibold)
                .foregroundColor(.regularGray)
                .padding()
                .background(Circle().fill(Color.white))
                .regularShadow(color: .darkBeige.opacity(0.15))
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func ToolbarContent() -> some View {
        Text(conversation?.contactUsername ?? "Loading…")
            .font(.poppinsBold(size: 24))
            .foregroundStyle(LinearGradient.lightBrown)
            .frame(width: UIScreen.main.bounds.width / 1.8)
    }
    
    @ViewBuilder
    private func TrailingToolbarButton() -> some View {
        Button {
            isShowingChatSettings.toggle()
        } label: {
            Image(systemName: "ellipsis")
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 25, height: 18)
                .fontWeight(.semibold)
                .foregroundColor(.regularGray)
                .padding()
                .background(Circle().fill(Color.white))
                .regularShadow(color: .darkBeige.opacity(0.15))
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func MessageArea() -> some View {
        ZStack {
            Rectangle().fill(Color.white).cornerRadius(40, corners: [.topLeft, .topRight])
                .frame(height: 110)
            SendMessageField(message: $textfieldInput, sendMessageAction: addMessage)
                .padding(.horizontal, 24)
                .padding(.top)
                .padding(.bottom, 20)
        }
        .frame(maxHeight: .infinity, alignment: .bottom)
        .ignoresSafeArea(.container)
    }
}

struct ChatView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            ChatView(conversationId: Conversation.defaultData[0].id)
        }
    }
}
