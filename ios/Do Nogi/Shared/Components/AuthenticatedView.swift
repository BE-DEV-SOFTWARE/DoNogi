//
//  AuthenticatedView.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 15/10/2023.
//

import SwiftUI

enum InviteViewType {
    case fromSettings
    case fromTabs
}

struct AuthenticatedView<Content: View>: View {
    var role: Role
    var inviteViewType: InviteViewType = .fromTabs
    @EnvironmentObject private var userViewModel: UserViewModel
    @ViewBuilder let content: (User) -> Content

    private var roleHasAccess: Bool {
        guard let currentUser = userViewModel.currentUser else {
         return false
        }
        switch currentUser.role {
        case .visitor:
            return role == .visitor
        case .user:
            return role == .visitor || role == .user
        case .moderator, .admin:
            fatalError("Admin and moderators cannot use the mobile application")
        }
    }
    
  
                    

    var body: some View {
       
        VStack {
            if let currentUser = userViewModel.currentUser, KeychainManager.shared.hasToken(), roleHasAccess {
                content(currentUser)
            } else {
                switch inviteViewType {
                case .fromSettings:
                    InviteToSignUpView(inviteViewType: .fromSettings)
                case .fromTabs:
                    InviteToSignUpView(inviteViewType: .fromTabs)
                }
        
               
            }
        }
    }
}
