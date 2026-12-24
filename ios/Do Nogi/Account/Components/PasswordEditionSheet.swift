//
//  PasswordEditionSheet.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 10/08/2023.
//

import SwiftUI
import AuthNinja

struct PasswordEditionSheet: View {
    @EnvironmentObject var userVM: UserViewModel
    @Environment(\.dismiss) private var dismiss
    @State private var currentPassword: String = ""
    @State private var newPassword: String = ""
    @State private var isLoading = false
    
    var body: some View {
        AuthenticatedView(role: .user) { currentUser in
            VStack {
                Text("New password")
                    .font(.system(size: 24, weight: .bold))
                
                VStack(alignment: .leading, spacing: 25) {
                    VStack(alignment: .leading) {
                        Text("Current password")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundColor(.regularGray)
                        PasswordField(password: $currentPassword, imageColor: .regularGray)
                            .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, cornerRadius: 100))
                            .foregroundColor(.regularGray)
                            .grayShadow(opacity: 0.3)
                    }
                    VStack(alignment: .leading) {
                        Text("New password")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundColor(.regularGray)
                        PasswordField(password: $newPassword, imageColor: .regularGray)
                            .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, cornerRadius: 100))
                            .foregroundColor(.regularGray)
                            .grayShadow(opacity: 0.3)
                    }
                    Button {
                        //TODO: Check password validation
                        isLoading = true
                        guard !newPassword.isEmpty else { return dismiss() }
                        Task {
                            let passwordIn = UserUpdate(newPassword: newPassword)
                            try await userVM.updatePassword(userIn: passwordIn)
                            isLoading = false
                            dismiss()
                        }
                    } label:{
                        Text("Change my password")
                    }
                    .disabled(isLoading)
                    .buttonStyle(Primary(loading: isLoading, isGradient: true))
                }
                .padding()
            }
        }
    }
}

struct PasswordEditionSheet_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        NavigationView {
            ZStack {
                Color.gray.opacity(0.2)
                PasswordEditionSheet()
            }
            .environmentObject(userVM)
        }
    }
}
