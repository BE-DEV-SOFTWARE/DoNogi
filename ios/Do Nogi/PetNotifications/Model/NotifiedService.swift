//
//  NotifiedService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 10/12/2023.
//

import Foundation



struct NotifiedService {
    
    func getNotifiedAds() async throws -> [NotifiedAd] {
        let request = try NetworkManager.shared.createRequest(endpoint: "notified-ads", method: .get)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
}
