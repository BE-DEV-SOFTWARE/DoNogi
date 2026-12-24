//
//  LoginOptionsView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 24/05/2023.
//

import SwiftUI

struct LoginOptionsView: View {
    @State private var isShowingSignUpView = false
    @State private var isShowingSignInView = false
    
    var body: some View {
        VStack(spacing: 14) {
            LoginOptionButton(image: .facebook, text: "Continue with Facebook")
            LoginOptionButton(image: .google, text: "Continue with Google")
            LoginOptionButton(image: .apple, text: "Continue with Apple")
            
            HStack(spacing: 8) {
                Rectangle()
                    .foregroundColor(.lightOrange)
                    .frame(height: 2)
                Text("OR")
                    .foregroundColor(.regularBrown)
                    .font(.poppinsRegular(size: 14))
                
                Rectangle()
                    .foregroundColor(.lightOrange)
                    .frame(height: 2)
            }
            LoginOptionButton(image: .envelopeGradient, text: "Continue with mail")
            Button {
                isShowingSignUpView.toggle()
            } label: {
                HStack {
                    Text("You don’t have an account?")
                        .font(.poppinsRegular(size: 16))
                        .foregroundColor(.regularGray)
                    Text("Sign up")
                        .font(.poppinsBold(size: 16))
                        .foregroundColor(.regularBrown)
                }
            }
            .background(
                Group {
                    NavigationLink(
                        destination:
                            UserAuthView(mode: .signIn)
                            .padding(.top, 10),
                        isActive: $isShowingSignInView
                    ) {
                        EmptyView()
                    }
                    NavigationLink(
                        destination: UserAuthView(mode: .signUp)
                            .padding(.top, 10),
                        isActive: $isShowingSignUpView
                    ) {
                        EmptyView()
                    }
                }
            )
            Spacer()
        }
        .padding(.horizontal, 8.5)
        .buttonStyle(.plain)
    }

    @ViewBuilder
    private func LoginOptionButton(image: Image, text: LocalizedStringKey) -> some View {
        Button {
            isShowingSignInView.toggle()
        } label: {
            HStack {
                image
                    .resizable()
                    .frame(width: 28, height: 28)
                    .aspectRatio(contentMode: .fit)
                
                Text(text)
                    .font(.poppinsRegular(size: 18))
                    .foregroundColor(Color.regularGray)
                Spacer()
            }
        }
        
        .padding(.leading, 50)
        .frame(height: 40)
        .frame(maxWidth: .infinity)
        .padding(6)
        .buttonStyle(.plain)
        .background(
            Capsule()
                .fill(Color.white)
                .regularShadow(color: .darkBeige.opacity(0.21))
        )
    }
}

#Preview {
    LoginOptionsView()
}

