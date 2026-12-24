//
//  YourAdsView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 03/08/2023.
//

import SwiftUI

struct YourAdsView: View {
    private var lostImages: [Image] = [.undefinedAnimal]
    private var foundImages: [Image] = [ .rabbit, .catTree]
    var toolBarBackgroundColor: Color?
    let lostPet = [
        Pet(updateTime: "today at 21:35", image: "UndefinedAnimal", gender: "female", location: "Krucza St. area", pet: "dog")]
    
    let foundPet = [
        Pet(updateTime: "today at 19:48", image: "Rabbit", gender: "female", location: "Krucza St. area", pet: "cat"),
        Pet(updateTime: "today at 14:22", image: "CatTree", gender: "female", location: "Krucza St. area", pet: "dog")
    ]
    var body: some View {
        ZStack{
            BackgroundGradient()
            VStack {
                YourAd()
                Spacer()
                Button("Send a message") {}
                    .buttonStyle(Primary(isGradient: true))
                    .padding()
            }
        }
    }
    
    @ViewBuilder
    private func YourAd() -> some View {
        ScrollView{
            VStack(spacing: 30){
                VStack(alignment: .leading){
                    
                    Text("I lost my pet")
                    YourAds(pets: lostPet)
                }
                VStack(alignment: .leading){
                    Text("I'm looking for owner")
                    YourAds(pets: foundPet)
                    
                }
                
            }.padding()
                .font(.poppinsSemiBold(fontSize: 20))
        }
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                Button {
                } label: {
                    CirclePicture(isCircled: true, color: .gray, icon: .chevronLeft)
                }
                .buttonStyle(.plain)
                .padding(.vertical)
            }
            ToolbarItem(placement: .principal) {
                Text("Your ads")
                    .font(.poppinsExtraBold(fontSize: 24))
                    .foregroundStyle(LinearGradient(gradient: Gradient(colors: [Color.lightBrown, Color.regularBrown]), startPoint: .leading, endPoint: .trailing))
                    .padding(.vertical)
                    .fixedSize(horizontal: false, vertical: true)
            }}
        .navigationBarBackButtonHidden(true)
        .toolbarBackground(.hidden, for: .navigationBar)
        .navigationBarTitleDisplayMode(.inline)
        
        
    }
}

struct YourAdsView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            YourAdsView()
        }
        
    }
}
