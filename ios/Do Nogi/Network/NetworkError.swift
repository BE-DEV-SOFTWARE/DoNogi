//
//  NetworkError.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 27/09/2023.
//

import SwiftUI

enum NetworkError: Error, LocalizedError {
    case noInternet
    case httpStatus(HttpStatus)
    case unknownHttpStatus(Int)
    case unknown(Error)
    
    private var devDescription: String {
        switch self {
            case .noInternet:
                return "No Internet"
                
            case .httpStatus(let code):
                return "HTTP status code: \(code)"
                
            case .unknown(let error):
                return "Error: \(error)"
            
            case .unknownHttpStatus(let code):
                return "Unknown HTTP status code: \(code)"
        }
    }
    
    private var userFriendlyDescription: String {
        switch self {
            case .noInternet:
                return "Please check your internet connection"
            case .httpStatus, .unknown, .unknownHttpStatus:
                return "Something went wrong, please give our team a little moment and try again later!"
        }
    }
    
    public var errorDescription: String? {
        let description = EnvConfig.current == EnvConfig.production ? userFriendlyDescription : devDescription
        return NSLocalizedString(description, comment: "")
    }
}
