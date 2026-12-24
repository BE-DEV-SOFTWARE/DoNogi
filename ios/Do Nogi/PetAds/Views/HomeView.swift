//
//  HomeViewWithPets.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import DynamicScaler
import MapKit
import SwiftUI
import Combine


struct HomeView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.locale) private var locale
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var petAdVM: PetAdViewModel
    @EnvironmentObject private var errorVM: ErrorViewModel
    @State private var isShowingFilterSheet = false
    @State private var isShowingCreateAdProcess = false
    @State private var scaleFactor = 1.0
    @State private var scrollOffset: CGFloat = 0
    @State private var contentOffset: CGFloat = -150
    @State private var debounceTimer: Timer?
    @State private var selectedAdType: AdType = .lostMyPet
    private static let topId = "topIdHere"
    private let animationDuration: Double = 0.3
    private let showHeaderPosition: CGFloat = -260.0
    private let defaultPosition: CGFloat = -150.0
    
    var body: some View {
        AuthenticatedView(role: .visitor) { _ in
            ScrollViewReader { scrollView in
                ScrollView {
                    VStack {
                        DynamicScaler(scaleFactor: $scaleFactor, scrollOffset: $scrollOffset, dynamicImage: Image.dogBackground)
                            .overlay(
                                HeaderTitleWithShadow()
                            )
                            .mask {
                                Rectangle().frame(height: 395)
                                    .offset(y: -70)
                            }
                            .id(Self.topId)
                        VStack {
                            AdTypeToggleButton(selectedAdType: $selectedAdType)
                            TopListTitle()
                            if petAdVM.isLoading {
                                ProgressView()
                                    .frame(height: 200)
                            } else {
                                PetListHome()
                            }
                            AddButton()
                        }
                        .padding(20)
                    }
                    .background(
                        BackgroundGradient()
                    )
                    .frame(maxWidth: .infinity)
                    .sheet(isPresented: $isShowingFilterSheet) {
                        ScrollView {
                            VStack {
                                FilterSelectionView()
                                Spacer()
                                VStack(spacing: 4) {
                                    Button("Clear all filters") {
                                        isShowingFilterSheet.toggle()
                                        Task {
                                            do {
                                                try await petAdVM.clearFiltersAndFetchAds()
                                            } catch {
                                                errorVM.setContent(error)
                                                errorVM.showBanner()
                                            }
                                        }
                                        
                                    }.buttonStyle(Secondary())
                                        .padding(.horizontal)
                                        .padding(.top)
                                        .padding(.bottom, 5)
                                    Button("Look for my pet!") {
                                        petAdVM.isLoading = true
                                        Task {
                                            do {
                                                petAdVM.resetAds()
                                                try await petAdVM.getAds()
                                            } catch {
                                                errorVM.setContent(error)
                                                errorVM.showBanner()
                                            }
                                            petAdVM.isLoading = false
                                        }
                                        isShowingFilterSheet.toggle()
                                    }
                                    .buttonStyle(Primary(isGradient: true))
                                    .padding(.horizontal)
                                    .padding(.bottom, 5)
                                    .regularShadow(color: .ctaButtonBrown.opacity(0.5), radius: 10)
                                }
                            }
                        }
                    }
                    .task {
                        petAdVM.isLoading = true
                        do {
                            try await petAdVM.getAds()
                        } catch {
                            errorVM.setContent(error)
                            errorVM.showBanner()
                        }
                        petAdVM.isLoading = false
                    }
                    .background(
                        GeometryReader { contentGeometry in
                            Color.clear.onAppear {
                                scrollOffset = contentGeometry.frame(in: .global).minY
                            }
                            .onChange(of: contentGeometry.frame(in: .global).minY) { newOffset in
                                scrollOffset = newOffset
                                if newOffset <= showHeaderPosition {
                                    withAnimation(.easeOut(duration: animationDuration)) {
                                        // rectangle goes down
                                        contentOffset = 0
                                    }
                                } else {
                                    withAnimation(.easeOut(duration: animationDuration)) {
                                        // rectangle hidden at the top
                                        contentOffset = defaultPosition
                                    }
                                }
                            }
                        }
                    )
                }
                .overlay(
                    ZStack(alignment: .top) {
                        Rectangle().fill(Color.white)
                            .frame(height: 130)
                        Color.clear
                        StickyHeader(
                            isShowingFilterSheet: $isShowingFilterSheet,
                            adType: petAdVM.adFilter.adType,
                            filterButtonAction: {
                                withAnimation {
                                    scrollView.scrollTo(Self.topId, anchor: .top)
                                }
                            }
                        )
                        .padding(.horizontal)
                    }
                        .frame(maxHeight: .infinity, alignment: .top)
                        .offset(y: contentOffset)
                )
                .scrollIndicators(.hidden)
                .edgesIgnoringSafeArea(.vertical)
            }
            .onChange(of: selectedAdType) { newValue in
                debounceTimer?.invalidate()
                debounceTimer = Timer.scheduledTimer(withTimeInterval: 0.4, repeats: false) { _ in
                    Task { @MainActor in
                        self.petAdVM.isLoading = true
                        do {
                            self.petAdVM.adFilter.adType = newValue
                            self.petAdVM.resetAds()
                            try await self.petAdVM.getAds()
                        } catch {
                            self.errorVM.setContent(error)
                            self.errorVM.showBanner()
                        }
                        self.petAdVM.isLoading = false
                    }
                }
            }
        }
        .fullScreenCover(isPresented: $isShowingCreateAdProcess) {
            NavigationView {
                AdProcessView()
            }
        }
    }
    
    @ViewBuilder
    private func TopListTitle() -> some View {
        Button {
            isShowingFilterSheet = true
        } label: {
            HStack {
                Text(selectedAdType.homeViewTitle)
                    .font(.poppinsSemiBold(size: 24))
                    .foregroundColor(Color.darkBrown)
                Spacer()
                
                Image.filter
            }
            .padding(.vertical, 20)
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func AddButton() -> some View {
        Button {
            isShowingCreateAdProcess.toggle()
        } label: {
            VStack(alignment: .leading, spacing: 5) {
                Text("You didn't find your pet?")
                    .font(.poppinsSemiBold(size: 16))
                    .padding(.top, 5)
                HStack {
                    Text("Add an ad")
                        .font(userVM.appLanguage == .polish ? .poppinsBold(size: 26) : .poppinsBold(size: 32))
                    Spacer()
                    Image.arrowRight
                }
            }
            .padding(24)
        }
        .foregroundColor(Color(.white))
        .background(
            LinearGradient.brown
        )
        .cornerRadius(20)
        .padding(.bottom, 100)
    }
}


struct HomeView_Previews: PreviewProvider {
    static var previews: some View {
        HomeView()
    }
}
