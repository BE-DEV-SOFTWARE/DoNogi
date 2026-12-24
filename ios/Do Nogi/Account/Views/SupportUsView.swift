//
//  SupportUsView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 20/11/2023.
//

//import SwiftUI
//import AdmobSwiftUI
//
//struct SupportUsView: View {
//    @Environment(\.dismiss) var dismiss
//    @EnvironmentObject private var userVM: UserViewModel
//    @State private var isShowingDonationView = false
//    private let adCoordinator = InterstitialCoordinator(
//        appOpenadUnitID: EnvConfig.googleAdMobAppKey,
//        adUnitID: EnvConfig.googleAdMobVideo)
//    private let adViewControllerRepresentable = AdViewControllerRepresentable()
//    @State private var isButtonTapped: Bool = false
//    @State private var isAdReady: Bool = false
//    
//    var body: some View {
//        NavigationView {
//            VStack {
//                Text("If you like Do Nogi App and you want to support us, here is a way to do so!")
//                    .multilineTextAlignment(.leading)
//                    .fixedSize(horizontal: false, vertical: true)
//                    .frame(maxWidth: .infinity)
//                    .font(.poppinsRegular(size: 16))
//                    .foregroundColor(.regularGray)
//                    .padding(.horizontal)
//                    .padding(.top, 30)
//                Spacer()
//                
//                Image.dogWithFrisbee
//                    .resizable()
//                    .aspectRatio(contentMode: .fit)
//                    .frame(width: 273)
//                
//                Spacer()
//                VStack(spacing: 16) {
//                    DonateButton()
////                    AdButton()
//                    LaterButton()
//                }
//                .padding(.horizontal, 24)
//            }
//            .background(
//                Image.supportUsBackground
//                    .resizable()
//                    .aspectRatio(contentMode: .fill)
//                    .edgesIgnoringSafeArea(.all)
//            )
//            .fullScreenCover(isPresented: $isShowingDonationView, content: {
//                NavigationView {
//                    DonationView()
//                }
//            })
//            .background {
//                adViewControllerRepresentable
//                    .frame(width: .zero, height: .zero)
//            }
//        }
//        .navigationBarHidden(true)
//    }
//    
//    @ViewBuilder
//    func DonateButton() -> some View {
//        Button {
//            isShowingDonationView.toggle()
//        } label: {
//            Text("Support the app")
//                .foregroundColor(.white)
//        }
//        .buttonStyle(Primary(isGradient: true))
//        .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
//    }
//    
////    @ViewBuilder
////    func AdButton() -> some View {
////        Button {
////            isButtonTapped = true
////            adCoordinator.loadAd { isAdReady in
////                self.isAdReady = isAdReady
////                if isAdReady {
////                    adCoordinator.showAd(from: adViewControllerRepresentable.viewController)
////                }
////                userVM.incrementAdsWatched()
////                isButtonTapped = false
////
////            }
////        } label: {
////            if isButtonTapped {
////                ProgressView()
////                    .foregroundColor(.white)
////            } else {
////                Text("Watch a 30s Ad")
////                    .foregroundColor(.white)
////            }
////        }
////        .disabled(isButtonTapped)
////        .buttonStyle(Primary(isGradient: true))
////        .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
////    }
//    
//    
//    @ViewBuilder
//    func LaterButton() -> some View {
//        Button {
//            dismiss()
//        } label: {
//            Text("Maybe later").foregroundStyle(LinearGradient.lightBrown)
//                .font(.poppinsSemiBold(size: 20))
//        }
//        .buttonStyle(ShadowButton())
//    }
//}
//
//#Preview {
//    NavigationView{
//        SupportUsView()}
//}
