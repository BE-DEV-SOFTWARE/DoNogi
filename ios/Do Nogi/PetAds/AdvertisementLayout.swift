//
//  AdvertisementView.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 16/05/2023.
//

import SwiftUI

struct AdvertisementLayout<Content: View, ContinueButton: View>: View  {
    var navTitle: LocalizedStringKey
    var title: LocalizedStringKey?
    var subtitle: LocalizedStringKey?
    var content: () -> Content
    var continueButton: (() -> ContinueButton)? = nil
    var selectedDotIndex: Int?
    var numberOfSteps: Int?
    var backAction: (() -> Void)?
    var closeAction: (() -> Void)?
    var toolBarBackgroundColor: Color?
    var isCircled: Bool = true
    var color: Color = .regularGray
    var background: AnyView?
    var isScrollable: Bool = false
    
    var body: some View {
        GeometryReader { geometry in
            if isScrollable {
                ScrollView(showsIndicators: false) {
                    AdLayoutView(geometry: geometry)
                }
            } else {
                AdLayoutView(geometry: geometry)
            }
        }
        .toolbarBackground(.hidden, for: .navigationBar)
        .navigationBarTitleDisplayMode(.inline)
        .background(background ?? AnyView(BackgroundGradient()))
        .navigationBarBackButtonHidden(true)
        .toolbarBackground(.hidden, for: .navigationBar)
        .toolbarBackground(toolBarBackgroundColor ?? .white, for: .navigationBar)
        .toolbarBackground(toolBarBackgroundColor != nil ? .visible : .hidden, for: .navigationBar)
    }
    
    @ViewBuilder
    private func AdLayoutView(geometry: GeometryProxy) -> some View {
        CustomToolbar(
            navTitle: navTitle,
            backAction: backAction,
            closeAction: closeAction,
            isCircled: isCircled,
            color: color
        ) {
            VStack(alignment: .leading, spacing: 10) {
                if let title = title {
                    Text(title)
                        .font(.poppinsBold(size: 24))
                        .fontWeight(.bold)
                }
                if let subtitle = subtitle {
                    Text(subtitle)
                        .font(.poppinsRegular(size: 18))
                        .foregroundColor(.regularGray)
                        .padding(.bottom, 4)
                        .fixedSize(horizontal: false, vertical: true)
                }
                content()
                
                Spacer()
                
                if let selectedDotIndex, let numberOfSteps {
                    PageIndexCircles(
                        selectedDotIndex: selectedDotIndex,
                        numberOfDots: numberOfSteps
                    )
                    .padding([.top, .bottom], 8)
                }
                if let continueButton {
                    continueButton()
                        .padding(.bottom)
                }
            }
            .padding(.horizontal)
        }
        .frame(minHeight: geometry.size.height)
    }
}

struct AdvertisementLayout_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            AdvertisementLayout(
                navTitle: "Add an ad",
                title: "What are you looking for?",
                subtitle: "Click on the cards to change informations about pet.",
                content: { Text("Content") },
                continueButton: {
                    Button("Continue") {
                        print("A new step upcomming :)")
                    }
                    .buttonStyle(Primary(isGradient: true))
                }, 
                backAction: {},
                closeAction: {}
            )
        }
    }
}
