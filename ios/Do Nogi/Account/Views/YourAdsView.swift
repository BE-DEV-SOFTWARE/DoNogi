//
//  YourAdsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 02/11/2023.
//

import SwiftUI
import Foundation


struct YourAdsView: View {
    @EnvironmentObject var petAdVM: PetAdViewModel
    @EnvironmentObject var errorVM: ErrorViewModel
    @Environment(\.dismiss) private var dismiss
    @State var selectedAd: Ad?
    @State private var isShowingCreateAdProcess = false
    @State private var userAds: [Ad] = []
    @StateObject private var userAdsVM = UserAdsViewModel(
        service: AdService()
    )
    
    private var paddingForTheLastELement: CGFloat {
        ScreenSize.isHeightLessThan670 ? 120 : 100
    }
    private var foundPetAds: Bool {
        !userAds.filter { $0.adType == .foundAPet }.isEmpty
    }
    private var lostPetAds: Bool {
        !userAds.filter({ $0.adType == .lostMyPet }).isEmpty
    }
    
    var body: some View {
        AuthenticatedView(role: .user, inviteViewType: .fromSettings) { currentUser in
            CustomToolbar(
                navTitle: "My ads",
                backAction: {
                    dismiss()
                }
            ) {
                ScrollView {
                    Group {
                        if userAds.isEmpty {
                            VStack {
                                Text("Currently you have no ads added.")
                                    .font(.poppinsRegular(size: 16))
                                    .foregroundStyle(Color.regularGray)
                                Spacer()
                                
                                Image.confusedDog
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(height: 242)
                            }
                            .frame(maxWidth: .infinity)
                            .frame(height: UIScreen.main.bounds.height / 1.35)
                        } else {
                            if foundPetAds {
                                createAdSection(adType: .foundAPet)
                                    .padding(.bottom, !lostPetAds ? paddingForTheLastELement : 0)
                            }
                            if lostPetAds {
                                createAdSection(adType: .lostMyPet)
                                    .padding(.bottom, !foundPetAds ? paddingForTheLastELement : 0)
                            }
                        }
                    }
                    .padding(.bottom, paddingForTheLastELement)
                }
            }
            .task {
                do {
                    userAds =  try await AdService().getUserAds()
                } catch {
                    errorVM.setContent(error)
                    errorVM.showBanner()
                }
            }
            .navigationBarBackButtonHidden(true)
            .scrollDisabled(userAds.isEmpty)
            .background(BackgroundGradient())
            .overlay(
                ZStack {
                    VStack {
                        Spacer()
                        Rectangle()
                            .fill(Color.bananaYellowRegular)
                            .blur(radius: 8)
                            .frame(height: 90)
                            .offset(y: 15)
                            .shadow(color: Color.bananaYellowRegular, radius: 30, x: 0, y: -50)
                    }
                    .edgesIgnoringSafeArea(.bottom)
                    VStack {
                        Spacer()
                        Button("Create a new add") {
                            isShowingCreateAdProcess.toggle()
                        }
                        .buttonStyle(Primary(isGradient: true, icon: .plus))
                        .padding(.horizontal, 24)
                        .padding(.bottom)
                    }
                }
            )
            .fullScreenCover(
                isPresented: $isShowingCreateAdProcess,
                onDismiss: {
                    Task {
                        do {
                            userAds =  try await AdService().getUserAds()
                        } catch {
                            errorVM.setContent(error)
                            errorVM.showBanner()
                        }
                    }
                }
            ) {
                NavigationView {
                    AdProcessView()
                }
            }
        }
    }
    
    @ViewBuilder
    private func createNavigationLink(for ad: Ad, adType: AdType) -> some View {
        NavigationLink(destination: DetailedPetAdView(petAd: ad), tag: ad, selection: $selectedAd) {
            LostPetCard(ad: ad)
                .padding(.horizontal, 24)
                .padding(.bottom, 20)
        }
    }
    
    @ViewBuilder
    private func createAdSection(adType: AdType) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(adType.title)
                .font(.poppinsSemiBold(size: 20))
                .foregroundColor(.superDarkBrown)
                .padding(.bottom, 32)
                .padding(.leading)
            ForEach(userAds.filter { $0.adType == adType }, id: \.self) { ad in
                createNavigationLink(for: ad, adType: adType)
            }
        }
        .buttonStyle(.plain)
    }
}


#if DEBUG
struct YourAdsView_Previews: PreviewProvider {
    static var previews: some View {
        @Environment(\.dismiss) var dismiss
        NavigationView {
            YourAdsView()
        }
    }
}
#endif
