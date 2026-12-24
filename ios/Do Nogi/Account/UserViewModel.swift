//
//  UserViewModel.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 30/07/2023.
//

import SwiftUI

enum AuthError: Error {
    case userDoesNotExist
    case errorCreatingRequest
    case decodingError
}

class UserViewModel: ObservableObject {
    @AppStorage("lang") private var lang: String = Language.deviceLanguage.rawValue
    @AppStorage("numberAdsWatched") var numberAdsWatched: Int = 0
    @Published private(set) var currentUser: User? = nil
    @Published private(set) var isSignedIn: Bool = false

    var appLanguage: Language { .init(rawValue: lang) ?? .polish }
    @Published private(set) var appPublishedLanguage: Language = .polish
    
    @MainActor
    func initialLogin() async throws {
        if KeychainManager.shared.hasToken() {
            // Try to login user with currently stored credentials from Keychain
            do {
                //Refresh the token on every app launch
                try await refresh()
            } catch {
                // Refresh token expired or is invalid
                // Sign in the current user with the deviceId
                do {
                    try await signIn(LoginCredentials())
                } catch {
                    // This case happen only if the user got deleted and used the app
                    // Most likely only during development
                    throw AuthError.userDoesNotExist
                }
            }
        } else {
            do {
                // Try to login the user as a visitor with current deviceId
                try await signIn(LoginCredentials())
            } catch {
                throw AuthError.userDoesNotExist
            }
        }
    }
    
    @MainActor
    func visitorSignUp() async throws {
        let loginResponse = try await AuthService().registerVisitorUser()
        updateAuthData(loginResponse)
    }
    
    @MainActor
    func userSignUp(_ userIn: UserCreate) async throws {
        let loginResponse = try await AuthService().registerUser(userIn: userIn)
        updateAuthData(loginResponse)
        
    }
    
    @MainActor
    func refresh() async throws {
        if let token = KeychainManager.shared.getToken() {
            let refreshBody = RefreshBody(refreshToken: token.refreshToken)
            let loginResponse = try await AuthService().refresh(refreshBody: refreshBody)
            updateAuthData(loginResponse)
        }
    }
    
    @MainActor
    private func updateAuthData(_ loginResponse: LoginResponse) {
        let token = Token(from: loginResponse)
        _ = KeychainManager.shared.saveToken(token: token)
        let currentUser = loginResponse.user
        self.currentUser = currentUser
        self.isSignedIn = true
        self.lang = currentUser.language.rawValue
    }
    
    @MainActor
    func updateCurrentUser(userIn: UserUpdate) async throws {
        self.currentUser = try await UserService().updateUser(userIn: userIn)
    }
    
    @MainActor
    func updateCurrentUserLanguage(_ language: Language) async throws {
        let userIn = UserUpdate(language: language)
        //Hotfix for a BE issue when visitor update his language this expose a user not a visitor
        let _ = try await UserService().updateUserLanguage(userIn: userIn)
        self.lang = language.rawValue
        print("New language: \(lang)")
        self.appPublishedLanguage = appLanguage
    }
    
    @MainActor
    func updatePassword(userIn: UserUpdate) async throws {
        self.currentUser = try await UserService().updateUserPassword(userIn: userIn)
    }
    
    @MainActor
    func signIn(_ credentials: LoginCredentials) async throws {
        let loginResponse = try await AuthService().login(credentials: credentials)
        self.updateAuthData(loginResponse)
    }
    
    @MainActor
    func getCurrenUser() async throws {
        let user = try await UserService().getCurrentUser()
        currentUser = user
        self.lang = user.language.rawValue
    }
    
    @MainActor
    func signOut() async throws {
        isSignedIn = false
        try await AuthService().logout()
        _ = KeychainManager.shared.deleteToken()
        currentUser = nil
    }
    
    func incrementAdsWatched() {
        numberAdsWatched += 1
    }
}
