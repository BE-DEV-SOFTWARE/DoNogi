//
//  StripeService.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 10/12/2023.
//

import Foundation

struct StripeService {
    func initiateDonation(donationIn: DonationCreate) async throws -> StripeTransaction {
        let request = try NetworkManager.shared.createRequest(endpoint: "payment/checkout", method: .post, payload: donationIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
}
    
