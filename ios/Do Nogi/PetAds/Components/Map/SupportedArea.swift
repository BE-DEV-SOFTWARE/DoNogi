//
//  SupportedArea.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/12/2023.
//

import Foundation
import CoreLocation
import MapKit

struct SupportedArea {
    static let topRight = CLLocationCoordinate2D(latitude: 52.3731, longitude: 21.2747)
    static let bottomRight = CLLocationCoordinate2D(latitude: 52.0951, longitude: 21.2747)
    static let topLeft = CLLocationCoordinate2D(latitude: 52.3731, longitude: 20.8421)
    static let bottomLeft = CLLocationCoordinate2D(latitude: 52.0951, longitude: 20.8421)
}

struct LocationChecker {
    static func isPointOnUserLocation(region: MKCoordinateRegion, userCoordinates: CLLocationCoordinate2D?) -> Bool {
        guard let userCoordinates = userCoordinates else {
            return false
        }
        
        let latitudeDifference = abs(region.center.latitude - userCoordinates.latitude)
        let longitudeDifference = abs(region.center.longitude - userCoordinates.longitude)
        let threshold: Double = 0.001
        
        return latitudeDifference < threshold && longitudeDifference < threshold
    }
    
    static func isInSupportedArea(_ region: MKCoordinateRegion) -> Bool {
        let center = region.center
        let lonCheck = center.longitude > SupportedArea.bottomLeft.longitude &&
        center.longitude < SupportedArea.bottomRight.longitude
        let latCheck = center.latitude > SupportedArea.bottomLeft.latitude &&
        center.latitude < SupportedArea.topLeft.latitude
        return lonCheck && latCheck
    }
}

extension MKCoordinateSpan {
    static let defaultValue = Self(latitudeDelta: 0.01, longitudeDelta: 0.01)
}

extension MKCoordinateRegion {
    init(from location: CLLocationCoordinate2D) {
        self.init(
            center: location,
            span: MKCoordinateSpan.defaultValue
        )
    }
    
    init(from coordinates: Coordinates) {
        self.init(from: CLLocationCoordinate2D(from: coordinates))
    }
    
    static let defaultValue = Self(from: CLLocationCoordinate2D.defaultValue)
}

extension CLLocationCoordinate2D {
    init(from coordinates: Coordinates) {
        self.init(latitude: coordinates.lat, longitude: coordinates.lng)
    }
    
    static let defaultValue = Self(from: Coordinates.defaultValue)
}
