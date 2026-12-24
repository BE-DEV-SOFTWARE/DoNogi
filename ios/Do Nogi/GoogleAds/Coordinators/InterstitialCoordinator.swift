//
//  InterstitialCoordinator.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 01/12/2023.
//


//import GoogleMobileAds
//import SwiftUI
//
//public class InterstitialCoordinator: NSObject, GADFullScreenContentDelegate {
//    private var appOpenAd: GADAppOpenAd?
//    private var interstitial: GADInterstitialAd?
//    private let appOpenadUnitID: String
//    private let adUnitID: String
//    
//    public init(appOpenadUnitID: String = "ca-app-pub-3940256099942544/5662855259", adUnitID: String = "ca-app-pub-3940256099942544/4411468910") {
//        self.adUnitID = adUnitID
//        self.appOpenadUnitID = appOpenadUnitID
//    }
//    
//    public func loadAd(completion: @escaping (Bool) -> Void) {
//            clean()
//            GADInterstitialAd.load(withAdUnitID: adUnitID, request: GADRequest()) { ad, error in
//                self.interstitial = ad
//                self.interstitial?.fullScreenContentDelegate = self
//                completion(ad != nil)
//            }
//        }
//        
//        public func showAd(from viewController: UIViewController) {
//            guard let interstitial = interstitial else {
//                return print("Ad wasn't ready")
//            }
//            
//            interstitial.present(fromRootViewController: viewController)
//        }
//    
//    // MARK: - Async/await
//    public func loadInterstitialAd() async throws -> GADInterstitialAd {
//        clean()
//        
//        return try await withCheckedThrowingContinuation { continuation in
//            GADInterstitialAd.load(withAdUnitID: adUnitID, request: GADRequest()) { ad, error in
//                if let error = error {
//                    continuation.resume(throwing: error)
//                } else if let ad = ad {
//                    ad.fullScreenContentDelegate = self
//                    continuation.resume(returning: ad)
//                }
//            }
//        }
//    }
//    
//    public func loadAppOpenAd() async throws -> GADAppOpenAd {
//        clean()
//        
//        return try await withCheckedThrowingContinuation { continuation in
//            GADAppOpenAd.load(with   AdUnitID: appOpenadUnitID, request: GADRequest()) { ad, error in
//                if let error = error {
//                    continuation.resume(throwing: error)
//                } else if let ad = ad {
//                    ad.fullScreenContentDelegate = self
//                    continuation.resume(returning: ad)
//                }
//            }
//        }
//    }
//    
//    private func clean() {
//        interstitial = nil
//        appOpenAd = nil
//    }
//    
//    // MARK: - GADFullScreenContentDelegate methods
//    public func adDidDismissFullScreenContent(_ ad: GADFullScreenPresentingAd) {
//        clean()
//    }
//}
