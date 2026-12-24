//
//  AllTimeDonationAmount.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 20/12/2023.
//

import SwiftUI

class DonationObserver: ObservableObject {
    static let shared = DonationObserver()
    @AppStorage("donationAmount") var donationAmount: Int = 0
}

class DonationViewModel: ObservableObject {
    func addDonation(donationAmount: Int) {
        DonationObserver.shared.donationAmount += donationAmount
    }
}
