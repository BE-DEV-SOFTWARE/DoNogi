//
//  GenderAndLocation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/05/2023.
//
import SwiftUI

struct GenderAndLocation: View {
    @EnvironmentObject var userVM: UserViewModel
    var defaultAd = Ad.defaultData
    var displayGenderAndLocationInRow = false
    var ad: Ad
    var colorText = Color.black.opacity(0.6)
    var location: Image = .location
    
    var body: some View {
        VStack(alignment: .leading) {
            Group {
                if displayGenderAndLocationInRow {
                    HStack {
                        GenderView(gender: ad.gender, petType: ad.petType)
                        Spacer()
                        //TODO: When API will have location use this:
//                        LastSeenLocationView(location: ad.location)
                        LastSeenLocationView(location: "Warszawa")
                    }
                } else {
                    HStack {
                        GenderView(gender: ad.gender, petType: ad.petType)
                    }
                    HStack {
                        //TODO: When API will have location use this:
//                        LastSeenLocationView(location: ad.location)
                        LastSeenLocationView(location: "Warszawa")
                    }
                }
            }
            .padding(.horizontal)
        }
    }
    
    @ViewBuilder
    private func LastSeenLocationView(location: String) -> some View {
        Image.locationWhite
            .resizable()
            .aspectRatio(contentMode: .fit)
            .frame(width: 20, height: 20)
       
        //TODO: When API will have location use this:
//                         Text("\(ad.location)")
        Text("Warszawa")
            .font(.poppinsRegular(size: 16))
            .foregroundColor(colorText)
    }
    
    @ViewBuilder
    private func GenderView(gender: Gender, petType: PetType) -> some View {
        ad.gender.icon
            .resizable()
            .aspectRatio(contentMode: .fit)
            .frame(width: 20, height: 20)
            .foregroundColor(ad.gender.color)
//        HStack(spacing: 5){
        Text(ad.genderAndTypeTitle)
//        }
            .font(.poppinsRegular(size: 16))
            .foregroundColor(colorText)
    }
}
