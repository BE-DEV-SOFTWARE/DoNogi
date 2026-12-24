//
//  AdConfirmationView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import MapKit

struct AdConfirmationView: View {
    @Environment(\.dismiss) private var dismiss
    @AppStorage("lang") private var lang: String = "en"
    @State private var selectedDate = Date()
    
    @State private var petUIImages: [UIImage] = []
    @State private var region = MKCoordinateRegion(center: CLLocationCoordinate2D(latitude: 52.233536, longitude: 20.999018), span: MKCoordinateSpan(latitudeDelta: 0.1, longitudeDelta: 0.1))
    @State private var isShowingCalendarView = false
    @State private var colors: [PetColor] = []
    @State var text = ""
    @State private var gender: Gender?
    @State private var pet: PetType?
    @State private var size: PetSize?
    
    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                
                AddPhotosView(petUIImages: $petUIImages)
                
                YouAreLookingFor()
                
                Description()
                
                VStack(spacing: 12) {
                    Text("Pet profile")
                        .foregroundColor(.darkBrown)
                        .font(.poppinsSemiBold(fontSize: 20))
                        .frame(maxWidth: .infinity, alignment: .leading)
                    HStack {
                        PetTypeAndGenderPicker(gender: $gender, pet: $pet)
                        
                        VStack {
                            PetColorPicker(colors: $colors)
                            
                            PetSizePicker(size: $size)
                        }
                    }
                    PetBreedPicker()
                }
                Calendar()
                
                PetLocationOnTheMap()
                    .frame(height: 333)
                
                Button("Publish my add now!") {}
                    .buttonStyle(Primary(isGradient: true))
                    .padding(.vertical)
            }
            .shadow(color: .darkBrown.opacity(0.2), radius: 10.5, x: 3, y: 3)
            .frame(maxWidth: .infinity)
            .padding()
        }
        .background(BackgroundGradient())
        .adaptiveHeightSheet(isPresented: $isShowingCalendarView) {
            ChooseLostDate()
        }
    }
    
    @ViewBuilder
    private func ChooseLostDate() -> some View {
        VStack(spacing: 12) {
            Text("Choose lost date")
                .font(.poppinsBold(fontSize: 24))
            PetCalendar(selectedDate: $selectedDate)
                .padding(.vertical, 12)
            Button("Save") {}
                .buttonStyle(Primary(isGradient: true))
        }
        .padding(.horizontal)
    }
    
    @ViewBuilder
    private func Description() -> some View {
        VStack(spacing: 12) {
            Text("Description")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(fontSize: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            AddMoreInfoView(text: $text, size: 80)
        }
    }
    
    @ViewBuilder
    private func YouAreLookingFor() -> some View {
        VStack(spacing: 12) {
            Text("You're looking for...")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(fontSize: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            PetOwnerPicker()
        }
    }
    
    @ViewBuilder
    private func Calendar() -> some View {
        VStack(spacing: 12) {
            Text("Date and location")
                .foregroundColor(.darkBrown)
                .font(.poppinsSemiBold(fontSize: 20))
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack {
                Image.calendar
                    .padding(.leading, 6)
                Text(LocalizedStringKey(DateFormatter.completeLocalized(lang).string(from: selectedDate).capitalized))
                    .foregroundColor(.regularGray)
                Spacer()
                
                Image.chevronRight
                    .foregroundColor(.gray)
                    .font(.system(size: 24, weight: .medium))
            }
            .padding()
            .font(.poppinsRegular(fontSize: 16))
            .frame(maxWidth: .infinity, alignment: .leading)
            .overlay(
                RoundedRectangle(cornerRadius: 30)
                    .stroke(LinearGradient(gradient: Gradient(colors: [Color.lightBrown, Color.regularBrown]), startPoint: .leading, endPoint: .trailing).opacity(0.3), lineWidth: 1)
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

struct ConfirmAdView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView{
            AdvertisementLayout(
                navTitle: "Confirm your ad",
                content: { AdConfirmationView() },
                continueButton: { EmptyView() },
                backAction: { }
            )
        }
    }
}
