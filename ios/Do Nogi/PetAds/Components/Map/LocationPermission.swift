//
//  LocationPermission.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/12/2023.
//

import SwiftUI
import CoreLocation

class LocationPermission: NSObject, ObservableObject, CLLocationManagerDelegate {
    
    @Published private(set) var authorizationStatus : CLAuthorizationStatus = .notDetermined
    private let locationManager = CLLocationManager()
    
    override init() {
        super.init()
        locationManager.delegate = self
        locationManager.desiredAccuracy = kCLLocationAccuracyBest
        locationManager.startUpdatingLocation()
    }
    
    func requestLocationPermission()  {
        locationManager.requestWhenInUseAuthorization()
    }
    
    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        authorizationStatus = manager.authorizationStatus
        if authorizationStatus == .notDetermined || authorizationStatus == .denied {
            requestLocationPermission()
        }
    }
    
    func getCurrentLocation() -> CLLocationCoordinate2D? {        
        return locationManager.location?.coordinate
    }
}
