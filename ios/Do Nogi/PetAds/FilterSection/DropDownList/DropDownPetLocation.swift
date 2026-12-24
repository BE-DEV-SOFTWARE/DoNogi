//
//  DropDownPetLocation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI
import MapKit

struct DropDownPetLocation: View {
    @EnvironmentObject var petAdVM: PetAdViewModel
    @State private var isShowingMapView = false
    
    private var region: MKCoordinateRegion {
        petAdVM.filterRegion ?? .defaultValue
    }
    
    private var dropDownHeader: LocalizedStringKey {
        LocalizedStringKey(petAdVM.filterRegionStringLocation ?? "Select location")
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button{
                isShowingMapView.toggle()
            } label: {
                HStack(spacing: 16) {
                    Image.location
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 25, height: 25)
                        .foregroundStyle(.gray)
                    
                    Text(dropDownHeader)
                        .foregroundColor(.regularGray)
                        .font(.poppinsRegular(size: 18))
                    Spacer()
                    
                    Image.chevronRight
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 10, height: 20)
                        .fontWeight(.medium)
                        .foregroundColor(.gray)
                }
            }
            .buttonStyle(.plain)
            .fullScreenCover(isPresented: $isShowingMapView) {
                NavigationView {
                    MapView(region: region, isUsedForTheDropDownFilter: true)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.white)
        }
        .padding(18)
        .background(.white)
        .cornerRadius(15, corners: .allCorners, borderColor: .clear)
    }
}


struct DropDownPetLocation_Previews: PreviewProvider {
    static var previews: some View {
        DropDownPetLocation()
    }
}
