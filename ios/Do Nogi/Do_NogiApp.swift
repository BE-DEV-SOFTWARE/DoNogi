//
//  Do_NogiApp.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import SwiftUI
import UserNotifications
import SpyBug
//import StripeCore
//import GoogleMobileAds

@main
struct Do_NogiApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate
    @StateObject private var errorVM = ErrorViewModel()
    @StateObject private var userVM = UserViewModel()
    @StateObject private var petAdVM = PetAdViewModel()
    //    private let backendModel = PaymentViewModel()
    @StateObject private var tabBarAnimationVM = TabBarAnimationViewModel()
    @StateObject private var splashViewAnimationVM = SplashViewAnimationViewModel()
    @StateObject private var networkConnection = NetworkConnection()
    private var spyBugAuthor: String? {
        guard let currentUser = userVM.currentUser else  { return "Not logged in user" }
        return currentUser.email ?? currentUser.id.uuidString
    }
    
    
    //    init() {
    //            GADMobileAds.sharedInstance().start(completionHandler: nil)
    //        }
    //
    var body: some Scene {
        WindowGroup {
            ContentView()
            //                .environmentObject(backendModel)
                .environmentObject(userVM)
                .environmentObject(errorVM)
                .environmentObject(splashViewAnimationVM)
                .environmentObject(petAdVM)
                .environmentObject(tabBarAnimationVM)
                .environmentObject(networkConnection)
                .navigationViewStyle(.stack)
                .environment(\.locale, .init(identifier: userVM.appLanguage.identifier))
                .reportOnShake(author: spyBugAuthor)
                .banner(model: errorVM)
            //                .onOpenURL { incomingURL in
            //                    let stripeHandled = StripeAPI.handleURLCallback(with: incomingURL)
            //                    if (!stripeHandled) {
            //                        // This was not a Stripe url – handle the URL normally as you would
            //                    }
            //                }
        }
    }
    
}
