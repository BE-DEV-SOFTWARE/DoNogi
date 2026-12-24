//
//  PetListHome.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 13/05/2023.
//

import SwiftUI
// import AdmobSwiftUI


struct PetListHome: View {
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @State var selectedAd: Ad?
    
    //This is true only if a perfect match list is returned by the BE
    private var didFilter: Bool {
        petAdVM.perfectMatchAds != nil
    }
    
    var body: some View {
        AuthenticatedView(role: .visitor) { _ in
            LazyVStack {
                if let perfectMatchAds = petAdVM.perfectMatchAds {
                    if perfectMatchAds.isEmpty {
                        NoPerfectMatches()
                    } else {
                        Text("Perfect match")
                            .font(.poppinsSemiBold(size: 24))
                            .foregroundColor(Color.darkBrown)
                            .padding(.top, 8)
                            .padding(.bottom, -4)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        
                        ForEach(perfectMatchAds, id: \.self) { ad in
                            NavigationLink(destination: DetailedPetAdView(petAd: ad), tag: ad, selection: $selectedAd) {
                                LostPetCard(ad: ad)
                                    .padding(.vertical, 8)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                if !petAdVM.ads.isEmpty {
                    if didFilter {
                        Text("Similar pets")
                            .font(.poppinsSemiBold(size: 24))
                            .foregroundColor(Color.darkBrown)
                            .padding(.top, 8)
                            .padding(.bottom, -4)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        
                    }
                    ForEach(petAdVM.ads, id: \.self) { ad in
                        NavigationLink(destination: DetailedPetAdView(petAd: ad), tag: ad, selection: $selectedAd) {
                            LostPetCard(ad: ad)
                                .padding(.vertical, 8)
                        }
                        .buttonStyle(.plain)
                        .task {
                            do {
                                try await petAdVM.loadNextPageIfNeeded(lastRenderedAd: ad)
                            } catch {
                                print(error)
                            }
                        }
                        //                if (index + 1) % 5 == 0 {
                        //
                        //                    AdCard(isNotification: false)
                        //                        .padding(.vertical, 8)
                        //                }
                    }
                    NoMorePetsText()
                }
            }
        }
    }
    
    @ViewBuilder
    private func NoMorePetsText() -> some View {
        Text("There is no pets matching your categories. If you are looking for owner or for a pet, you can always add your own ad!")
            .font(.poppinsRegular(size: 16))
            .foregroundColor(.regularGray)
            .multilineTextAlignment(.leading)
            .fixedSize(horizontal: false, vertical: true)
            .padding(.bottom, 30)
    }
    
    @ViewBuilder
    private func NoPerfectMatches() -> some View {
        VStack {
            HStack {
                Image(.confusedDog)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(height: 80)
                VStack(alignment: .leading) {
                    Text("Currently, no pet")
                    Text("matches your criteria  🐾")
                }
                .foregroundStyle(Color.darkBrown)
                .font(.poppinsSemiBold(size: 16))
            }
            .padding(.vertical, 6)
            .frame(maxWidth: .infinity)
            .background {
                Rectangle()
                    .fill(.white)
                    .cornerRadius(24, corners: .allCorners)
                    .shadow(color: .darkBeige.opacity(0.3), radius: 8, x: 0, y: 0)
            }
        }
    }
}


#if DEBUG
fileprivate struct ExampleView: View {
    @State var selectedAd: Ad?
    
    var body: some View {
        NavigationView {
            PetListHome(selectedAd: selectedAd)
                .background(.gray.opacity(0.2))
        }
    }
}

struct PetListHome_Previews: PreviewProvider {
    static var previews: some View {
        ExampleView()
    }
}
#endif
