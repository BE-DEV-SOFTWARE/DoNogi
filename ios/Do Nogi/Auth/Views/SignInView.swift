//
//  SignUpView.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 16/05/2023.
//

import SwiftUI
import AuthNinja

struct SignInView: View {
    @EnvironmentObject var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.dismiss) private var dismiss
    @ObservedObject var emailObj = EmailValidationObject()
    @StateObject var passObj = PasswordValidationObject()
    
    var user = UserIn()
    @State var isShowingConfirmView = false
    @State var isShowingSignUpView = false
    @State private var isLoading = false
    var loginCase: LoginCase = .main
    var isDisabled: Bool {
        return emailObj.email.isEmpty || passObj.value.isEmpty
    }
    
    private var subtitle: LocalizedStringKey? {
        return loginCase == .ad ? "Login to publish your lost pet ad" : nil
    }
    var body: some View {
        AdvertisementLayout(
            navTitle: "Sign in",
            subtitle: subtitle,
            content: {
                VStack{
                    VStack(alignment:.leading ,spacing: 20) {
                        //FIXME: After pressing return on keyboard, text reset
                        EmailField(email: $emailObj.email, emailObj: emailObj)
                            .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(fontSize: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
                        
                           
                            .foregroundColor(.regularGray)
                            .regularShadow(color: .darkBeige.opacity(0.21))
                        if !emailObj.error.isEmpty {
                            Text(LocalizedStringKey(emailObj.error))
                                .foregroundColor(.red)
                        }
                        PasswordTextField(password: $passObj.value)
                            .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(fontSize: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
                            .foregroundColor(.regularGray)
                            .regularShadow(color: .darkBeige.opacity(0.21))
                        
                        SignInButton()
                        Spacer()
                    }
                }
            },
            continueButton: {
                Button("Log in") {
                    isLoading = true
                    Task {
                        do {
                            let credentials = LoginCredentials(email: emailObj.email, password: passObj.value, deviceId: UIDevice.current.identifierForVendor!.uuidString)
                            try await userVM.signIn(credentials)
                            dismiss()
                        }
                        catch {
                            errorVM.setContent(error)
                            errorVM.showBanner()
                        }
                        isLoading = false
                    }
                }
                .disabled(isLoading || isDisabled)
                .buttonStyle(Primary(loading: isLoading, isGradient: true))
            },
            backAction: loginCase == .main ? nil : {
                dismiss()
            },
            background: AnyView(
                ZStack {
                    BackgroundGradient()
                        .overlay(
                            ZStack {
                                Image.adDogImage
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .position(x: UIScreen.main.bounds.midX,y: UIScreen.main.bounds.midY * 1.2)
                                    .padding(.trailing, 40)
                            }
                        )
                }
            )
        )
    }
    
    @ViewBuilder
    private func SignInButton() -> some View {
        Button {
            isShowingSignUpView.toggle()
        } label: {
            HStack {
                Text("You don’t have an account?")
                    .font(.poppinsRegular(fontSize: 16))
                    .foregroundColor(.regularGray)
                Text("Sign up")
                    .font(.poppinsBold(fontSize: 16))
                    .underline()
                    .foregroundStyle(LinearGradient.lightBrown)
            }
        }.buttonStyle(.plain)
        .background(
            NavigationLink(destination: SignUpView()
                .padding(.top, 10),
                           isActive: $isShowingSignUpView) {
                               EmptyView()
                           }).buttonStyle(.plain)
    }
}

struct SignInView_Previews: PreviewProvider {
    static var previews: some View {
        SignInView(loginCase: .main)
    }
}
