//
//  YourLostPetView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/05/2023.
//

import SwiftUI
import MapKit

struct YourLostPetView: View {
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @StateObject var locationPermission = LocationPermission()
    @State private var isShowingMapView = false
    @Binding var adIn: AdCreate
    private var region: MKCoordinateRegion {
        petAdVM.region ?? .defaultValue
    }
    
    var body: some View {
        VStack(spacing: 15) {
            HStack() {
                PetTypeAndGenderPicker(
                    gender: $adIn.gender,
                    pet: $adIn.petType
                )
                
                Spacer()
                
                VStack(spacing: 14) {
                    PetColorPicker(colors: $adIn.colors)
                    
                    PetSizePicker(size: $adIn.petSize)
                }
            }
            if let petType = adIn.petType, petType.hasBreed {
                PetBreedPicker(
                    selectedBreed: $adIn.breed,
                    selectedPetType: petType
                )
            }
            
            Button {
                isShowingMapView.toggle()
            } label: {
                PetLocationOnTheMap(
                    isSupportedArea: petAdVM.isSupportedArea,
                    region: region
                )
            }
            .buttonStyle(.plain)
            .fullScreenCover(isPresented: $isShowingMapView) {
                NavigationView {
                    MapView(region: region)
                }
            }
        }
        .onChange(of: adIn.petType) { _ in
            adIn.breed = .noBreed
        }
        .onChange(of: locationPermission.authorizationStatus) { authorisationStatus in
            guard authorisationStatus != .notDetermined && petAdVM.region == nil else { return }
            switch authorisationStatus {
            case .authorizedWhenInUse, .authorizedAlways:
                if let newLocation = locationPermission.getCurrentLocation() {
                    let currentUserRegion = MKCoordinateRegion(
                        center: newLocation,
                        span: MKCoordinateSpan(latitudeDelta: 0.01, longitudeDelta: 0.01)
                    )
                    petAdVM.updateRegion(currentUserRegion)
                    petAdVM.updateFilterRegion(currentUserRegion)
                }
            default:
                petAdVM.updateRegion(.defaultValue)
            }
        }
    }
}

struct YourLostPetView_Previews: PreviewProvider {
    static var previews: some View {
        let adIn = AdCreate()
        let isTheAreaIsSupported = false
        
        NavigationView {
            AdvertisementLayout(
                navTitle: "Pet Profile",
                title: nil,
                subtitle: "Add information about your pet.",
                content: {
                    YourLostPetView(adIn: .constant(adIn))
                },
                continueButton: {
                    Button("Continue") {}
                        .buttonStyle(Primary(isGradient: true))
                        .disabled(isTheAreaIsSupported)
                },
                selectedDotIndex: 1,
                numberOfSteps: 5
            )
        }
    }
}

