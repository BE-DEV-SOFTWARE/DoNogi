//
//  AdProcessStep.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 11/06/2023.
//

import SwiftUI

enum AdProcessStep: Int, Comparable, CaseIterable {
    static func < (lhs: Self, rhs: Self) -> Bool {
        lhs.rawValue < rhs.rawValue
    }
    
    case adTypeSelection
    case photoSelection
    case petIDCard
    case dateSelection
    case moreInformation
//    case loginOptionSelection
    case confirmAdView
    
    var isLastStep: Bool  { self.rawValue == Self.numberOfSteps - 1 }
    var isFirstStep: Bool  { self.rawValue == 0 }
    static var numberOfSteps: Int { Self.allCases.count }
    
    func nextStep() -> Self {
        guard self.rawValue < Self.numberOfSteps else { return self }
        return Self(rawValue: self.rawValue + 1)!
    }
    
    func previousStep() -> Self {
        guard self.rawValue > 0 else { return self }
        return Self(rawValue: self.rawValue - 1)!
    }
    
    var title: LocalizedStringKey? {
        switch self {
        case .adTypeSelection:
            return "Create your ad"
        case .petIDCard:
            return "Pet profile"
        case .photoSelection:
            return "Add photos"
        case .dateSelection:
            return "Add date"
        case .moreInformation:
            return "Add details"
        case .confirmAdView:
            return "Confirm your ad"
        }
    }
    
    var subtitle: LocalizedStringKey? {
        switch self {
        case .adTypeSelection:
            return nil
        case .petIDCard:
            return "Add information about your pet."
        case .photoSelection:
            return "Add up to 5 pictures to increase the chances of finding your pet!"
        case .dateSelection:
            return "When did you see your pet for the last time?"
        case .moreInformation:
            return "The more information, the greater the chance that someone may recognize your missing pet."
        case .confirmAdView:
            return nil
        }
    }
}
