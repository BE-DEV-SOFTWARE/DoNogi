//
//  AuthService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 13/09/2023.
//

import Foundation

struct AuthService {
    /// Sends a 6 digit code by email. It works the same to register and to log in.
    func requestCode(_ codeRequest: CodeRequest) async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/otp/request", method: .post, payload: codeRequest)
        try await NetworkManager.shared.fetch(request: request, withoutAuth: true)
    }
    
    /// Logs in with the code. The account is created the first time.
    func verifyCode(_ codeVerification: CodeVerification) async throws -> LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/otp/verify", method: .post, payload: codeVerification)
        return try await NetworkManager.shared.fetchJSON(request: request, withoutAuth: true)
    }
    
    func refresh(refreshBody: RefreshBody) async throws -> LoginResponse {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/refresh", method: .post, payload: refreshBody)
        return try await NetworkManager.shared.fetchJSON(request: request, withoutAuth: true)
    }
}
