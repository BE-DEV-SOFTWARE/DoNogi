//
//  ConfirmAdView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import MapKit
import AdaptiveSheet

struct PetAdFormView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.adaptiveDismiss) private var adaptiveDismiss
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @EnvironmentObject private var userVM: UserViewModel
    @State private var selectedDate = Date()
    @State private var isShowingCalendarView = false
  
    var body: some View {
        VStack(spacing: 24) {
            AddPhotosView(petUIImages: $petAdVM.uiImages)
            YouAreLookingFor()
            Description()
            VStack(spacing: 16) {
                Text("Pet profile")
                    .foregroundColor(.darkBrown)
                    .font(.poppinsSemiBold(size: 20))
                    .frame(maxWidth: .infinity, alignment: .leading)
                HStack(spacing: 12) {
                    PetTypeAndGenderPicker(
                        gender: $petAdVM.adIn.gender,
                        pet: $petAdVM.adIn.petType
                    )
                    VStack(spacing: 16) {
                        PetColorPicker(colors: $petAdVM.adIn.colors)
                        PetSizePicker(size: $petAdVM.adIn.petSize)
                    }
                }
            }
            if let petType = petAdVM.adIn.petType, petType.hasBreed {
                PetBreedPicker(
                    selectedBreed: $petAdVM.adIn.breed,
                    selectedPetType: petType
                )
            }
            Calendar()
            PetLocationOnTheMap(isSupportedArea: true, region: petAdVM.region ?? .defaultValue)
                .frame(height: 333)
        }
        .shadow(color: .darkBrown.opacity(0.2), radius: 10.5, x: 3, y: 3)
        .frame(maxWidth: .infinity)
        .adaptiveSheet(isPresented: $isShowingCalendarView) {
            ChooseLostDate()
        }
        .onChange(of: petAdVM.adIn.petType) { _ in
            petAdVM.adIn.breed = .noBreed
        }
    }
    
    @ViewBuilder
    private func ChooseLostDate() -> some View {
        VStack(spacing: 12) {
            Text("Choose lost date")
                .font(.poppinsBold(size: 24))
            PetCalendar(date: $petAdVM.adIn.date)
                .padding(.vertical, 12)
            Button("Save") {
                selectedDate = petAdVM.adIn.date
                adaptiveDismiss()
            }
                .buttonStyle(Primary(isGradient: true))
        }
        .padding(.horizontal)
    }
    
    @ViewBuilder
    private func Description() -> some View {
        VStack(spacing: 12) {
            Text("Description")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(size: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            AddMoreInfoView(description: $petAdVM.adIn.description, size: 80)
        }
    }
    
    @ViewBuilder
    private func YouAreLookingFor() -> some View {
        VStack(spacing: 12) {
            Text("You're looking for...")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(size: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            PetOwnerPicker(adIn: $petAdVM.adIn)
        }
    }
    
    @ViewBuilder
    private func Calendar() -> some View {
        VStack(spacing: 12) {
            Text("Date and location")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(size: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack {
                Image.calendar
                    .padding(.leading, 6)
                Text(LocalizedStringKey(DateFormatter.completeLocalized(userVM.appLanguage).string(from: petAdVM.adIn.date).capitalized))
                    .foregroundColor(.regularGray)
                Spacer()
                
                Image.chevronRight
                    .foregroundColor(.regularGray)
                    .font(.system(size: 24, weight: .medium))
            }
            .padding()
            .font(.poppinsRegular(size: 16))
            .frame(maxWidth: .infinity, alignment: .leading)
            .overlay(
                RoundedRectangle(cornerRadius: 30)
                    .stroke(LinearGradient.lightBrown.opacity(0.3), lineWidth: 1)
                    .shadow(color: .regularBrown, radius: 8, x: 3, y: 4)
            )
            .background(Color.white)
            .cornerRadius(30)
            .onTapGesture {
                isShowingCalendarView.toggle()
            }
        }
    }
}

struct PetAdFormView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView{
            AdvertisementLayout(
                navTitle: "Confirm your ad",
                content: { PetAdFormView() },
                continueButton: { EmptyView() },
                backAction: { }
            )
        }
    }
}
