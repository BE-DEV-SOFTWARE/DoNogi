//
//  AdService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 08/09/2023.
//

import Foundation

struct AdService {
    func createAd(adIn: AdCreate) async throws -> Ad {
        var correctedAdIn = adIn
        if let petType = adIn.petType, !petType.hasBreed {
            //Remove the breed in case the selected petType does not support it
            //TODO: This should also be enforced by the backend
            correctedAdIn.breed = .noBreed
        }
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements", method: .post, payload: correctedAdIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }

    func updateAd(adId: UUID, adIn: AdUpdate) async throws -> Ad {
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/\(adId.uuidString)", method: .put, payload: adIn)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }

    func getSingleAd(adId: UUID) async throws -> Ad {
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/\(adId.uuidString)", method: .get)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }

    func uploadPictures(adId: UUID, pictures: [Data]) async throws -> Ad {
        let request = try NetworkManager.shared.createDataRequest(endpoint: "advertisements/\(adId.uuidString)/picture/")
        for picture in pictures {
            request.addDataField(named: "file", filename: "pet.jpeg", data: picture, mimeType: "image/jpeg")
        }
        return try await NetworkManager.shared.fetchJSON(request: request.asURLRequest())
    }

    func getAds(page: Int, limit: Int, filters: AdFilter) async throws -> PaginatedAds {
        let colorQueryParams = filters.colors.map { URLQueryItem(name: "colors", value: $0.rawValue) }

        var parameters = [
            URLQueryItem(name: "page", value: String(page)),
            URLQueryItem(name: "limit", value: String(limit)),
            URLQueryItem(name: "gender", value: filters.gender?.rawValue),
            //IMPORTANT: send the oppositve value because of the naming of the pickers
            //-> When a user click on "I lost my pet" he wants to see the found pets not the lost pets
            URLQueryItem(name: "adType", value: filters.adType.opposite.rawValue),
            URLQueryItem(name: "petSize", value: filters.petSize?.rawValue),
            URLQueryItem(name: "petType", value: filters.petType?.rawValue),
            URLQueryItem(name: "lat", value: filters.lat != nil ? String(filters.lat!) : nil),
            URLQueryItem(name: "lon", value: filters.lng != nil ? String(filters.lng!) : nil),
        ]
        //Avoid filtering by breed in case the selected petType does not support it
        //TODO: This should also be enforced by the backend
        if let petType = filters.petType, petType.hasBreed {
            parameters.append(URLQueryItem(name: "breed", value: filters.breed.rawValue))
        }
        parameters.append(contentsOf: colorQueryParams)
        var request = try NetworkManager.shared.createRequest(endpoint: "advertisements", method: .get, parameters: parameters)
        //This line is to avoid getting 304 when getting new data
        request.cachePolicy = .reloadIgnoringLocalCacheData
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func getUserAds() async throws -> [Ad] {
           let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/me", method: .get)
           return try await NetworkManager.shared.fetchJSON(request: request)
       }
    
    func markPetAsFound(adId: UUID) async throws -> Ad {
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/\(adId.uuidString)/pet-found", method: .put)
        return try await NetworkManager.shared.fetchJSON(request: request)
    }
    
    func archive(adId: UUID) async throws {
        let request = try NetworkManager.shared.createRequest(endpoint: "advertisements/\(adId.uuidString)/archive", method: .delete)
        try await NetworkManager.shared.fetch(request: request)
    }
    
}
