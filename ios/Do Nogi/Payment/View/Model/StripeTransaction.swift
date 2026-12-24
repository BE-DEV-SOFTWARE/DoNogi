//
//  StripeTransaction.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 10/12/2023.
//

import Foundation

struct StripeTransaction: Decodable {
    var publishableKey: String
    var paymentIntent: String
    var customer: String
    var ephemeralKey: String
}

struct DonationCreate: Encodable {
    var amount: Int
}
