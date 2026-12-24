//
//  Constants.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 09/12/2023.
//

import Foundation
import CalendarKit
import MapKit


struct Constant {
    struct Time {
        public static let _2DaysInSeconds: Double = 172_800
        public static let _2MonthInSeconds: Double = 5_260_000
        public static let calendar = Calendar(identifier: .gregorian)
        public static var petAdActiveDateRange: CalendarKit.DateRange {
            let now = Date()
            let numberOfDays = 90
            let calendar = Constant.Time.calendar
            let startDate = calendar.date(byAdding: .day, value: -numberOfDays, to: now)!
            let endDate = now
            return CalendarKit.DateRange(startDate: startDate, endDate: endDate)
        }
    }
    
    struct PetAdProcess {
        public static let maxNumberOfPictures = 5
    }
    struct Links {
        public static let termsAndConditions = URL(string: "https://donogi.app/terms-and-conditions")!
        public static let privacyPolicy = URL(string: "https://donogi.app/privacy-policy")!
        //TODO: change for the real link
        public static let instagram = URL(string: "https://www.instagram.com/donogi.app")!
        public static let facebook = URL(string: "https://www.facebook.com/donogiapp")!
        public static let appStore = URL(string: "https://apps.apple.com/app/id6473840504")!
    }
}
