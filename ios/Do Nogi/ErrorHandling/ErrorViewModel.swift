//
//  ErrorViewModel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 10/10/2023.
//

import SwiftUI

class ErrorViewModel: ObservableObject {
    @Published private(set) var data = ErrorBannerData()
    @Published private(set) var show = false
    
    @MainActor
    func setContent(data: ErrorBannerData) {
        self.data = data
    }
    
    @MainActor
    func setContent(_ description: LocalizedStringKey,
                    type: BannerType = .error,
                    disappearAfter: Double? = 3.0,
                    dismissable: Bool = true) {
        setContent(
            data: ErrorBannerData(
                description: description,
                type: type,
                disappearAfter: disappearAfter,
                dismissable: dismissable
            )
        )
    }
    
    @MainActor
    func setContent(_ error: Error, type: BannerType = .error, disappearAfter: Double? = 3.0, dismissable: Bool = true) {
        setContent(
            data: ErrorBannerData(
                description: LocalizedStringKey(error.localizedDescription),
                type: type,
                disappearAfter: disappearAfter,
                dismissable: dismissable)
        )
    }
    
    @MainActor
    func setBannerVisibility(_ show: Bool) {
        if !(data.description == "anulowane" || data.description == "cancelled") {
            self.show = show
        }
    }
    
    @MainActor
    func showBanner() {
        setBannerVisibility(true)
    }
    
    @MainActor
    func hideBanner() {
        setBannerVisibility(false)
    }
}

enum CustomError: Error {
    case simulatedError
}
