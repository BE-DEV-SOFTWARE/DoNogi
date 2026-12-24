//
//  PetLocationOnTheMap.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import MapKit

struct PetLocationOnTheMap: View {
    @EnvironmentObject private var petAdVM: PetAdViewModel

    var isSupportedArea: Bool
    var region: MKCoordinateRegion
    
    let viewSize: CGFloat = ScreenSize.isHeightLessThan670 ? 150 : 220
    
    private var locationTitle: LocalizedStringKey {
        LocalizedStringKey(petAdVM.regionStringLocation ?? "Where have you seen your pet last?")
    }
    
    var body: some View {
        ZStack(alignment: .top) {
            Map(coordinateRegion: .constant(region), showsUserLocation: true)
                .overlay(
                    CustomMapAnnotation(coordinate: region.center)
                )
                .overlay(Color.white.opacity(0.01))
            
            VStack(spacing: 0) {
                HStack {
                    Group {
                        Image.locationWhite
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(width: 18)
                        
                        Text(locationTitle)
                            .font(isSupportedArea ? .poppinsRegular(size: 15) : .poppinsBold(size: 15))
                            .multilineTextAlignment(.leading)
                    }
                    .foregroundStyle(isSupportedArea ? Color.black : Color.white)
                    
                    Spacer()
                    
                    if isSupportedArea {
                        Image.chevronRight
                            .resizable()
                            .frame(width: 12, height: 21)
                            .aspectRatio(contentMode: .fit)
                            .foregroundStyle(Color.superDarkBrown)
                            .font(.system(size: 26, weight: .medium))
                    }
                }
                .padding()
                .background(
                    Rectangle().fill(.ultraThinMaterial.opacity(isSupportedArea ? 1 : 0.5))
                        .background(isSupportedArea ? Color.clear : Color.regularRed.opacity(0.7))
                )
                if !isSupportedArea {
                    Text("Selected area not covered at the moment")
                        .font(.poppinsBold(size: 14))
                        .foregroundStyle(Color.regularRed)
                        .padding(.vertical)
                        .frame(maxWidth: .infinity)
                        .background(.ultraThinMaterial.opacity(0.9))
                }
            }
        }
        .overlay(
            ZStack {
                if !isSupportedArea {
                    RoundedRectangle(cornerRadius: 25).fill(Color.clear)
                        .overlay(
                            RoundedRectangle(cornerRadius: 25)
                                .stroke(.ultraThinMaterial.opacity(0.7), lineWidth: 3)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: 25)
                                .stroke(Color.regularRed.opacity(0.4), lineWidth: 3)
                        )
                }
            }
        )
        .cornerRadius(25)
    }
}

struct PetLocationOnTheMap_Previews: PreviewProvider {
    static var previews: some View {
        PetLocationOnTheMap(isSupportedArea: true, region: MKCoordinateRegion.defaultValue)
    }
}
