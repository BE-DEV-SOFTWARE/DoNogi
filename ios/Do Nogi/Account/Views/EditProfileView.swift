//
//  EditProfileView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 08/08/2023.
//

import SwiftUI

struct EditProfileView: View {
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        AuthenticatedView(inviteViewType: .fromSettings) { currentUser in
            AdvertisementLayout(
                navTitle: "Your profile",
                content: {
                    VStack(spacing: 20) {
                        ProfileRow(currentUser.username)
                        ProfileRow(currentUser.email)
                        Text("Edition of your profile is coming soon 🐾")
                    }
                    .padding(.top, 20)
                },
                continueButton: GoBackButton,
                backAction: { dismiss() },
                color: .regularGray
            )
        }
    }
    
    @ViewBuilder
    private func GoBackButton() -> some View {
        Button("Go back") {
            dismiss()
        }
        .regularShadow(color: .ctaButtonBrown.opacity(0.5), radius: 10)
        .buttonStyle(Primary(isGradient: true))
    }
    
    @ViewBuilder
    private func ProfileRow(_ value: String) -> some View {
        HStack {
            Text(value)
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
