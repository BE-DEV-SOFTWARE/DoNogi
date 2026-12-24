//
//  LocationService.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/12/2023.
//

import Foundation
import Combine
import MapKit
import CoreLocation
import SwiftUI


class LocationService: NSObject, ObservableObject {
    enum LocationStatus: Equatable {
        case idle
        case noResults
        case isSearching
        case error(String)
        case result
    }
    
    @Published var queryFragment: String = ""
    @Published private(set) var status: LocationStatus = .idle
    @Published private(set) var searchResults: [MKLocalSearchCompletion] = []
    
    private var queryCancellable: AnyCancellable?
    private let searchCompleter: MKLocalSearchCompleter!
    
    init(searchCompleter: MKLocalSearchCompleter = MKLocalSearchCompleter()) {
        self.searchCompleter = searchCompleter
        super.init()
        self.searchCompleter.delegate = self
        
        queryCancellable = $queryFragment
            .receive(on: DispatchQueue.main)
            .debounce(for: .milliseconds(250), scheduler: RunLoop.main, options: nil)
            .sink(receiveValue: { fragment in
                self.status = .isSearching
                if !fragment.isEmpty {
                    self.searchCompleter.queryFragment = fragment
                } else {
                    self.status = .idle
                    self.searchResults = []
                }
        })
    }
    
    func getLocation(from address: String) async throws -> CLLocationCoordinate2D?  {
        let geocoder = CLGeocoder()
        let placemarks = try await geocoder.geocodeAddressString(address)
        guard let location = placemarks.first?.location?.coordinate else { return nil }
        return location
    }
    
    func convertLatLongToAddress(latitude: Double, longitude: Double, completion: @escaping (_ address: String?)-> Void) {
        let geoCoder = CLGeocoder()
        let location = CLLocation(latitude: latitude, longitude: longitude)
        
        geoCoder.reverseGeocodeLocation(location, completionHandler: { (placemarks, error) -> Void in
            var addressComponents: [String] = []
            
            if let placeMark = placemarks?.first {
                if let city = placeMark.locality {
                    addressComponents.append(city)
                }
                if let state = placeMark.administrativeArea {
                    addressComponents.append(state)
                }
                if let street = placeMark.thoroughfare {
                    addressComponents.append(street)
                }
                let formattedAddress = addressComponents.joined(separator: " ")
                
                completion(formattedAddress)
            } else {
                completion(nil)
            }
        })
    }
}

extension LocationService: MKLocalSearchCompleterDelegate {
    func completerDidUpdateResults(_ completer: MKLocalSearchCompleter) {
        self.searchResults = completer.results
        self.status = completer.results.isEmpty ? .noResults : .result
    }

    func completer(_ completer: MKLocalSearchCompleter, didFailWithError error: Error) {
        self.status = .error(error.localizedDescription)
    }
}
