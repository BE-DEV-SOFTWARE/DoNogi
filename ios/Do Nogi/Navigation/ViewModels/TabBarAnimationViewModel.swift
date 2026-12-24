//
//  TabBarAnimationViewModel.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 20/11/2023.
//

import SwiftUI

class TabBarAnimationViewModel: ObservableObject {
    
    //Timing constants
    
    private let dogHeadDisappearAfter: Double = 0
    private let dogPawsDisappearAfter: Double = 0.1
    private var dogPawsAppearAfter: Double { dogPawsDisappearAfter + disappearDuration }
    private var dogHeadAppearAfter: Double { dogPawsAppearAfter + appearDuration / 2 }
    
    private let disappearDuration: Double = 0.2
    private let appearDuration: Double = 0.5
    
    @Published private(set) var dogHeadOffset: CGFloat = -20
    @Published private(set) var dogHeadOpacity: Double = 1
    @Published private(set) var dogPawsOffset: CGFloat = 1
    @Published private(set) var dogPawsOpacity: Double = 1
    @Published private(set) var pressedButtonPosition: CGPoint?
    
    private var disappearAnimation: Animation {
        .interpolatingSpring(duration: disappearDuration, bounce: 0.25, initialVelocity: 0.5)
    }
    
    private var appearAnimation: Animation {
        .interpolatingSpring(duration: appearDuration, bounce: 0.25, initialVelocity: 0.5)
    }
    
    @Published var currentTab: Tab = .home
    
    var dogSpriteView: some View {
        ZStack {
            Image.dogHead
                .resizable()
                .frame(width: 44, height: 44)
                .position(x: pressedButtonPosition?.x ?? 0)
                .offset(y: dogHeadOffset)
                .opacity(dogHeadOpacity)
                .mask {
                    Rectangle()
                        .frame(height: 44)
                        .position(x: pressedButtonPosition?.x ?? 0)
                        .offset(y: -20)
                }
            Image.dogPaws
                .position(x: pressedButtonPosition?.x ?? 0)
                .offset(y: dogPawsOffset)
                .opacity(dogPawsOpacity)
                .mask {
                    Rectangle()
                        .frame(height: 44)
                        .position(x: pressedButtonPosition?.x ?? 0)
                        .offset(y: -16)
                }
        }
    }
    
    @MainActor
    func resetCurrentTabPosition(geometry: GeometryProxy) {
        pressedButtonPosition = computeTabPosition(tab: currentTab, geometry: geometry)
    }
    
    @MainActor
    private func computeTabPosition(tab: Tab, geometry: GeometryProxy) -> CGPoint {
        let buttonFrame = geometry.frame(in: .local)
        let buttonWidth = buttonFrame.width / CGFloat(5)
        let buttonX = buttonFrame.minX + tab.positionInNavbar * buttonWidth + buttonWidth / 2.2
        let buttonY = buttonFrame.maxY - (buttonFrame.height * 0.1)
        return CGPoint(x: buttonX, y: buttonY)
    }
    
    @MainActor
    func animateTabTransition(to targetTab: Tab, geometry: GeometryProxy) {
        guard currentTab != targetTab else { return }
        
        let tabPosition = computeTabPosition(tab: targetTab, geometry: geometry)
        
        UIScrollView.appearance().isScrollEnabled = true
        
        currentTab = targetTab
        
        hideDogHeadAndPaws()
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            self.pressedButtonPosition?.x = tabPosition.x
        }
        
        showDogHeadAndPaws()
    }
    
    @MainActor
    private func showDogHeadAndPaws() {
        withAnimation(appearAnimation.delay(dogPawsAppearAfter)) {
            dogPawsOpacity = 1
            dogPawsOffset = 1
        }
        withAnimation(appearAnimation.delay(dogHeadAppearAfter)) {
            dogHeadOpacity = 1
            dogHeadOffset = -20
        }
    }
    
    @MainActor
    private func hideDogHeadAndPaws() {
        withAnimation(disappearAnimation.delay(dogHeadDisappearAfter)) {
            dogHeadOffset = 36
            dogHeadOpacity = 0
        }
        withAnimation(disappearAnimation.delay(dogPawsDisappearAfter)) {
            dogPawsOffset = 40
            dogPawsOpacity = 0
        }
    }
}
