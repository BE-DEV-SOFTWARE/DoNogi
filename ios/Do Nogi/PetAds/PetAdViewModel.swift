//
//  PetAdViewModel.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 15/10/2023.
//

import SwiftUI
import MapKit

class PetAdViewModel: ObservableObject {
    @StateObject private var donationVM = DonationViewModel()
    @AppStorage("numberAdsWatched") var numberAdsWatched: Int = 0
    @Published var adIn = AdCreate()
    @Published var uiImages = [UIImage]()
    @Published var adFilter = AdFilter()
    @Published var isShowingSupportUsView = false
    @Published private(set) var regionStringLocation: String?
    @Published private(set) var region: MKCoordinateRegion?
    @Published private(set) var filterRegion: MKCoordinateRegion?
    @Published private(set) var filterRegionStringLocation: String?
    @Published private(set) var isSupportedArea: Bool = true
    @Published private(set) var ads: [Ad] = []
    @Published private(set) var perfectMatchAds: [Ad]?
    @Published var isLoading = false
    @Published var testingImage: UIImage?
    private var hasNextPage = true
    private var currentPage = 1
    public let limit: Int = 20
    
    var isAtLeastOnePictureSelected: Bool { !uiImages.isEmpty }
    var isPetProfileComplete: Bool {
        adIn.petSize != nil
        && !adIn.colors.isEmpty
        && isSupportedArea
    }
    
    var descriptionValidation: Bool {
        self.adIn.description.count <= 1000
    }
    
    var isReadyToSubmit: Bool {
        isPetProfileComplete
        && isAtLeastOnePictureSelected
        //TODO: Add check for 3 month ago
        && adIn.date <= Date()
    }
    
    @MainActor
    func resetPetAdForm() {
        adIn = AdCreate()
        uiImages = []
        region = nil
    }
    
    @MainActor
    func resetAds() {
        ads = []
        currentPage = 1
        hasNextPage = true
        region = nil
        filterRegion = nil 
        filterRegionStringLocation = nil
    }
    
    @MainActor
    func updateRegion(_ newRegion: MKCoordinateRegion) {
        region = newRegion
        isSupportedArea = LocationChecker.isInSupportedArea(newRegion)
        LocationService().convertLatLongToAddress(latitude: newRegion.center.latitude, longitude: newRegion.center.longitude) { address in
            if let address {
                self.regionStringLocation = address
            }
        }
    }
    
    @MainActor
    func updateFilterRegion(_ newRegion: MKCoordinateRegion) {
        filterRegion = newRegion
        isSupportedArea = LocationChecker.isInSupportedArea(newRegion)
        LocationService().convertLatLongToAddress(latitude: newRegion.center.latitude, longitude: newRegion.center.longitude) { address in
            if let address {
                self.filterRegionStringLocation = address
            }
        }
    }
    
    @MainActor
    func clearFiltersAndFetchAds() async throws {
        adFilter = AdFilter()
        resetAds()
        try await getAds()
    }
    
    @MainActor
    func loadNextPageIfNeeded(lastRenderedAd: Ad) async throws {
        guard let lastAd = ads.last, lastRenderedAd.id == lastAd.id else { return }
        currentPage += 1
        try await getAds()
        guard numberAdsWatched == 0 && DonationObserver.shared.donationAmount == 0 else { return }
        let currentAdIndex = ads.firstIndex(of: lastRenderedAd)
        isShowingSupportUsView = (currentAdIndex == limit - 1) && DonationObserver.shared.donationAmount == 0
    }
    
    @MainActor
    func createAd() async throws {
        guard isReadyToSubmit else { fatalError("Current ad is not ready to submit") }
        adIn.address = regionStringLocation ?? "Warszawa"
        guard let region else { fatalError("Region is not sent correctly in createAd") }
        adIn.coordinates = Coordinates(lat: region.center.latitude, lng: region.center.longitude)
        let newAd = try await AdService().createAd(adIn: adIn)
        try await uploadAdPictures(adId: newAd.id)
    }
    
    @MainActor
    private func uploadAdPictures(adId: UUID) async throws {
        guard isAtLeastOnePictureSelected else { fatalError("Cannot create an ad without any images") }
        
        let imageDataArray = uiImages.map { image in
            //TODO: Hangle image error instead of fatal
            let processedImage = image.process()
            guard let imageData = processedImage.jpegData(compressionQuality: 0.7) else { fatalError("Image data compression failed") }
            testingImage = UIImage(data: imageData)
            return imageData
        }
        _ = try await AdService().uploadPictures(adId: adId, pictures: imageDataArray)
    }
    
    @MainActor
    func getAds() async throws {
        guard hasNextPage else { return }
        let paginatedAds = try await AdService().getAds(page: currentPage, limit: limit, filters: adFilter)
        perfectMatchAds = paginatedAds.perfectMatch
        ads += paginatedAds.data
        hasNextPage = paginatedAds.hasNextPage
    }
}


