//
//  MaintenanceInfo.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 01/12/2023.
//

import SwiftUI


struct MaintenanceInfo: Decodable {
    let minimalIOSAppVersion: AppVersion
    let maintenanceInProgress: Bool
}

class AppVersion: Comparable, Decodable {
    let version: String
    
    required init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        self.version = try container.decode(String.self)
    }
    
    init(_ version: String) {
        self.version = version
    }
    
    static let currentVersion: AppVersion = AppVersion(UIApplication.appVersion)
    
    static func < (lhs: AppVersion, rhs: AppVersion) -> Bool {
        let components1 = lhs.version.split(separator: ".").compactMap { Int($0) }
        let components2 = rhs.version.split(separator: ".").compactMap { Int($0) }
        
        let maxLength = max(components1.count, components2.count)
        
        for i in 0..<maxLength {
            let v1 = i < components1.count ? components1[i] : 0
            let v2 = i < components2.count ? components2[i] : 0
            
            if v1 < v2 {
                return true
            } else if v1 > v2 {
                return false
            }
        }
        
        return false
    }
    
    static func == (lhs: AppVersion, rhs: AppVersion) -> Bool {
        return lhs.version == rhs.version
    }
    
    var description: String {
        return "App version: \(version)"
    }
}
