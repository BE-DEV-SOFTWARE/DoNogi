//
//  EmailEditionSheet.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 08/08/2023.
//

import SwiftUI
import AuthNinja

struct EmailEditionSheet: View {
    @EnvironmentObject var userVM: UserViewModel
    @Environment(\.dismiss) private var dismiss
    @State var currentEmail: String
    @State private var newEmail: String = ""
    @State private var isLoading = false
    private var currentUser: User { userVM.currentUser! }
    private var isEdited: Bool {
        return newEmail != currentUser.email }
    
    var body: some View {
        VStack {
            Text("Change email")
                .font(.system(size: 24, weight: .bold))
            
            VStack(alignment: .leading, spacing: 25) {
                VStack(alignment: .leading) {
                    Text("Current email")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundColor(.regularGray)
                    
                    EmailField(email: $currentEmail)
                        .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, cornerRadius: 100))
                        .foregroundColor(.regularGray)
                        .grayShadow(opacity: 0.3)
                        .disabled(true)
                }
                VStack(alignment: .leading) {
                    Text("New email")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundColor(.regularGray)
                    
                    EmailField(email: $newEmail)
                        .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, cornerRadius: 100))
                        .foregroundColor(.regularGray)
                        .grayShadow(opacity: 0.3)
                }
                Button {
                    guard isEdited else { return dismiss() }
                    isLoading = true
                    Task {
                        let emailIn = UserUpdate(email: newEmail)
                        try await userVM.updateCurrentUser(userIn: emailIn)
                        isLoading = false
                        dismiss()
                    } }
            label:{
                Text("Send confirmation email")
            }
            .disabled(isLoading)
            .buttonStyle(Primary(loading: isLoading, isGradient: true))
            }
            .padding()
        }
        .onAppear{
            currentEmail = currentUser.email ?? ""
        }
    }
}

struct EmailEditionSheet_Previews: PreviewProvider {
    static var previews: some View {
        EmailEditionSheet(currentEmail: User.defaultData[0].email ?? "jondoe@gmail.com")
    }
}
