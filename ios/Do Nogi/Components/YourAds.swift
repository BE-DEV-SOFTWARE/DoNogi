//
//  YourAds.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 03/08/2023.
//

import SwiftUI

struct YourAds: View {
    @State var pets = [
        Pet(updateTime: "today at 21:35", image: "Rabbit", gender: "female", location: "Longer street name example", pet: "dog"),
        Pet(updateTime: "today at 21:35", image: "CatTree", gender: "female", location: "Longer street name example", pet: "dog")
    ]
    
    var body: some View {
        ScrollView {
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 20)], spacing: 20) {
                ForEach(pets, id: \.self) { pet in
                    VStack(alignment: .leading, spacing: 8) {
                        Image(pet.image)
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .overlay(
                                UpdateTimeLabel(pet: pet, padding: 15)
                            )
                            .overlay(
                                VStack {
                                    Spacer()
                                    GenderAndLocation(displayGenderAndLocationInRow: true, pet: pet, colorText: Color.white)
                                        .padding()
                                        .background(Color.black.opacity(0.5))
                                }
                            )
                    }
                    .cornerRadius(12, corners: .allCorners)
                }
            }
        }
    }
}



struct YourAds_Previews: PreviewProvider {
    static var previews: some View {
        YourAds()
    }
}
