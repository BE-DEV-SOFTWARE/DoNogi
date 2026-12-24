//
//  InviteToSignUpView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 28/09/2023.
//

import SwiftUI

struct InviteToSignUpView: View {
    @Environment(\.dismiss) private var dismiss
    var inviteViewType: InviteViewType
    @State private var isShowingSignUpView = false
    @State private var isShowingSignInView = false
    @State var viewFromAccountView = true
    
    private var backgroundImage: Image {
        if ScreenSize.isHeightLessThan670 {
            return .advertismentBackgroundIphoneSE
        } else {
            return .advertismentBackgroundIphone14
        }
    }
    
    var body: some View {
        VStack{
            switch inviteViewType {
            case .fromSettings:
                CustomToolbar(navTitle: "", backAction: {
                    dismiss()
                } ) {
                    
                    ViewContent()
                    
                }
                .navigationBarBackButtonHidden(true)
            case .fromTabs:
                ViewContent()
            }}
        .background(
            backgroundImage
                .resizable()
                .aspectRatio(contentMode: .fill)
                .ignoresSafeArea(edges: .top)
                .offset(y: ScreenSize.isHeightLessThan670 && inviteViewType == .fromSettings ? 100 : 0)
            
                .offset(y: ScreenSize.isHeightLessThan670 && inviteViewType == .fromTabs ? 60 : 0)
                .offset(y: !ScreenSize.isHeightLessThan670 && inviteViewType == .fromSettings ? 70 : 0)
                .offset(y: !ScreenSize.isHeightLessThan670 && inviteViewType == .fromTabs ? 50 : 0)
        )
    }
        @ViewBuilder
        private func ViewContent() -> some View {
                VStack {
                    WeAreSorryText()
                    Spacer()
                    
                    Buttons()
                        .offset(y: inviteViewType == .fromTabs ? -45 : 0)
                }
          
                .frame(maxHeight: .infinity, alignment: .center)
                .padding(.horizontal)
                .padding(.bottom)
            .fullScreenCover(isPresented: $isShowingSignInView) {
                UserAuthView(mode: .signIn, openedFromInviteToSugnUpView: true)
            }
            .fullScreenCover(isPresented: $isShowingSignUpView) {
                UserAuthView(mode: .signUp, openedFromInviteToSugnUpView: true)
            }
        }
        
        
        @ViewBuilder
        private func WeAreSorryText() -> some View {
            VStack(alignment: .leading, spacing: 4) {
                Text("We are sorry!")
                    .font(.poppinsBold(size: 40))
                    .foregroundColor(.lightBrownRed)
                Group {
                    Text("If you want to see this page, you need first to log in or create an account.")
                        .foregroundColor(.regularGray)
                        .frame(height: 46)
                    Text("In case you want to reactivate a deleted account you can simply login again.")
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .multilineTextAlignment(.leading)
                .fixedSize(horizontal: false, vertical: true)
                .font(.poppinsBold(size: 16))
                
            }
        }
        
        @ViewBuilder
        private func Buttons() -> some View {
            VStack(spacing: 16) {
                Button {
                    isShowingSignUpView.toggle()
                } label: {
                    Text("Create account")
                        .font(.poppinsSemiBold(size: 20))
                }
                .buttonStyle(Primary())
                Button {
                    isShowingSignInView.toggle()
                } label: {
                    Text("Login")
                        .font(.poppinsSemiBold(size: 20))
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .buttonStyle(Primary(isGradient: false))
            }
        }
 
}
#if DEBUG
#Preview {
    NavigationView {
        InviteToSignUpView(inviteViewType: .fromSettings)
    }}
    #Preview {
    NavigationView {
        InviteToSignUpView(inviteViewType: .fromTabs)
    }
}
#endif
