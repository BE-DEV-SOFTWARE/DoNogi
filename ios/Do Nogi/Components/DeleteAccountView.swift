//
//  DeleteAccountView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 19/05/2023.
//

import SwiftUI

struct DeleteAccountView: View {
    @EnvironmentObject var userState: UserState
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        VStack(spacing: 24) {
            Text("So... you won’t help me?")
                .font(.poppinsSemiBold(fontSize: 26))
                .foregroundColor(Color.regularGray)
                .padding(8)
            
            Image.deleteAccountDog
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(height: 283)
            
            Text("After deleting your account, you will have 1 month to reactivate your account. You can do it by login with your deleted account.")
                .multilineTextAlignment(.center)
                .font(.poppinsRegular(fontSize: 16))
                .foregroundColor(.regularGray)
                .frame(height: 90)
            
            VStack(spacing: 16) {
                Button {
                    Task {
                        do {
                            _ = try await PersonService().deleteUser(id: userState.currentUser!.id, token: userState.token!)
                        } catch {
#if DEBUG
                            print(error)
#endif
                            // TODO: Banner to implement
                            // self.showBanner = true
                        }
                        userState.signOut()
                    }
                } label: {
                    Text("Delete my account")
                        .padding()
                        .frame(maxWidth: .infinity)
                        .background(Color.red)
                }
                .cornerRadius(25)
                .shadow(color: Color.red, radius: 3)
                
                Button {
                    dismiss()
                } label: {
                    Text("Keep my account")
                        .padding()
                        .frame(maxWidth: .infinity)
                        .background(Color.gray)
                }
                .cornerRadius(25)
                .shadow(color: Color.gray, radius: 3)
            }
            .font(.system(size: 20, weight: .semibold))
            .foregroundColor(.white)
        }
        .padding(.horizontal)
    }
}

struct DeleteAccountView_Previews: PreviewProvider {
    static var previews: some View {
        DeleteAccountView()
    }
}
