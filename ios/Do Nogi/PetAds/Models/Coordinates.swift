//
//  Coordinates.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 19/09/2023.
//

import Foundation

struct Coordinates: Hashable, Equatable, Codable {
    var lat: Double
    var lng: Double
}

extension Coordinates {
    private static let chmielna73 = Coordinates(lat: 52.228401, lng: 20.997219)
    static let defaultValue = chmielna73
}
