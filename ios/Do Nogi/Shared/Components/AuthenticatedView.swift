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

/// Shows its content to logged in users, and an invitation to log in to the others
struct AuthenticatedView<Content: View>: View {
    var inviteViewType: InviteViewType = .fromTabs
    @EnvironmentObject private var userViewModel: UserViewModel
    @ViewBuilder let content: (User) -> Content
    
    var body: some View {
        VStack {
            if let currentUser = userViewModel.currentUser {
                content(currentUser)
            } else {
                InviteToSignUpView(inviteViewType: inviteViewType)
            }
        }
    }
}
