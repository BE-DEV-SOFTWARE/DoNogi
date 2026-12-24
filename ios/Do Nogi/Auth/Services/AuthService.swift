//
//  AuthService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 13/09/2023.
//

import Foundation

struct AuthService {
    func registerUser(userIn: UserCreate) async throws -> LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/email/register", method: .post, payload: userIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func registerVisitorUser() async throws ->  LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/visitor", method: .post, payload: VisitorCreate())
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func login(credentials: LoginCredentials) async throws -> LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/email/login", method: .post, payload: credentials)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func logout() async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/logout", method: .post)
        return try await NetworkManager.shared.fetch(request: request)
    }
    
    func refresh(refreshBody: RefreshBody) async throws -> LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/refresh", method: .post, payload: refreshBody)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
}
