//
//  TermsAndPrivacyView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 08/12/2023.
//

import SwiftUI

struct TermsAndPrivacyView: View {
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    
    var body: some View {
        ZStack {
            VStack(spacing: ScreenSize.isHeightLessThan670 ? 10 : 20) {
                Spacer()
                
                if userVM.appLanguage == .polish {
                    AgreementTextPl()
                } else {
                    AgreementTextEng()
                }
                AgreeCancelButtons()
            }
            .font(.poppinsRegular(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
            .foregroundColor(.regularGray)
            .padding(.horizontal, 24.5)
            .padding(.bottom)
            .background(
                VStack(spacing: 0) {
                    Image.termsAndPrivacyImage
                        .resizable()
                        .scaledToFill()
                        .frame(height: UIScreen.main.bounds.height)
                        
                    Color.white.frame(height: 90)
                }
            )
        }
    }
    
    @ViewBuilder
    private func AgreementTextPl() -> some View {
        VStack(alignment: .leading) {
            Text("Welcome!")
                .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 38 : 48))
                .foregroundStyle(LinearGradient.lightBrown)
            
            Text("To start using our app, you need to accept our")
            
            HStack(spacing: 4) {      
                Link(destination: Constant.Links.termsAndConditions) {
                    Text("Terms and conditions")
                        .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .buttonStyle(.plain)
                Text("ours")
                Link(destination: Constant.Links.privacyPolicy) {
                    Text("Privacy")
                        .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .buttonStyle(.plain)
            }
            HStack(spacing: 4) {
                HStack(spacing: 0) {
                    Link(destination: Constant.Links.privacyPolicy) {
                        Text("policy")
                            .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
                            .foregroundStyle(LinearGradient.lightBrown)
                    }
                    .buttonStyle(.plain)
                    Text(".")
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder
    private func AgreementTextEng() -> some View {
        VStack(alignment: .leading) {
            Text("Welcome!")
                .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 38 : 48))
                .foregroundStyle(LinearGradient.lightBrown)
            Text("To start using our app, you need to")
            
            HStack(spacing: 4) {
                Text("accept our")
                Link(destination: Constant.Links.termsAndConditions) {
                    Text("Terms and conditions")
                        .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
                        .foregroundStyle(LinearGradient.lightBrown)
                } .buttonStyle(.plain)
                Text("and")
            }
            .fixedSize(horizontal: true, vertical: false)
            HStack(spacing: 4) {
                Text("our")
                HStack(spacing: 0) {
                    Link(destination: Constant.Links.privacyPolicy) {
                        Text("Privacy policy")
                            .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 15 : 18))
                            .foregroundStyle(LinearGradient.lightBrown)
                    }
                    .buttonStyle(.plain)
                    Text(".")
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder
    private func AgreeCancelButtons() -> some View {
        VStack {
            Button {
                exit(0)
            } label: {
                Text("No I prefer to close the app")
                    .font(.poppinsRegular(size: 14))
                    .underline()
                    .foregroundStyle(Color.lightBrownRed)
                    .padding(.vertical, 10)
            }
            .buttonStyle(.plain)
            Button("Yes, I agree") {
                Task {
                    do {
                        try await userVM.visitorSignUp()
                    } catch {
                        errorVM.setContent(error)
                        errorVM.showBanner()
                    }
                }
                dismiss()
            }
            .regularShadow(color: .ctaButtonBrown.opacity(0.4))
            .buttonStyle(Primary(isGradient: true))
        }
    }
}


#if DEBUG
#Preview("Polish version") {
    TermsAndPrivacyView()
}

#Preview("English version") {
    TermsAndPrivacyView()
}
#endif
