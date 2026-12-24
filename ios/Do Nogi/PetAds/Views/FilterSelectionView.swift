//
//  FiltersPopUpView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 07/06/2023.
//

import SwiftUI
import MapKit

struct FilterSelectionView: View {
    @EnvironmentObject var petAdVM: PetAdViewModel
    @StateObject var locationPermission = LocationPermission()
    @State private var dropdownStates: [DropdownType: Bool] = [
        .gender: false,
        .petType: false,
        .petSize: false,
        .colors: false,
        .breed: false
    ]
    @State var region = MKCoordinateRegion.defaultValue
    
    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Text("Filters")
                    .font(.poppinsBold(size: 24))
                AdTypeToggleButton(selectedAdType: $petAdVM.adFilter.adType)
                DropDownPetGender(
                    isExpanded: binding(for: .gender),
                    selectedGender: $petAdVM.adFilter.gender
                )
                DropDownPetSize(
                    isExpanded: binding(for: .petSize),
                    selectPetSize: $petAdVM.adFilter.petSize
                )
                DropDownPetColor(
                    isExpanded: binding(for: .colors),
                    selectedColors: $petAdVM.adFilter.colors
                )
                DropDownPet(
                    isExpanded: binding(for: .petType),
                    selectedPetType: $petAdVM.adFilter.petType
                )
                if let selectedPetType = petAdVM.adFilter.petType, selectedPetType.hasBreed {
                    DropDownPetBreed(
                        selectedBreed: $petAdVM.adFilter.breed,
                        selectedPetType: selectedPetType
                    )
                }
                DropDownPetLocation()
            }
            .grayShadow(opacity: 0.5)
            .padding()
        }
        .onChange(of: locationPermission.authorizationStatus) { authorisationStatus in
            guard authorisationStatus != .notDetermined && petAdVM.filterRegion == nil else { return }
            switch authorisationStatus {
            case .authorizedWhenInUse, .authorizedAlways:
                if let newLocation = locationPermission.getCurrentLocation() {
                    let currentUserRegion = MKCoordinateRegion(
                        center: newLocation,
                        span: MKCoordinateSpan(latitudeDelta: 0.01, longitudeDelta: 0.01)
                    )
                    petAdVM.updateFilterRegion(currentUserRegion)
                }
            default:
                petAdVM.updateFilterRegion(.defaultValue)
            }
        }
    }
    
    private enum DropdownType: CaseIterable {
        case gender, petType, petSize, colors, breed
    }
    
    private func binding(for type: DropdownType) -> Binding<Bool> {
        Binding(
            get: { dropdownStates[type] ?? false },
            set: { expand in
                closeOtherDropdowns(except: type, expand: expand)
                dropdownStates[type] = expand
            }
        )
    }
    
    private func closeOtherDropdowns(except type: DropdownType, expand: Bool) {
        for dropdown in DropdownType.allCases {
            if dropdown != type {
                dropdownStates[dropdown] = false
            }
        }
    }
}

#if DEBUG
struct FilterSelectionViewWrapper: View {
    @State var selectedGender: Gender? = nil
    @State var selectedPetType: PetType? = nil
    @State var selectedPetSize: PetSize? = nil
    @State var selectedColors: [PetColor] = [.blue, .red]
    @State var selectedBreed: Breed? = Breed(rawValue: "")
    @State var selectedAdType: AdType = AdType.foundAPet
    
    var body: some View {
        FilterSelectionView()
    }
}

struct FiltersPopUpView_Previews: PreviewProvider {
    static var previews: some View {
        FilterSelectionViewWrapper()
    }
}
#endif
