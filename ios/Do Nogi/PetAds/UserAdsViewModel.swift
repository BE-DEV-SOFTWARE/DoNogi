//
//  UserAdsViewModel.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 11/12/2023.
//

import Foundation

@MainActor
class UserAdsViewModel: ObservableObject {

    enum State {
        case na
        case loading
        case success(data: [Ad])
        case failed(error: Error)
    }

    @Published private(set) var state: State = .na

    private let service: AdService

    init(service: AdService) {
        self.service = service
    }

    func getUserAds() async {
        self.state = .loading

        do {
            let userAdsList = try await service.getUserAds()
            self.state = .success(data: userAdsList)
        } catch {
            self.state = .failed(error: error)
        }
    }
    
 
}
