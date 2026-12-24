//
//  SignUpView.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 16/05/2023.
//

import SwiftUI
import AuthNinja

/// Log in or register with a 6 digit code sent by email
struct UserAuthView: View {
    private enum Step {
        case email
        case code
    }
    
    private static let codeLength = 6
    
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.dismiss) private var dismiss
    @StateObject private var emailObj = EmailValidationObject()
    @State private var step: Step = .email
    @State private var code = ""
    @State private var isLoading = false
    @State private var userSubmittedForm = false
    
    private var isDisabled: Bool {
        switch step {
        case .email:
            emailObj.email.isEmpty
        case .code:
            code.count != Self.codeLength
        }
    }
    
    private var subtitle: LocalizedStringKey {
        switch step {
        case .email:
            "Your email is enough: we will send you a code. No password needed."
        case .code:
            "Enter the 6 digit code sent to \(emailObj.email)"
        }
    }
    
    var body: some View {
        AdvertisementLayout(
            navTitle: "Log in",
            subtitle: subtitle,
            content: AuthForm,
            continueButton: ContinueButton,
            closeAction: { dismiss() },
            background: AnyView(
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
        VStack(alignment: .leading, spacing: 20) {
            switch step {
            case .email:
                EmailInput()
            case .code:
                CodeInput()
            }
        }
    }
    
    @ViewBuilder
    private func EmailInput() -> some View {
        VStack(alignment: .leading, spacing: 10) {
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
        Text("By continuing you accept our [terms and conditions](https://donogi.app/terms-and-conditions) and our [privacy policy](https://donogi.app/privacy-policy).")
            .font(.poppinsRegular(size: 14))
            .foregroundColor(.regularGray)
            .tint(.regularBrown)
    }
    
    @ViewBuilder
    private func CodeInput() -> some View {
        TextField("6 digit code", text: $code)
            .keyboardType(.numberPad)
            .textContentType(.oneTimeCode)
            .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
            .foregroundColor(.regularGray)
            .regularShadow(color: .darkBeige.opacity(0.21))
            .onChange(of: code) { newValue in
                let digits = String(newValue.filter(\.isNumber).prefix(Self.codeLength))
                if digits != newValue {
                    code = digits
                }
            }
        Button {
            code = ""
            step = .email
        } label: {
            Text("Use another email")
                .underline()
                .font(.poppinsBold(size: 16))
                .foregroundStyle(LinearGradient.lightBrown)
        }
        .buttonStyle(.plain)
        .disabled(isLoading)
    }
    
    @ViewBuilder
    private func ContinueButton() -> some View {
        Button(step == .email ? "Send me a code" : "Log in") {
            userSubmittedForm = true
            submit()
        }
        .disabled(isLoading || isDisabled)
        .buttonStyle(Primary(loading: isLoading, isGradient: true))
    }
    
    private func submit() {
        guard emailObj.isValid else { return }
        isLoading = true
        Task { @MainActor in
            do {
                switch step {
                case .email:
                    try await userVM.requestCode(email: emailObj.email)
                    step = .code
                case .code:
                    try await userVM.signIn(email: emailObj.email, code: code)
                    dismiss()
                }
            } catch {
                showError(error)
            }
            isLoading = false
        }
    }
    
    @MainActor
    private func showError(_ error: Error) {
        switch error {
        case NetworkError.httpStatus(.http401Unauthorized):
            code = ""
            errorVM.setContent("Invalid or expired code")
        case NetworkError.httpStatus(.http403Forbidden):
            errorVM.setContent("This account is blocked")
        case NetworkError.httpStatus(.http429TooManyRequests):
            errorVM.setContent("Wait a moment before asking for a new code")
        default:
            errorVM.setContent(error)
        }
        errorVM.showBanner()
    }
}

struct UserAuthView_Previews: PreviewProvider {
    static var previews: some View {
        UserAuthView()
            .environmentObject(UserViewModel())
            .environmentObject(ErrorViewModel())
    }
}
