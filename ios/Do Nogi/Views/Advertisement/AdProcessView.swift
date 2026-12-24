//
//  AdProcessView.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/06/2023.
//

import SwiftUI

struct AdProcessView: View {
    @EnvironmentObject var userState: UserState
    @Environment(\.dismiss) private var dismiss
    @State private var step: AdProcessStep = .adTypeSelection
    @State private var adUIImages = [UIImage]()
    @State private var currentAdPictures = [Data]()
    @State var adIn = AdCreate()
    @State private var selectedDate = Date()
    @State private var isShowingSubmittedAdSheet = false
    @State private var isDismissed = false
    
    private var isAtLeastOnePictureSelected: Bool { !adUIImages.isEmpty }
    
    var body: some View {
        AdvertisementLayout(
            navTitle: step.title ?? "",
            subtitle: step.subtitle,
            content: ContentView,
            continueButton: ContinueButton,
            selectedDotIndex: step.rawValue,
            numberOfSteps: numberOfStepsForStep(step),
            backAction: previousStep
        )
        .adaptiveHeightSheet(isPresented: $isShowingSubmittedAdSheet, content: {
            YourAdIsSubmitted(isDismissed: $isDismissed)
        })
        .onChange(of: isDismissed) { newValue in
            nextStep()
        }
    }
    
    private func nextStep() {
        guard !step.isLastStep else {
            if isDismissed {
                dismiss()
            }
            return
        }
        step = step.nextStep()
    }
    
    private func numberOfStepsForStep(_ step: AdProcessStep) -> Int? {
        switch step {
        case .loginOptionSelection, .confirmAdView:
            return nil
        default:
            return AdProcessStep.numberOfSteps
        }
    }
    
    @ViewBuilder
    func ContinueButton() -> some View {
        //TODO: Uncomment when the navigation will be done
        //        if step != .loginOptionSelection {
        Button(action: {
            switch step {
            case .adTypeSelection:
                userState.adIn = adIn
                userState.adIn?.adType = adIn.adType
            case .petIDCard:
                userState.adIn = adIn
                userState.adIn?.color = adIn.color
                userState.adIn?.petSize = adIn.petSize
                userState.adIn?.gender = adIn.gender
                userState.adIn?.petType = adIn.petType
                //                userState.adIn?.breed = adIn.breed
            case .photoSelection:
                print("hello")
            case .dateSelection:
                userState.adIn = adIn
                userState.adIn?.date = adIn.date
            case .moreInformation:
                userState.adIn = adIn
                userState.adIn?.description = adIn.description
            case .loginOptionSelection:
                print("hello")
            case .confirmAdView:
                userState.adIn = adIn
                isShowingSubmittedAdSheet.toggle()
                Task {
                    do {
                        try await userState.createAd(adIn: adIn, id: userState.currentUser!.id)
                    }
                    catch {
                        print(error)
                    }
                }
            }
            nextStep()
        })
        {
            switch step {
            case .moreInformation:
                if adIn.description.isEmpty {
                    Text("Continue without details")
                } else {
                    Text("Continue")
                }
            case .confirmAdView:
                Text("Publish my ad now!")
            default:
                Text("Continue")
            }}
        
        .buttonStyle(Primary(isGradient: true))
        //        }
    }
    
    public func previousStep() {
        guard !step.isFirstStep else { return dismiss() }
        step = step.previousStep()
    }
    
    @ViewBuilder
    private func ContentView() -> some View {
        switch step {
        case .adTypeSelection:
            AdTypeSelectionView(adIn: $adIn)
        case .petIDCard:
            YourLostPetView(adIn: $adIn)
        case .photoSelection:
            AddPhotosView(petUIImages: $adUIImages)
        case .dateSelection:
            PetCalendar(adIn: $adIn)
        case .moreInformation:
            AddMoreInfoView(adIn: $adIn)
        case .loginOptionSelection:
            LoginView()
        case .confirmAdView:
            ConfirmAdView(adIn: adIn)
        }
    }
    
    private mutating func compressAndStorePictures() {
        guard isAtLeastOnePictureSelected else { return }
        var imagesData = [Data]()
        for image in adUIImages {
            let resizedUIImage = image.process()
            if let imageData = resizedUIImage.jpegData(compressionQuality: 0.6) {
                imagesData.append(imageData)
            } else {
                //TODO: Add banner
                print("Error")
            }
        }
        currentAdPictures = imagesData
    }
}

struct AdProcessView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            AdProcessView()
        }
    }
}
