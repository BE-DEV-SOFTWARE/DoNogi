//
//  DetailedPetAdView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 19/06/2023.
//

import SwiftUI
import MapKit
import AdaptiveSheet

struct DetailedPetAdView: View {
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.locale) private var locale
    @Environment(\.dismiss) private var dismiss
    //TODO: When Data model merged, update map
    @State private var selectedTabIndex = 0
    @State private var isShowingOptionMenu = false
    @State private var isShowingChatView = false
    @State private var conversationId: UUID?
    @State private var isLoading = false
    @State private var isShowingFoundConfirmView = false
    @State private var petGotFound = false
    @State private var petAdGotDeleted = false
    @State private var isShowingSignUpView = false
    @State private var isShowingDeleteAlert = false
    var isOpenedFromChatView = false
    @State var petAd: Ad
    var isMoreActionDisplayed: Bool {
        petAd.author?.username == userVM.currentUser?.username
    }
    
    var lastSeenLocationAddress: String {
        if let address = petAd.address, !address.isEmpty {
            return address
        } else {
            return "Warszawa"
        }
    }
    
    var body: some View {
        AuthenticatedView(role: .visitor) { currentUser in
            DetailedCustomToolbar(
                backAction: {
                    dismiss()}, moreAction: {
                        isShowingOptionMenu.toggle()
                    },
                isMoreActionDisplayed:  isMoreActionDisplayed
            ) {
                ScrollView {
                    VStack {
                        if petAd.pictures.isEmpty {
                            Text("No images on this ad this should not happen 😳")
                        } else  if petAd.pictures.count == 1 {
                            TabView(selection: $selectedTabIndex) {
                                AsyncImage(url: URL(string: petAd.pictures.first!)) { phase in
                                    switch phase {
                                    case .empty, .failure:
                                        ProgressView()
                                            .aspectRatio(contentMode: .fill)
                                    case .success(let image):
                                        image
                                            .resizable()
                                            .aspectRatio(contentMode: .fill)
                                        
                                    @unknown default:
                                        ProgressView()
                                    }
                                }}
                            .tabViewStyle(PageTabViewStyle(indexDisplayMode: .always))
                            .frame(height: 500)
                        } else {
                            TabView(selection: $selectedTabIndex) {
                                ForEach(petAd.pictures.indices, id: \.self) { index in
                                    AsyncImage(url: URL(string: petAd.pictures[index])) { phase in
                                        switch phase {
                                        case .empty, .failure:
                                            ProgressView()
                                                .aspectRatio(contentMode: .fill)
                                        case .success(let image):
                                            image
                                                .resizable()
                                                .aspectRatio(contentMode: .fill)
                                        @unknown default:
                                            ProgressView()
                                        }
                                    }
                                }
                            }
                            .tabViewStyle(PageTabViewStyle(indexDisplayMode: .always))
                            .frame(height: 500)
                        }
                        VStack(alignment: .leading, spacing: 16) {
                            TimeAndPersonWhoAdded()
                            
                            TextOfAdvertisement()
                            
                            FoundDate()
                            
                            PetCharacteristicRows(petAd: petAd)
                                .padding(.horizontal)
                            
                            Text(petAd.adType.locationText)
                                .font(.poppinsSemiBold(size: 20))
                                .padding(.horizontal, 25)
                            
                            LastSeenLocation()
                            
                            IdArea()
                        }
                        .background(Rectangle().fill(Color.white)
                            .cornerRadius(50, corners: [.topLeft, .topRight])
                        )
                        .offset(y: -90)
                        Spacer()
                    }
                }
                .adaptiveSheet(isPresented: $isShowingFoundConfirmView, onDismiss: {
                    if petGotFound {
                        dismiss()
                    }
                }, content: {
                    FoundConfirmationView(petAd: petAd, petGotFound: $petGotFound)
                })
                .alert(isPresented: $isShowingDeleteAlert) {
                    Alert(
                        title: Text("Delete Advertisement"),
                        message: Text("Are you sure you want to delete this advertisement?"),
                        primaryButton: .cancel(Text("Cancel")),
                        secondaryButton: .destructive(
                            Text("Delete"),
                            action: {
                                isShowingOptionMenu = false
                                Task {
                                    do {
                                        try await AdService().archive( adId: petAd.id)
                                        petAdGotDeleted = true
                                        dismiss()
                                    } catch {
                                        // Handle error
                                        print(error)
                                    }
                                }
                            }
                        )
                    )
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .onTapGesture {
                isShowingOptionMenu = false
            }
            .overlay(
                SendMessageButton(currentUser: currentUser)
            )
            .overlay (
                VStack {
                    HStack {
                        Spacer()
                        if isShowingOptionMenu {
                            DetailedPetAdOptionMenu(
                                petAdGotDeleted: $petAdGotDeleted,
                                isShowingFoundConfirmView: $isShowingFoundConfirmView,
                                isShowingDeleteConfirmation: $isShowingDeleteAlert,
                                isPetAdAuthor: petAd.author?.username == currentUser.username,
                                petAd: petAd
                            )
                        }
                    }
                    Spacer()
                }
                    .padding()
            )
            .navigationBarBackButtonHidden(true)
            .toolbarBackground(.clear, for: .navigationBar)
            .fullScreenCover(isPresented: $isShowingChatView) {
                if let conversationId {
                    NavigationView {
                        ChatView(
                            conversationId: conversationId,
                            isOpenedFromDetailedPetAdView: true
                        )
                    }
                }
            }
            .fullScreenCover(isPresented: $isShowingSignUpView) {
                UserAuthView(mode: .signUp, openedFromInviteToSugnUpView: true)
            }
            .task {
                do {
                    petAd = try await AdService().getSingleAd(adId: petAd.id)
                } catch {
                    errorVM.setContent(error)
                    errorVM.showBanner()
                }
            }
        }
    }
    
    //TODO: Add condition, only if the ad was created by someone, not by user
    @ViewBuilder
    private func SendMessageButton(currentUser: User) -> some View {
        if petAd.author?.username != currentUser.username {
            VStack {
                Spacer()
                Button(isOpenedFromChatView ? "Back to conversation" : "Send a message") {
                    sendMessage(currentUser: currentUser)
                }
                .regularShadow(color: .ctaButtonBrown.opacity(0.4), radius: 8)
                .padding(.horizontal)
                .padding(.bottom)
                .shadow(color: .regularBrown.opacity(0.3), radius: 5, x: 0, y: 0)
                .background(
                    VStack(spacing: 0) {
                        Rectangle().fill(Color.white)
                            .frame(height: 60)
                            .blur(radius: 15)
                        Rectangle().fill(Color.white)
                            .blur(radius: 10)
                            .frame(height: 20)
                        Rectangle().fill(Color.white)
                            .frame(height: 70)
                    }
                )
                .buttonStyle(Primary(loading: isLoading, isGradient: true))
            }
        }
    }
    
    private func sendMessage(currentUser: User) {
        guard currentUser.role == .user else {
            isShowingSignUpView = true
            return
        }
        guard !isOpenedFromChatView else { return dismiss() }
        isLoading = true
        Task {
            do {
                let initialConversation = try await ConversationService().createConversation(adId: petAd.id)
                conversationId = initialConversation.id
                isShowingChatView = true
            } catch {
                errorVM.setContent(error)
                errorVM.showBanner()
            }
            isLoading = false
        }
    }
    
    @ViewBuilder
    private func IdArea() -> some View {
        VStack(spacing: 16) {
            Rectangle()
                .frame(height: 0.8)
                .foregroundColor(.gray)
            Text("ID \(petAd.id)")
                .foregroundColor(.semiGray)
                .font(.poppinsRegular(size: 14))
        }
        .padding(.top, 8)
        .padding(.bottom, 24)
    }
    
    @ViewBuilder
    private func TextOfAdvertisement() -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(petAd.adType.title)
                .font(.poppinsBold(size: 28))
            
            if !petAd.description.isEmpty {
                Text(petAd.description)
                    .font(.poppinsRegular(size: 16))
                    .foregroundColor(.regularGray)
            }
        }
        .padding(.horizontal, 24)
    }
    
    @ViewBuilder
    private func TimeAndPersonWhoAdded() -> some View {
        HStack {
            HStack(spacing: 3){
                Text("Added")
                Text(DateFormatter.formattedDateDescription(petAd.createdAt))
                    .textCase(.lowercase)
            }
            .fixedSize(horizontal: true, vertical: false)
            .font(.poppinsRegular(size: 14))
            .foregroundColor(.semiGray)
            Spacer()
            
            Text(petAd.author?.username ?? "Loading…")
                .font(.poppinsBold(size: 16))
                .lineLimit(1)
                .minimumScaleFactor(0.5)
                .foregroundStyle(LinearGradient.lightBrown)
        }
        .padding(.top, 26)
        .padding(.horizontal, 40)
    }
    
    @ViewBuilder
    private func LastSeenLocation() -> some View {
        ZStack(alignment: .top){
            Map(coordinateRegion: .constant(petAd.mkRegion), interactionModes: [])
                .frame(height: 300)
                .frame(maxWidth: .infinity)
                .cornerRadius(26, corners: [.bottomLeft, .bottomRight])
                .overlay(
                    CustomMapAnnotation(coordinate: petAd.mkRegion.center)
                )
            HStack {
                Image.location
                    .foregroundStyle(.black)
                //TODO: modify to non nullable when API is updated
                Text(lastSeenLocationAddress)
                    .frame(height: 50)
                    .font(.poppinsRegular(size: 16))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(8)
            .background(.ultraThinMaterial.opacity(0.95))
        }
        .cornerRadius(26)
        .padding(.horizontal, 25)
    }
    
    @ViewBuilder
    private func FoundDate() -> some View {
        HStack {
            Spacer ()
            Group {
                Image.calendar
                    .frame(width: 10)
                    .padding(.horizontal, 5)
                Text(petAd.adType.dateText)
                    .font(.poppinsSemiBold(size: 16))
            }
            .foregroundStyle(LinearGradient.lightBrown)
            Text(DateFormatter.dayMonthYear.string(from: petAd.date))
                .foregroundColor(.semiGray)
                .font(.poppinsRegular(size: 16))
            Spacer()
        }
        .padding(14)
        .background(RoundedRectangle(cornerRadius: 25).fill(Color.white)
            .grayShadow(opacity: 0.5)
        )
        .padding(.horizontal, 23.5)
        .padding([.top, .bottom])
    }
}


struct FoundPetDetailView_Previews: PreviewProvider {
    static var previews: some View {
        CustomToolbar(
            navTitle: "Detailed",
            backAction: {},
            closeAction: {}, isCircled: true)
        {
            Text("Boom")
        }
    }
}
