//
//  NotifiedViewModel.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 10/12/2023.
//

import Foundation

@MainActor
class NotifiedViewModel: ObservableObject {
    
    enum State {
        case na
        case loading
        case success(data: [NotifiedAd])
        case failed(error: Error)
    }
    
    @Published private(set) var state: State = .na
    
    private let service: NotifiedService
    
    init(service: NotifiedService) {
        self.service = service
    }
    
     func countNotifications() -> Int {
          switch state {
          case .success(let notifiedPetAdList):
              return notifiedPetAdList.count
          default:
              return 0
          }
      }
    
    func getNotifiedAds() async {
        self.state = .loading
        
        do {
            let notifiedAdsList = try await service.getNotifiedAds()
            self.state = .success(data: notifiedAdsList)
        } catch {
            self.state = .failed(error: error)
        }
    }
}
