//
//  Test.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 19/07/2023.
//

import SwiftUI

import SwiftUI
import MapKit
import UIKit

struct YourLostPetViewTest: View {
    @State private var region = MKCoordinateRegion(center: CLLocationCoordinate2D(latitude: 52.233536, longitude: 20.999018), span: MKCoordinateSpan(latitudeDelta: 0.03, longitudeDelta: 0.03))
    @State private var isShowingMapView = false
    @State private var isShowingColorSelection = false
    @State private var isShowingPetTypeSelection = false
    
    var body: some View {
        ZStack {
            VStack(spacing: 1) {
                HStack {
                    DogImage()
                        .onTapGesture {
                            isShowingPetTypeSelection.toggle()
                        }
                    VStack {
                        SelectColorSection()
                            .onTapGesture {
                                withAnimation {
                                    isShowingColorSelection.toggle()
                                }
                            }
                        
                        SelectSizeSeciton()
                        
                        SelectBreedSection()
                    }
                }
                .padding()
                
                Spacer()
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            
            LocationOnTheMap(region: $region, extend: isShowingMapView)
                .padding(isShowingMapView ? 0 : 16)
                .onTapGesture {
                        isShowingMapView = true
                }
                .background(BackgroundGradient())
                .adaptiveHeightSheet(isPresented: $isShowingColorSelection) {
                    SelectColorView()
                }
                .adaptiveHeightSheet(isPresented: $isShowingPetTypeSelection) {
                    ChooseTypeOfPet()
                }
        }
    }
    
    @ViewBuilder
    private func LocationOnTheMap(region: Binding<MKCoordinateRegion>, extend: Bool) -> some View {
        VStack(spacing: 0) {
            if extend {
                MapView(showSearchAndSaveViews: true, showExtendedMapView: $isShowingMapView)
                    .transition(.opacity)
            } else {
                HStack {
                    Image.location
                        .foregroundStyle(.linearGradient(Gradient(colors: [Color.regularOrange, Color.regularBrown]), startPoint: .leading, endPoint: .trailing))
                    
                    Text("Choose or type last location")
                        .font(.poppinsRegular(fontSize: 16))
                    
                    Spacer()
                    
                    Image.chevronRight
                        .foregroundColor(.gray)
                        .font(.system(size: 26, weight: .medium))
                }
                .padding()
                .background(Rectangle().fill(Color.white)
                    .cornerRadius(26, corners: [.topLeft, .topRight]))
                MapView(showSearchAndSaveViews: false, showExtendedMapView: $isShowingMapView)
                    .frame(height: 300)
            }
        }
        .animation(.linear(duration: 0.5), value: extend)
        .transition(.opacity)
    }
    
    @ViewBuilder
    private func DogImage() -> some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Image.dog
                    .resizable()
                    .frame(width: 60, height: 60)
                    .foregroundColor(.white)
                    .padding(36)
                    .background(RoundedRectangle(cornerRadius: 24).fill(Color.lightBlue))
                    .overlay(
                        VStack {
                            Spacer()
                            HStack {
                                Spacer()
                                Image.unknown
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(width: 25, height: 16)
                                    .padding(12)
                                    .background(Rectangle().fill(Color.white))
                                    .cornerRadius(20, corners: [.topLeft, .bottomRight])
                            }
                        }
                    )
            }
        }
    }
    
    @ViewBuilder
    private func SelectBreedSection() -> some View {
        HStack {
            Image.paw
                .foregroundStyle(.linearGradient(Gradient(colors: [Color.regularOrange, Color.regularBrown]), startPoint: .leading, endPoint: .trailing))
            Spacer()
            
            Text("Select a breed")
                .font(.poppinsRegular(fontSize: 14))
                .foregroundColor(Color.regularGray)
            Spacer()
            chevronButton()
        }
        .fixedSize(horizontal: false, vertical: true)
        .padding()
        .frame(height: 30)
        .frame(maxWidth: .infinity)
        .padding(6)
        .background(Capsule().fill(Color.white))
    }
    
    @ViewBuilder
    private func SelectSizeSeciton() -> some View {
        HStack {
            Text("")
                .padding(10)
                .background(Circle().fill(Color.regularGray))
            Spacer()
            Text("Select size")
                .font(.poppinsRegular(fontSize: 14))
                .foregroundColor(Color.regularGray)
            
            Spacer()
            
            chevronButton()
        }
        .padding()
        .frame(height: 30)
        .frame(maxWidth: .infinity)
        .padding(6)
        .background(Capsule()
            .fill(Color.white))
    }
    
    @ViewBuilder
    private func SelectColorSection() -> some View {
        HStack {
            Text("?")
                .padding(7)
                .fontWeight(.bold)
                .foregroundColor(.white)
                .background(Circle().fill(Color.orange))
            Spacer()
            
            Text("Select color")
                .font(.poppinsRegular(fontSize: 14))
                .foregroundColor(Color.regularGray)
            Spacer()
            
            chevronButton()
        }
        .padding()
        .frame(height: 30)
        .frame(maxWidth: .infinity)
        .padding(6)
        .background(Capsule().fill(Color.white))
    }
    
    @ViewBuilder
    private func chevronButton() -> some View {
        Image(systemName: "chevron.right")
            .foregroundColor(.gray)
            .font(.system(size: 20, weight: .medium))
        
    }
}

struct YourLostPetViewTest_Previews: PreviewProvider {
    static var previews: some View {
        YourLostPetViewTest()
    }
}


