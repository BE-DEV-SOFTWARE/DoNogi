//
//  EnvConfig.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 31/08/2023.
//
import Foundation

enum EnvConfig: String {
    
    // MARK: - Configurations
    
    case debug
    case staging
    case production
    
    // MARK: - Current Configuration
    
    static let current: EnvConfig = {
        guard let rawValue = Bundle.main.infoDictionary?["EnvConfig"] as? String else {
            fatalError("No environment configuration Found")
        }
        guard let envConfig = EnvConfig(rawValue: rawValue.lowercased()) else {
            fatalError("Invalid Environment configuration")
        }
        return envConfig
    }()
    
    static var baseURL: String {
        switch EnvConfig.current {
        case .debug:
            return "localhost"
        case .staging:
            return "sea-lion-app-9ffy4.ondigitalocean.app"
        case .production:
            //TODO: Change for production
            return "sea-lion-app-9ffy4.ondigitalocean.app"
        }
    }
    
    static var googleAdMobNative: String {
        switch EnvConfig.current {
        case .debug:
            return "ca-app-pub-3940256099942544/3986624511"
        case .staging, .production:
            return "ca-app-pub-6535047102964657/7988236462"
        }
    }
    
    static var googleAdMobVideo: String {
        switch EnvConfig.current {
        case .debug:
            return "ca-app-pub-3940256099942544/4411468910"
        case .staging, .production:
            return "ca-app-pub-6535047102964657/6890397318"
        }
    }
    
    static var googleAdMobAppKey: String {
        switch EnvConfig.current{
        case .debug:
            return  "ca-app-pub-3940256099942544/4411468910"
        case .staging, .production:
            return "ca-app-pub-6535047102964657~5013725396"
        }
    }
    
    static var apiScheme: String {
        switch EnvConfig.current {
        case .debug:
            return "http"
        case .staging, .production:
            return "https"
        }
    }
    
    static var port: Int? {
        switch EnvConfig.current {
        case .debug:
            return 3000
        case .staging, .production:
            return nil
        }
    }
}
