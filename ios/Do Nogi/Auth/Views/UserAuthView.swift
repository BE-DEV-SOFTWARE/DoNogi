//
//  SignUpView.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 16/05/2023.
//

import SwiftUI
import AuthNinja

enum UserAuthViewMode {
    case signIn
    case signUp
    case authOptions
}

struct UserAuthView: View {
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.dismiss) private var dismiss
    @StateObject private var emailObj = EmailValidationObject()
    @StateObject private var passObj = PasswordValidationObject()
    @State private var isLoading = false
    @State var mode: UserAuthViewMode
    @State var userSubmittedForm = false
    @State var openedFromInviteToSugnUpView = false
    private var isDisabled: Bool {
        emailObj.email.isEmpty || passObj.value.isEmpty
    }
    private var subtitle: LocalizedStringKey? {
        switch mode {
        case .signIn, .authOptions:
            "Login to publish your lost pet ad"
        case .signUp:
            "You need to **create an account** to publish an ad of lost pet."
        }
    }
    
    private var navTitle: LocalizedStringKey {
        switch mode {
        case .signIn:
            "Sign in"
        case .signUp, .authOptions:
            "Sign up"
        }
    }
    
    private var continueButtonText: LocalizedStringKey {
        switch mode {
        case .signIn:
            "Log in"
        case .signUp:
            "Create my account"
        case .authOptions:
            //Option not available at the moment
            "Continue"
        }
    }
    
    var body: some View {
        AdvertisementLayout(
            navTitle: navTitle,
            subtitle: subtitle,
            content: AuthForm,
            continueButton: ContinueButton,
            closeAction: {
                if openedFromInviteToSugnUpView {
                    dismiss()
                }
            }, background: AnyView(
                //Do not put Background in a ViewBuilder (dog image disappears for some reason)
                BackgroundGradient()
                    .overlay(
                        DogImage()
                    )
            )
        )
        .banner(model: errorVM)
    }
    
    @ViewBuilder
    private func DogImage() -> some View {
        if !ScreenSize.isHeightLessThan670 {
            Image.adDogImage
                .resizable()
                .aspectRatio(contentMode: .fit)
                .position(x: UIScreen.main.bounds.midX,y: UIScreen.main.bounds.midY * 1.2)
                .padding(.trailing, 40)
        }
    }
    
    @ViewBuilder
    private func AuthForm() -> some View {
        VStack {
            VStack(alignment:.leading ,spacing: 20) {
                VStack(alignment:.leading ,spacing: 10) {
                    EmailField(email: $emailObj.email)
                        .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
                        .foregroundColor(.regularGray)
                        .overlay {
                            if !emailObj.error.isEmpty && userSubmittedForm {
                                RoundedRectangle(cornerRadius: 100)
                                    .stroke(.red, lineWidth: 1)
                            }
                        }
                        .regularShadow(color: .darkBeige.opacity(0.21))
                    
                    if !emailObj.error.isEmpty && userSubmittedForm {
                        Text(LocalizedStringKey(emailObj.error))
                            .foregroundColor(.red)
                    }
                }
                
                VStack(alignment:.leading ,spacing: 10) {
                    PasswordTextField(password: $passObj.value)
                        .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
                        .foregroundColor(.regularGray)
                        .overlay {
                            if !passObj.error.isEmpty && userSubmittedForm {
                                RoundedRectangle(cornerRadius: 100)
                                    .stroke(.red, lineWidth: 1)
                            }
                        }
                        .regularShadow(color: .darkBeige.opacity(0.21))
                    
                    if !passObj.error.isEmpty && userSubmittedForm {
                        Text(LocalizedStringKey(passObj.error))
                            .foregroundColor(.red)
                    }
                }
                switch mode {
                case .signIn, .signUp:
                    ChangeModeButton()
                case .authOptions:
                    //Option to be added in a future version when SSO is activate
                    EmptyView()
                }
            }
        }
    }
    
    @ViewBuilder
    private func ChangeModeButton() -> some View {
        let text = mode == .signIn ? LocalizedStringKey("You don’t have an account?") : LocalizedStringKey("Already have an account?")
        let actionText = mode == .signIn ? LocalizedStringKey("Sign up") : LocalizedStringKey("Sign in")
        Button {
            mode = mode == .signIn ? .signUp : .signIn
        } label: {
            HStack {
                Text(text)
                    .foregroundColor(.regularGray)
                Text(actionText)
                    .underline()
                    .foregroundStyle(LinearGradient.lightBrown)
            }
            .font(.poppinsBold(size: 16))
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func ContinueButton() -> some View {
        Button(continueButtonText) {
            userSubmittedForm = true
            authenticate()
        }
        .disabled(isLoading || isDisabled)
        .buttonStyle(Primary(loading: isLoading, isGradient: true))
    }
    
    private func authenticate() {
        guard emailObj.isValid && passObj.isValid else { return }
        isLoading = true
        Task {
            do {
                switch mode {
                case .signIn:
                    try await signIn()
                    dismiss()
                case .signUp:
                    try await signUp()
                    dismiss()
                case .authOptions:
                    return
                }
                
            } catch let networkError as NetworkError {
                switch networkError {
                case .httpStatus(let status):
                    switch status {
                    case .http409Conflict:
                        errorVM.setContent("This email address is already taken")
                    case .http401Unauthorized:
                        errorVM.setContent("Wrong email or password")
                    default:
                        errorVM.setContent(networkError)
                    }
                default:
                    errorVM.setContent(networkError)
                }
                errorVM.showBanner()
            } catch {
                errorVM.setContent(error)
                errorVM.showBanner()
            }

            //async after banner time to prevent from hiding sheet
            if let disappearBannerTime = errorVM.data.disappearAfter {
                DispatchQueue.main.asyncAfter(deadline: .now() + disappearBannerTime ){
                    isLoading = false
                }}
        }
    }
    
    private func signIn() async throws {
        let credentials = LoginCredentials(
            email: emailObj.email,
            password: passObj.value
        )
        try await userVM.signIn(credentials)
    }
    
    private func signUp() async throws {
        let userIn = UserCreate(email: emailObj.email, password: passObj.value, language: userVM.appLanguage)
        try await userVM.userSignUp(userIn)
    }
}

struct SignInView_Previews: PreviewProvider {
    static var previews: some View {
        let errorVM = ErrorViewModel()
        UserAuthView(mode: .signIn)
            .environmentObject(errorVM)
    }
}
