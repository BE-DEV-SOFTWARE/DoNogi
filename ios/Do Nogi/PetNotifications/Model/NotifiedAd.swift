//
//  NotifiedAd.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 10/12/2023.
//

import Foundation

struct NotifiedAd: Hashable, Decodable, Identifiable {
    var id: UUID
    var isRead: Bool
    var advertisement: Ad
}

extension NotifiedAd {
    
    // Example ads for notifications
    static let defaultData: [NotifiedAd] = (0 ..< 10).map { _ in
        NotifiedAd(
            id: UUID(),
            isRead: Bool.random(),
            advertisement: Ad.defaultData.randomElement()!)
    }
}
