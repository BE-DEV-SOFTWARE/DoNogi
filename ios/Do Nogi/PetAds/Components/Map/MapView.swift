//
//  MapView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/05/2023.
//

import SwiftUI
import MapKit

struct MapView: View {
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @StateObject private var locationPermission = LocationPermission()
    @StateObject private var locationService = LocationService()
    @Environment(\.dismiss) private var dismiss
    @State var region = MKCoordinateRegion.defaultValue
    @State private var alertOffset: CGFloat = 60
    @State private var isKeyboardPresented = false
    @State private var currentUserLocation: CLLocationCoordinate2D?
    var isUsedForTheDropDownFilter: Bool = false
    @State private var coordinates: CLLocationCoordinate2D?

    private var isSupportedArea: Bool {
        LocationChecker.isInSupportedArea(region)
    }
    
    var showSearchAndSaveViews = true
    
    var body: some View {
        ZStack {
            VStack {
                Map(coordinateRegion: $region, showsUserLocation: true)
                    .overlay(
                        CustomMapAnnotation(coordinate: region.center)
                    )
                    .onChange(of: isSupportedArea) { newValue in
                        alertOffsetChangeDependingOnTheArea()
                    }
                    .onAppear {
                        isKeyboardPresentedObserver()
                        alertOffsetChangeDependingOnTheArea()
                    }
                    .onDisappear {
                        NotificationCenter.default.removeObserver(self)
                    }
            }
        }
        .onAppear {
            currentUserLocation = locationPermission.getCurrentLocation()
        }
        .edgesIgnoringSafeArea(.all)
        .overlay(
            ZStack {
                if showSearchAndSaveViews {
                    Spacer()
                    VStack {
                        if !isKeyboardPresented {
                            Button("Save location") {
                                if isUsedForTheDropDownFilter {
                                    petAdVM.updateFilterRegion(region)
                                } else {
                                    petAdVM.updateRegion(region)
                                }
                                dismiss()
                            }
                            .disabled(!isSupportedArea)
                            .buttonStyle(Primary(isGradient: true))
                            .background(
                                ThisAreIsNotSupportedAlert(alertOffset: alertOffset)
                            )
                            .frame(maxHeight: .infinity, alignment: .bottom)
                        }
                    }
                }
            }
            .padding()
        )
        .overlay(
            ZStack {
                VStack {
                    if showSearchAndSaveViews {
                        HStack {
                            Button {
                                dismiss()
                            } label: {
                                Image.chevronLeft
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(width: 18, height: 18)
                                    .fontWeight(.medium)
                                    .foregroundColor(.regularGray)
                                    .padding(12)
                                    .background(Circle().fill(Color.white))
                            }
                            .buttonStyle(.plain)
                            Spacer()
                            
                            HStack(spacing: 10) {
                                Image.magnifyingglass
                                    .foregroundColor(.mediumBrown)
                                
                                TextField("", text: $locationService.queryFragment)
                                    .multilineTextAlignment(.leading)
                                    .foregroundColor(.mediumBrown)
                                    .placeholder(when: locationService.queryFragment.isEmpty) {
                                        Text("Search...").foregroundColor(.mediumBrown)
                                    }
                                Spacer()
                                
                                Button {
                                    locationService.queryFragment = ""
                                } label: {
                                    Image(systemName: "xmark")
                                        .resizable()
                                        .aspectRatio(contentMode: .fit)
                                        .frame(width: 12, height: 12)
                                        .foregroundColor(.mediumBrown)
                                        .padding(.trailing, 2)
                                }
                                .buttonStyle(.plain)
                            }
                            .padding(12)
                            .background(Capsule().fill(Color.white))
                            
                            //FIXME: optimise to avoid calling getCurrentLocation so often
                            if locationPermission.authorizationStatus != .denied, let currentUserLocation {
                                Button {
                                    //Here we use the function instead of the State
                                    // currentUserLocation to have the latest location of the user
                                    // -> for example if he moves while on the MapView
                                    guard let latestUsersLocation = locationPermission.getCurrentLocation() else { return }
                                    region.center = latestUsersLocation
                                } label: {
                                    Image(systemName: LocationChecker.isPointOnUserLocation(region: region, userCoordinates: currentUserLocation) ? "location.fill" : "location")
                                        .resizable()
                                        .aspectRatio(contentMode: .fit)
                                        .frame(width: 18, height: 18)
                                        .fontWeight(.medium)
                                        .foregroundColor(.regularGray)
                                        .padding(12)
                                        .background(Circle().fill(Color.white))
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        if isKeyboardPresented {
                            List {
                                ForEach(locationService.searchResults, id: \.self) { completionResult in
                                    Button {
                                        Task {
                                            if let location = try await locationService.getLocation(from: "\(completionResult.title)") {
                                                region.center = location
                                                locationService.queryFragment = "\(completionResult.title), \(completionResult.subtitle)"
                                                
                                                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                                                    hideKeyboard()
                                                }
                                            }
                                        }
                                    } label: {
                                        Text("\(completionResult.title), \(completionResult.subtitle)")
                                            .foregroundStyle(Color.black)
                                    }
                                }
                            }
                            .listStyle(.plain)
                            .frame(height: UIScreen.main.bounds.height / 3.5)
                            .padding()
                            .background(RoundedRectangle(cornerRadius: 25).fill(Color.white))
                            .clipShape(RoundedRectangle(cornerRadius: 25))
                        }
                    }
                }
                .frame(maxHeight: .infinity, alignment: .top)
                .padding()
            }
        )
    }
    
    private func isKeyboardPresentedObserver() {
        NotificationCenter.default.addObserver(
            forName: UIResponder.keyboardWillShowNotification,
            object: nil,
            queue: .main
        ) { notification in
            self.isKeyboardPresented = true
        }
        
        NotificationCenter.default.addObserver(
            forName: UIResponder.keyboardWillHideNotification,
            object: nil,
            queue: .main
        ) { notification in
            self.isKeyboardPresented = false
        }
    }
    
    private func alertOffsetChangeDependingOnTheArea() {
        withAnimation(.interpolatingSpring(stiffness: 160, damping: 18)) {
            alertOffset = isSupportedArea ? 60 : -60
        }
    }
    
    private func hideKeyboard() {
        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
}

struct MapView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView{
            MapView()
        }
    }
}
