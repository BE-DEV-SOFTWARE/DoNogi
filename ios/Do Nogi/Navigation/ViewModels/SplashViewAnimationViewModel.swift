//
//  SplashViewAnimationViewModel.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/11/2023.
//

import SwiftUI

class SplashViewAnimationViewModel: ObservableObject {
    //MARK: Constants
    private let timerInterval: TimeInterval = 0.1
    private let logoAppearsAfter: Float = 0.1
    private let dogPawsAppearsAfter: Float = 0.3
    private let dogAppearsAfter: Float = 0.6
    private let strokeAppearsAfter: Float = 1.2
    let pawsApprersEvery: Float = 0.4
    private let stayStillDuring: Float =  0.3
    private var allPawsAppearedAfter: Float {
        Float(PawPosition.bottom.numberOfPaws) * pawsApprersEvery + stayStillDuring
    }
    
    @Published private(set) var isAnimationFinished: Bool = false
    @Published private(set) var elapsedTime: Float = 0
    @Published private var timer: Timer?
    @Published private(set) var logoScaleFactor: CGFloat = 0.0
    @Published private(set) var pawsOffset: CGFloat = 15
    @Published private(set) var offsetForStrokeImage = CGSize(width: 10, height: -45)
    @Published private(set) var offsetForStrokeText = CGSize(width: 20, height: 15)
    @Published private(set) var strokeOpacity: CGFloat = 0
    @Published private(set) var dogSplashScreenOffset: CGFloat = 150
    
    @MainActor
    func startAnimation() {
        timer = Timer.scheduledTimer(withTimeInterval: timerInterval, repeats: true) { newTime in
            self.elapsedTime += 0.1
            self.animateSplashView(elapsedTime: self.elapsedTime)
        }
    }

    private func stopTimer() {
        timer?.invalidate()
        timer = nil
    }
    
    @MainActor
    func resetAnimation() {
        isAnimationFinished = false
        elapsedTime = 0
        logoScaleFactor = 0.0
        pawsOffset = 15
        offsetForStrokeImage = CGSize(width: 10, height: -45)
        offsetForStrokeText = CGSize(width: 15, height: 15)
        strokeOpacity = 0
        dogSplashScreenOffset = 150
    }
    
    private func animateSplashView(elapsedTime: Float) {
        if elapsedTime >= logoAppearsAfter {
            withAnimation(.interpolatingSpring(stiffness: 300, damping: 10)) {
                logoScaleFactor = 1
            }
        }
        if elapsedTime >= dogPawsAppearsAfter {
            withAnimation(.interpolatingSpring(stiffness: 150, damping: 18)) {
                pawsOffset = -40.5
            }
        }
        if elapsedTime >= dogAppearsAfter {
            withAnimation(.interpolatingSpring(stiffness: 150, damping: 18)) {
                dogSplashScreenOffset = -110
            }
        }
        if elapsedTime >= strokeAppearsAfter {
            withAnimation {
                strokeOpacity = 1
                offsetForStrokeImage = CGSize(width: 0, height: -60)
                offsetForStrokeText = CGSize(width: 0, height: 0)
            }
        }
        if elapsedTime >= allPawsAppearedAfter {
            self.isAnimationFinished = true
            stopTimer()
        }
    }
    
}
