//
//  DeviceService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 06/09/2023.
//

import Foundation

struct UserService {
    func deleteUser() async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/me", method: .delete)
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
    
    //TODO: Endpoint should be corrected
    func blockUser(userToBlock: String) async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "users/\(userToBlock)/block", method: .post, payload: userToBlock)
        try await NetworkManager.shared.fetch(request: request)
    }
}
