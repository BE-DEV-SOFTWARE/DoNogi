//
//  UserViewModel.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 30/07/2023.
//

import SwiftUI

class UserViewModel: ObservableObject {
    @AppStorage("lang") private var lang: String = Language.deviceLanguage.rawValue
    @AppStorage("numberAdsWatched") var numberAdsWatched: Int = 0
    /// nil when nobody is logged in: most of the app works without an account
    @Published private(set) var currentUser: User? = nil
    /// True once we know if somebody is logged in
    @Published private(set) var isReady: Bool = false
    private var sessionExpiredObserver: NSObjectProtocol?

    var isSignedIn: Bool { currentUser != nil }
    var appLanguage: Language { .init(rawValue: lang) ?? .polish }
    @Published private(set) var appPublishedLanguage: Language = .polish
    
    init() {
        sessionExpiredObserver = NotificationCenter.default.addObserver(
            forName: .sessionExpired,
            object: nil,
            queue: .main
        ) { [weak self] _ in
            self?.currentUser = nil
        }
    }
    
    deinit {
        if let sessionExpiredObserver {
            NotificationCenter.default.removeObserver(sessionExpiredObserver)
        }
    }
    
    @MainActor
    func restoreSession() async {
        if KeychainManager.shared.hasToken() {
            do {
                setCurrentUser(try await UserService().getCurrentUser())
            } catch {
                // The app opens without an account. The network manager already removed the
                // tokens if they are not valid anymore, otherwise we will try again next time.
                print("Session not restored: \(error)")
            }
        }
        isReady = true
    }
    
    @MainActor
    func requestCode(email: String) async throws {
        try await AuthService().requestCode(CodeRequest(email: email, language: appLanguage))
    }
    
    @MainActor
    func signIn(email: String, code: String) async throws {
        let loginResponse = try await AuthService().verifyCode(
            CodeVerification(email: email, code: code, language: appLanguage)
        )
        _ = KeychainManager.shared.saveToken(token: Token(from: loginResponse))
        setCurrentUser(loginResponse.user)
    }
    
    @MainActor
    private func setCurrentUser(_ user: User) {
        currentUser = user
        lang = user.language.rawValue
    }
    
    @MainActor
    func updateLanguage(_ language: Language) async throws {
        lang = language.rawValue
        appPublishedLanguage = appLanguage
        if isSignedIn {
            currentUser = try await UserService().updateUser(userIn: UserUpdate(language: language))
        }
    }
    
    @MainActor
    func signOut() {
        _ = KeychainManager.shared.deleteToken()
        currentUser = nil
    }
    
    @MainActor
    func deleteAccount() async throws {
        try await UserService().deleteUser()
        signOut()
    }
    
    func incrementAdsWatched() {
        numberAdsWatched += 1
    }
}
