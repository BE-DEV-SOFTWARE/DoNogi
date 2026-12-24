//
//  NotificationsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 13/05/2023.
//

import SwiftUI
import DynamicScaler

struct NotifiedAdsView: View {
    @StateObject private var notifiedVM = NotifiedViewModel(
        service: NotifiedService()
    )
    @State private var scaleFactor = 1.0
    @State private var scrollOffset: CGFloat = 0
    @State private var contentOffset: CGFloat = -150
    @State var selectedAd: Ad?
    
    var body: some View {
        AuthenticatedView(role: .user) { _ in
            ScrollViewReader { scrollView in
                ScrollView {
                    VStack {
                        DynamicScaler(scaleFactor: $scaleFactor, scrollOffset: $scrollOffset, dynamicImage: Image.corgiBackground)
                            .overlay(
                                HeaderTitleWithShadow()
                            )
                            .mask {
                                Rectangle().frame(height: 395)
                                    .offset(y: -70)
                            }
                        
                        VStack(alignment: .leading, spacing: 5) {
                            Text("Notifications \(notifiedVM.countNotifications())")
                                .font(.poppinsBold(size: 28))
                                .padding(.horizontal, 24)
                            switch notifiedVM.state {
                            case .loading:
                                ProgressView()
                            case .success(let notifiedPetAdList):
                                SucessView(notifiedPetAdList: notifiedPetAdList)
                            case .failed(let error):
                                if EnvConfig.current == .production {
                                    NoNotifiedAdsView()
                                } else {
                                    Text("Error while fetching data \n\(error.localizedDescription)")
                                        .foregroundColor(Color.red)
                                }
                            default:
                                if EnvConfig.current == .production {
                                    NoNotifiedAdsView()
                                } else {
                                    Text(".na State should never happen 🤯")
                                }
                            }
                        }
                        .padding(.vertical)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        
                        Spacer()
                    }
                    .background(BackgroundGradient())
                    .task {
                        await notifiedVM.getNotifiedAds()
                    }
                }
            }
            .edgesIgnoringSafeArea(.top)
        }
    }
    
    
    @ViewBuilder
    private func SucessView(notifiedPetAdList: [NotifiedAd]) -> some View {
        let sortedNotifiedPetAdList: [NotifiedAd] = notifiedPetAdList.sorted { !$0.isRead && $1.isRead }
        if sortedNotifiedPetAdList.isEmpty {
            NoNotifiedAdsView()
        } else {
            ForEach(notifiedPetAdList, id: \.self) { notifiedPetAd in
                NavigationLink(destination: DetailedPetAdView(petAd: notifiedPetAd.advertisement), tag: notifiedPetAd.advertisement, selection: $selectedAd) {
                    NotifiedPetAdCard(notifiedPetAd: notifiedPetAd)}
            }
            .buttonStyle(.plain)
            
            
            .padding()
        }
    }
    
    @ViewBuilder
    private func NoNotifiedAdsView() -> some View {
        VStack {
            Text("We’re sorry! We don’t have any notifications for you at the moment.")
                .font(.poppinsRegular(size: 16))
                .foregroundStyle(Color.regularGray)
                .multilineTextAlignment(.leading)
                .padding(.horizontal, 20)
            Spacer()
            
            Image.confusedDog
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(height: 280)
        }
        .frame(maxWidth: .infinity)
        .padding()
    }
}

#if DEBUG
struct NotifiedAdsView_Previews: PreviewProvider {
    static var previews: some View {
        let userVM = UserViewModel()
        
        NavigationView {
            NotifiedAdsView()
        }
        .environmentObject(userVM)
    }
}
#endif
