//
//  ContentView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import SwiftUI
import StoreKit

struct ContentView: View {
    @EnvironmentObject private var animationVM: SplashViewAnimationViewModel
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject var networkConnection: NetworkConnection
    @EnvironmentObject var errorVM: ErrorViewModel
    @AppStorage("hasShownRateUs") private var hasShownRateUs: Bool = false
    @State private var showRateUsAlert: Bool = false
    
    @State private var isSplashViewAnimationFinished = false
    
    var body: some View {
        NavigationView {
            Group {
                if userVM.isSignedIn && animationVM.isAnimationFinished {
                    AppNavigation()
                } else {
                    SplashScreenView()
                }
            }
            .onChange(of: networkConnection.connection) {
                errorVM.setContent(
                    data: ErrorBannerData(
                        description: "You appear to be offline, please check your network connection",
                        disappearAfter: nil,
                        dismissable: false
                    )
                )
                errorVM.setBannerVisibility(!$0)
            }
            .onChange(of: hasShownRateUs) { value in
                if let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene {
                    SKStoreReviewController.requestReview(in: scene)
                }
            }
            .onAppear {
                if !hasShownRateUs {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 180) {
                        hasShownRateUs = true
                    }
                }
            }
        }
    }
}

struct RateAppView: View {
    var body: some View {
        EmptyView()
            .onAppear {
                if let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene {
                    SKStoreReviewController.requestReview(in: scene)
                }
            }
    }
}
