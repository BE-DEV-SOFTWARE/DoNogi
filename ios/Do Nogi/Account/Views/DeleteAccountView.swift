//
//  DeleteAccountView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 19/05/2023.
//

import SwiftUI

struct DeleteAccountView: View {
    @EnvironmentObject var userVM: UserViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.adaptiveDismiss) private var dismiss
    
    private var screenSize: Bool {
        ScreenSize.isHeightLessThan670
    }
    
    var body: some View {
        AuthenticatedView(role: .user) { currentUser in
            VStack(spacing: 24) {
                Text("So... you won’t help me?")
                    .font(.poppinsBold(size: screenSize ? 26 : 28))
                    .foregroundColor(Color.regularGray)
                    .padding(8)
                
                Image.deleteAccountDog
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(height: screenSize ? 150 : 230)
                
                Text("After deleting your account, you will have 1 month to reactivate your account. You can do it by login with your deleted account.")
                    .padding(.horizontal)
                    .font(.poppinsRegular(size: screenSize ? 14 : 15))
                    .frame(height: 80)
                
                VStack(spacing: 16) {
                    Button {
                        Task {
                            do {
                                _ = try await UserService().deleteUser()
                                try await userVM.signOut()
                            } catch {
                                errorVM.setContent(error)
                                errorVM.showBanner()
                            }
                        }
                    } label: {
                        Text("Delete my account")
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(Color.red)
                            .cornerRadius(25)
                            .shadow(color: .darkRed.opacity(0.5), radius: 8, x: 3, y: 3)
                    }
                    .buttonStyle(.plain)
                    
                    Button{
                        dismiss()
                    } label: {
                        Text("Keep my account")
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(Color.gray)
                            .cornerRadius(25)
                            .shadow(color: .semiGray.opacity(0.5), radius: 8, x: 3, y: 3)
                    }
                    .buttonStyle(.plain)
                }
                .font(.system(size: 20, weight: .semibold))
                //Change button style
                .foregroundColor(.white)
                .padding(.horizontal)
            }
        }
    }
}


struct DeleteAccountView_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        NavigationView {
            DeleteAccountView()
        }
        .environmentObject(userVM)
    }
}
