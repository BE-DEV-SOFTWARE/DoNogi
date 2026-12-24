//
//  AdProcessView.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/06/2023.
//

import SwiftUI
import AdaptiveSheet

struct AdProcessView: View {
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @Environment(\.dismiss) private var dismiss
    
    @State private var isShowingSubmittedAdSheet = false
    @State private var step: AdProcessStep = .adTypeSelection
    @State private var isLoading = false
    @State private var isShowingLoginSheet = false
    
    private var canGoToNextStep: Bool {
        switch step {
            // Steps with no validation
        case .adTypeSelection, .dateSelection:
            true
        case .photoSelection:
            petAdVM.isAtLeastOnePictureSelected
        case .moreInformation:
            petAdVM.descriptionValidation
        case .petIDCard:
            petAdVM.isPetProfileComplete
        case .confirmAdView:
            petAdVM.isReadyToSubmit
        }
    }
    
    private var isScrollable: Bool {
        step == .confirmAdView
    }
    
    private var continueButtonText: LocalizedStringKey {
        switch step {
        case .moreInformation:
            return petAdVM.adIn.description.isEmpty ? "Continue without details" : "Continue"
        case .confirmAdView:
            return "Publish my ad now!"
        case .photoSelection:
            return canGoToNextStep ? "Continue" : "Add at least one image"
        case .petIDCard:
            if canGoToNextStep {
                return "Continue"
            } else {
                if petAdVM.adIn.colors.isEmpty {
                    return "Select at least one color"
                } else if petAdVM.adIn.petSize == nil {
                    return "Select a pet size"
                } else if !petAdVM.isSupportedArea {
                    return "Select a valid location"
                } else {
                    return "Continue"
                }
            }
        default:
            return "Continue"
        }
    }
    
    var body: some View {
        ScrollView {
            TabView(selection: $step) {
                ForEach(AdProcessStep.allCases, id: \.self) { currentStep in
                    AdvertisementLayout(
                        navTitle: currentStep.title ?? "",
                        subtitle: currentStep.subtitle,
                        content: {
                            ContentView(step: currentStep)
                        },
                        continueButton: ContinueButton,
                        selectedDotIndex: currentStep.rawValue,
                        numberOfSteps: numberOfStepsForStep(currentStep),
                        backAction: previousStep,
                        closeAction: {
                            UIScrollView.appearance().isScrollEnabled = true
                            dismiss()
                        },
                        isScrollable: isScrollable
                    )
                    .padding(.vertical)
                    .padding(.top, ScreenSize.isHeightLessThan670 ? 20 : 36)
                    .tag(currentStep)
                    .onTapGesture {
                        if currentStep == .moreInformation || currentStep == .confirmAdView {
                            hideKeyboard()
                        }
                    }
                }
            }
            .frame(
                width: UIScreen.main.bounds.width,
                height: UIScreen.main.bounds.height
            )
            .tabViewStyle(PageTabViewStyle(indexDisplayMode: .never))
            .onAppear {
                UIScrollView.appearance().isScrollEnabled = false
            }
        }
        .fullScreenCover(isPresented: $isShowingLoginSheet) {
            UserAuthView(
                mode: .signUp,
                openedFromInviteToSugnUpView: true
            )
        }
        .scrollDisabled(true)
        .edgesIgnoringSafeArea(.vertical)
        .sheet(isPresented: $isShowingSubmittedAdSheet, onDismiss: {
            nextStep()
        }) {
            VStack {
                Color.white.frame(height: 10)
                YourAdIsSubmitted(isLoading: $isLoading)
            }
            .interactiveDismissDisabled()
            .presentationDetents([.height(UIScreen.main.bounds.height * 0.55)])
        }
    }
    
    private func hideKeyboard() {
        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
    
    private func nextStep() {
        withAnimation {
            guard !step.isLastStep else {
                petAdVM.resetPetAdForm()
                return dismiss()
            }
            step = step.nextStep()
        }
    }
    
    private func previousStep() {
        withAnimation {
            guard !step.isFirstStep else {
                UIScrollView.appearance().isScrollEnabled = true
                dismiss()
                return
            }
            step = step.previousStep()
        }
    }
    
    private func numberOfStepsForStep(_ step: AdProcessStep) -> Int? {
        switch step {
        case .confirmAdView:
            return nil
        default:
            return AdProcessStep.numberOfSteps
        }
    }
    
    @ViewBuilder
    func ContinueButton() -> some View {
        Button(continueButtonText) {
            guard step == .confirmAdView else {
                return nextStep()
            }
            
            if userVM.currentUser?.role == .visitor {
                // Ensure only one presentation at a time
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    isShowingLoginSheet = true
                }
            } else {
                isLoading = true
                // Toggle the sheet presentation after a short delay to avoid presentation conflict
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                    isShowingSubmittedAdSheet = true
                    
                    Task {
                        do {
                            try await petAdVM.createAd()
                        } catch {
                            errorVM.setContent(error)
                            errorVM.showBanner()
                        }
                        isLoading = false
                    }
                }
            }
        }
        .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
        .disabled(isLoading || !canGoToNextStep)
        .buttonStyle(Primary(loading: isLoading, isGradient: true))
    }
    
    @ViewBuilder
    private func ContentView(step: AdProcessStep) -> some View {
        switch step {
        case .adTypeSelection:
            AdTypeSelectionView(adIn: $petAdVM.adIn)
        case .petIDCard:
            YourLostPetView(adIn: $petAdVM.adIn)
        case .photoSelection:
            AddPhotosView(petUIImages: $petAdVM.uiImages)
        case .dateSelection:
            PetCalendar(date: $petAdVM.adIn.date)
        case .moreInformation:
            AddMoreInfoView(description: $petAdVM.adIn.description)
        case .confirmAdView:
            PetAdFormView()
        }
    }
}

struct AdProcessView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            AdProcessView()
        }
    }
}
