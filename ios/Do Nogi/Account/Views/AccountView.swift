//
//  AccountView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 11/05/2023.
//

import SpyBug
import MessageUI
import SwiftUI
import AdaptiveSheet

private enum AccountMenu {
    case yourAds
    case editProfile
    case privacySettings
}

struct AccountView: View {
    @Environment(\.openURL) private var openURL
    @EnvironmentObject private var errorVM: ErrorViewModel
    @EnvironmentObject private var userVM: UserViewModel
    
    @State private var language: Language = .polish
    @State private var sendEmail = false
    
    @State private var selectedMenu: AccountMenu?
    @State private var isShowingLanguageView = false
    @State private var isShowingSupportUsView = false
    
    private var currentUser: User {
        guard let currentUser = userVM.currentUser else { 
            fatalError("AccountView has to be used in a context with currentUser defined")
        }
        return currentUser
    }
    
    var body: some View {
        VStack(alignment: .center) {
            ScrollView {
                SupportUsHeader()
                VStack(alignment: .leading, spacing: 32) {
                    ProfileSection()
                    About()
                    if currentUser.role == .user {
                        LogOut()
                    }
                    Divider()
                    AppVersion()
                    .frame(maxWidth: .infinity)
                }
                .padding(.horizontal, 24)
                .padding(.top)
            }
        }
        .background(BackgroundGradient())
        .navigationBarBackButtonHidden(true)
        .navigationBarHidden(true)
        .adaptiveSheet(isPresented: $isShowingLanguageView) {
            LanguagePicker(selectedLanguage: $language)
        }
        .edgesIgnoringSafeArea(.top)
        .onAppear {
            language = userVM.currentUser?.language ?? .polish
        }
    }
    
    @ViewBuilder
    private func LogOut() -> some View {
        Button("Log out") {
            Task {
                do {
                    try await userVM.signOut()
                } catch {
                    errorVM.setContent(error)
                    errorVM.showBanner()
                }
            }
        }
        .buttonStyle(
            ShadowButton(
                icon: .logOut,
                shadowColor: .red.opacity(0.5),
                radius: 10,
                moveByX: 0,
                moveByY: 0
            )
        )
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func ProfileSection() -> some View {
        VStack(alignment: .leading) {
            Text("Profile")
                .font(.poppinsSemiBold(size: 20))
                .foregroundColor(.regularGray)
                .padding(.bottom)
            Group {
                NavigationLink(
                    destination: EditProfileView(),
                    tag: AccountMenu.editProfile,
                    selection: $selectedMenu
                ) { EmptyView() }
                NavigationLink(
                    destination: YourAdsView(),
                    tag: AccountMenu.yourAds,
                    selection: $selectedMenu
                ) { EmptyView() }
                NavigationLink(
                    destination: PrivacySettingsView(),
                    tag: AccountMenu.privacySettings,
                    selection: $selectedMenu
                ) { EmptyView() }
            }
            .hidden()
            VStack(spacing: 15) {
                Button("Your ads") {
                    selectedMenu = .yourAds
                }
                .buttonStyle(AccountMenuButton(icon: .dove))
                
                Button("Profile") {
                    selectedMenu = .editProfile
                }
                .buttonStyle(AccountMenuButton(icon: .profile))
                Button("Privacy Settings") {
                    selectedMenu = .privacySettings
                }
                .buttonStyle(AccountMenuButton(icon: .setting))
                
                LanguageButton()
            }
        }
    }
    
    @ViewBuilder
    private func LanguageButton() -> some View {
        Button {
            isShowingLanguageView.toggle()
        } label: {
            HStack(spacing: 16) {
                language.image
                    .resizable()
                    .frame(width: 24, height: 24)
                Text("Language")
                    .font(.poppinsRegular(size: 18))
                Spacer()
                Text(language.name)
                    .font(.poppinsRegular(size: 18))
                    .foregroundColor(.gray)
            }
            .modifier(AccountLabelModifier())
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func About() -> some View {
        let spyBugAuthor = currentUser.email ?? currentUser.id.uuidString
        VStack(alignment: .leading) {
            Text("About")
                .font(.poppinsSemiBold(size: 20))
                .foregroundColor(.regularGray)
            VStack(spacing: 15) {
                SpyBugButton(
                    author: spyBugAuthor
                ) {
                    Text("Report a bug")
                }
                .buttonStyle(AccountMenuButton(icon: .bugFilled))
                
                if MFMailComposeViewController.canSendMail() {
                    Button("Contact us") {
                        sendEmail.toggle()
                    }
                    .buttonStyle(AccountMenuButton(icon: .envelopeAccount))
                } else {
                    Text("You can't preview mail feature using simulator")
                }
                
                Button("Review us on the App store") {
                    openURL(Constant.Links.appStore)
                }
                .buttonStyle(AccountMenuButton(icon: .review))
                
                Button("Terms and conditions") {
                    openURL(Constant.Links.termsAndConditions)
                }
                .buttonStyle(AccountMenuButton(icon: .info))
                
                Button("Privacy policy") {
                    openURL(Constant.Links.privacyPolicy)
                }
                .buttonStyle(AccountMenuButton(icon: .policy))
            }
        }
        .sheet(isPresented: $sendEmail) {
            MailView(content: "I would like to contact you.", to: "contact@bereyziat.dev", subject: "Contact")
        }
    }
    
    @ViewBuilder
    private func AppVersion() -> some View {
        Section {
            Text(UIApplication.buildVersion)
                .font(.poppinsRegular(size: 16))
                .foregroundColor(.regularOrange)
        }
        .padding(.bottom, ScreenSize.isHeightLessThan670 ? 66 : 36)
    }
}

extension UIApplication {
    struct Constants {
        static let CFBundleShortVersionString = "CFBundleShortVersionString"
    }
    static var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: Constants.CFBundleShortVersionString) as! String
    }
    static var appBuild: String {
        Bundle.main.object(forInfoDictionaryKey: kCFBundleVersionKey as String) as! String
    }
    static var buildVersion: String {
        "Version \(UIApplication.appVersion) (\(UIApplication.appBuild)) - Do Nogi"
    }
}

struct AccountView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            AccountView().environmentObject(UserViewModel())
        }
    }
}
