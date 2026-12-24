//
//  DeviceService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 06/09/2023.
//

import Foundation

struct UserService {
    func deleteUser() async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/archive", method: .delete)
        //TODO: This should be replace by the usual correct structure
         try await NetworkManager.shared.fetch(request: request)
    }
    
    func getCurrentUser() async throws -> User {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/me", method: .get)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func updateUser(userIn: UserUpdate) async throws -> User {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/me", method: .put, payload: userIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func updateUserLanguage(userIn: UserUpdate) async throws -> User {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/me/language", method: .put, payload: userIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func updateUserPassword(userIn: UserUpdate) async throws -> User {
        let request = try NetworkManager.shared.createRequest(endpoint: "auth/change-password", method: .post, payload: userIn )
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    //TODO: Endpoint should be corrected
    func blockUser(userToBlock: String) async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/\(userToBlock)/block", method: .post, payload: userToBlock)
        try await NetworkManager.shared.fetch(request: request)
    }
}
