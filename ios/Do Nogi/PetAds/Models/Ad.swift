//
//  Ad.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 19/07/2023.
//

import Foundation
import SwiftUI
import MapKit


struct Ad: Identifiable, Hashable, Decodable {
    var id: UUID
    var gender: Gender
    var petType: PetType
    var petSize: PetSize
    //TODO: Change to non nullable when backend is upgraded
    var address: String?
    var pictures: [String] //list of URLs
    var breed: Breed
    var colors: [PetColor]
    var coordinates: Coordinates
    var date: Date
    var description: String
    var adType: AdType
    var createdAt: Date
    var author: Author?
    
    var mkRegion: MKCoordinateRegion {
        return MKCoordinateRegion(from: coordinates)
    }
    
    var genderAndTypeTitle: LocalizedStringKey {
        switch gender {
        case .female:
            switch petType {
            case .dog:
                "Female dog"
            case .cat:
                "Female cat"
            case .parrot:
                "Female parrot"
            case .other:
                "Female pet"
            }
        case .male:
            switch petType {
            case .dog:
                "Male dog"
            case .cat:
                "Male cat"
            case .parrot:
                "Male parrot"
            case .other:
                "Male pet"
            }
        case .unknown:
            switch petType {
            case .dog:
                "Dog"
            case .cat:
                "Cat"
            case .parrot:
                "Parrot"
            case .other:
                "Pet"
            }
        }
    }
}

struct Author: Hashable, Decodable {
    var id: UUID
    var username: String
    
    static let defaultValue = Author(id: UUID(), username: "exampleUserName88")
}

struct AdFilter: Encodable {
    var adType: AdType = .lostMyPet
    var gender: Gender?
    var petType: PetType?
    var petSize: PetSize?
    var breed: Breed = .noBreed
    var colors: [PetColor] = []
    var lat: Double?
    var lng: Double?
}

extension Ad {
    private static let locationExamples: [String] = [
        "Krucza St. area",
        "Św. Bonifacego",
        "Some other location",
        "Another location",
        "Park Street",
        "Forest Ave",
        "Green Park",
        "Ocean Drive"
    ]
    private static let imageExamples: [String] = [
        "https://images.pexels.com/photos/1805164/pexels-photo-1805164.jpeg",
        "https://images.pexels.com/photos/1851164/pexels-photo-1851164.jpeg",
        "https://images.pexels.com/photos/1254140/pexels-photo-1254140.jpeg",
        "https://images.pexels.com/photos/58997/pexels-photo-58997.jpeg",
        "https://images.pexels.com/photos/406014/pexels-photo-406014.jpeg",
    ]
    
    // Example ads for notifications
    static let defaultData: [Ad] = (0 ..< 10).map { _ in
        Ad(
            id: UUID(),
            gender: Gender.allCases.randomElement()!,
            petType: PetType.allCases.randomElement()!,
            petSize: PetSize.allCases.randomElement()!,
            address: locationExamples.randomElement()!,
            pictures: imageExamples,
            breed: .noBreed,
            colors: PetColor.allCases,
            coordinates: Coordinates.defaultValue,
            date: Date(),
            description: "Description of the Ad",
            adType: AdType.allCases.randomElement()!,
            createdAt: Date(),
            author: Author.defaultValue
        )
    }
}

typealias AdUpdate = AdCreate

struct AdCreate: Encodable, Equatable {
    var gender: Gender = .unknown
    var breed: Breed = .noBreed
    var petType: PetType? = .dog
    var colors = [PetColor]()
    var petSize: PetSize? = nil
    var coordinates: Coordinates = Coordinates.defaultValue
    //FIXME: set the value during AdProcess
    var address: String = ""
    var date = Date()
    var description: String = ""
    var adType: AdType = .lostMyPet
}

extension AdCreate {
    init(from ad: Ad) {
        self.init(
            gender: ad.gender,
            breed: ad.breed,
            petType: ad.petType,
            colors: ad.colors,
            petSize: ad.petSize,
            date: ad.date,
            description: ad.description,
            adType: ad.adType
        )
    }
}

struct PaginatedAds: Decodable {
    let data: [Ad]
    let hasNextPage: Bool
    let perfectMatch: [Ad]?
}
