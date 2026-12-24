//
//  EditProfileView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 08/08/2023.
//

import SwiftUI
import AdaptiveSheet

struct EditProfileView: View {
    @EnvironmentObject private var userVM: UserViewModel
    @Environment(\.dismiss) private var dismiss
    //Not available for the moment
//    @State private var isShowingPasswordSheet = false
//    @State private var isShowingEmailSheet = false
    @State private var userName: String = ""
    @State private var newNickname: String = ""
    @State private var isLoading = false
    
    var body: some View {
        AuthenticatedView(role: .user, inviteViewType: .fromSettings) { currentUser in
            AdvertisementLayout(
                navTitle: "Your profile",
                content: { ContentView(currentUser: currentUser) },
                continueButton: GoBackButton,
                backAction: { dismiss() },
                color: .regularGray
            )
            //Not available for the moment
//            .adaptiveSheet(isPresented: $isShowingPasswordSheet) {
//                PasswordEditionSheet()
//            }
//            .adaptiveSheet(isPresented: $isShowingEmailSheet) {
//                EmailEditionSheet(currentEmail: currentUser.email!)
//            }
            .onAppear{
                userName = currentUser.username!
            }
        }
    }
    
    @ViewBuilder
    private func ContentView(currentUser: User) -> some View {
        //TODO: Remove hardcoding for the value of the currentUser when backend will be implemented
        let provider = AuthType.email
        let isLoggedBySocialMedia = provider != .email
        VStack(spacing: 20) {
            if isLoggedBySocialMedia == true {
                HStack {
                    provider.imageName
                    Text(provider.displayText)
                        .font(.poppinsRegular(size: 18))
                        .foregroundColor(.regularGray)
                }
                .padding(.bottom)
                NicknameFieldProfile(currentUser: currentUser)
            } else {
                NicknameFieldProfile(currentUser: currentUser)
//                EditPasswordButton()
                EditEmailButton(currentUser: currentUser)
                
                Text("Edition of your profile is coming soon 🐾")
            }
        }
        .padding(.top, 20)
    }
    
    @ViewBuilder
    private func GoBackButton() -> some View {
        Button("Go back") {
            dismiss()
        }
        .regularShadow(color: isLoading ? .clear : .ctaButtonBrown.opacity(0.5), radius: 10)        .disabled(isLoading)
        .buttonStyle(Primary(isGradient: true))
    }
    
    @ViewBuilder
    private func EditPasswordButton() -> some View {
//        Button {
//            isShowingPasswordSheet.toggle()
//        } label: {
            HStack {
                Text("••••••••••")
                    .font(.poppinsRegular(size: 16))
                Spacer()
                //Edition not available for the moment
//                Image.editTheAd
//                    .resizable()
//                    .aspectRatio(contentMode: .fit)
//                    .frame(width: 24, height: 24)
            }
            .padding()
            .background(
                RoundedRectangle(cornerRadius: 25)
                    .fill(Color.white)
                    .regularShadow(color: .darkBeige.opacity(0.3), radius: 10)
            )
            .foregroundColor(.regularGray)
//        }
//        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func EditEmailButton(currentUser: User) -> some View {
//        Button {
//            isShowingEmailSheet.toggle()
//        } label: {
            HStack {
                Text(currentUser.email!)
                    .font(.poppinsRegular(size: 16))
                Spacer()
                //Edition not available for the moment
//                Image.editTheAd
//                    .resizable()
//                    .aspectRatio(contentMode: .fit)
//                    .frame(width: 24, height: 24)
            }
            .padding()
            .background(
                RoundedRectangle(cornerRadius: 25)
                    .fill(Color.white)
                    .regularShadow(color: .darkBeige.opacity(0.3), radius: 10)
            )
            .foregroundColor(.regularGray)
//        }
//        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func NicknameFieldProfile(currentUser: User) -> some View {
        HStack{
            Text(currentUser.username!)
            Spacer()
        }
        .font(.poppinsRegular(size: 16))
        .padding()
        .background(
            RoundedRectangle(cornerRadius: 25)
                .fill(Color.white)
                .regularShadow(color: .darkBeige.opacity(0.3), radius: 10)
        )
        .foregroundColor(.regularGray)
    }
}

struct EditProfileView_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        
        NavigationView {
            EditProfileView()
        }
        .environmentObject(userVM)
    }
}
