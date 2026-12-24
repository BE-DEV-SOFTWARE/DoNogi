//
//  NetworkManager.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 06/09/2023.
//

import Foundation
import SwiftUI
import CalendarKit

enum HTTPMethod: String {
    case get = "GET"
    case post = "POST"
    case put = "PUT"
    case delete = "DELETE"
}

struct APIErrorMessage: Decodable {
    var statusCode: Int
    var message: String
    var error: String
}

enum APIError: Error {
    case errorCreatingURL
    case errorCreatingRequest
    case decodingError
}


class NetworkManager: NSObject, URLSessionTaskDelegate {
    
    static let shared = NetworkManager()
    
    //Force users of NetworkManager to use the shared instance
    private override init() {
            super.init()
    }
    
    private func addAuthorizationHeader(_ request: URLRequest) -> URLRequest {
        var authorizedRequest = request
        if let token = KeychainManager.shared.getToken() {
            authorizedRequest.setValue(token.toString(), forHTTPHeaderField: "Authorization")
        }
        return authorizedRequest
    }
    
    func urlSession(_ session: URLSession, task: URLSessionTask, willPerformHTTPRedirection response: HTTPURLResponse, newRequest request: URLRequest, completionHandler: @escaping (URLRequest?) -> Void) {
        var newRequest = addAuthorizationHeader(request)
        if let url = newRequest.url, var components = URLComponents(url: url, resolvingAgainstBaseURL: false) {
            components.scheme = EnvConfig.apiScheme
            newRequest.url = components.url
        }
        completionHandler(newRequest)
    }
    
    private func isResponseOK(statusCode:  Int) -> Bool {
        return (200...299).contains(statusCode)
    }
    
    private func createURL(endpoint: String, parameters: [URLQueryItem]? = []) -> URL? {
        var component = URLComponents()
        component.scheme = EnvConfig.apiScheme
        component.port = EnvConfig.port
        component.host = EnvConfig.baseURL
        component.path = "/api/v1/" + endpoint
        component.queryItems = parameters
        return component.url
    }
    
    
    private func handelHttpError(data: Data, response: URLResponse) throws {
        if let response = response as? HTTPURLResponse {
            let statusCode = response.statusCode
            guard !isResponseOK(statusCode: statusCode) else { return }
            do {
                let decoder = JSONDecoder()
                let apiErrorMessage = try decoder.decode(APIErrorMessage.self, from: data)
#if DEBUG
                print(apiErrorMessage)
#endif
            } catch {
                print("Decoding error message from API failed 😢")
                print("Response Data:", String(data: data, encoding: .utf8) ?? "Empty")
                print("Status Code:", statusCode)
                //TODO: handle decoding errors
            }
            if let status = HttpStatus(rawValue: statusCode) {
                throw NetworkError.httpStatus(status)
            } else {
                throw NetworkError.unknownHttpStatus(statusCode)
            }
        }
    }
    
    func createRequest(endpoint: String, method: HTTPMethod, parameters: [URLQueryItem]? = [], payload: Encodable? = nil, tokenString: String? = nil) throws -> URLRequest {
        guard let url = createURL(endpoint: endpoint, parameters: parameters) else { throw APIError.errorCreatingURL }
        var request = URLRequest(url: url)
        request.httpMethod = method.rawValue
        request.addValue("application/json", forHTTPHeaderField: "Content-Type")
        request.addValue("application/json", forHTTPHeaderField: "Accept")
        if let payload {
            let encoder = JSONEncoder()
            encoder.dateEncodingStrategy = .formatted(DateFormatter.isoFull)
            request.httpBody = try encoder.encode(payload)
        }
        request.cachePolicy = .reloadIgnoringLocalCacheData
        return request
    }
    
    func createDataRequest(endpoint: String) throws -> MultipartFormDataRequest {
        guard let url = createURL(endpoint: endpoint) else { throw APIError.errorCreatingURL }
        return MultipartFormDataRequest(url: url)
    }
    
    func fetchJSON<T:Decodable>(request: URLRequest, withoutAuth: Bool = false) async throws -> T {
        let sesssion = URLSession.authorizedSession
        let request = withoutAuth ? request : addAuthorizationHeader(request)
#if DEBUG
        request.debug()
#endif
        let (data, response) = try await sesssion.data(for: request)
        
        try handelHttpError(data: data, response: response)
        
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategyFormatters = [
            DateFormatter.standard,
            DateFormatter.isoFull,
            DateFormatter.yearMonthDay,
            DateFormatter.iso8601
            
        ]
        do {
            return try decoder.decode(T.self, from: data)
        } catch {
            // Print the detailed decoding error
            if let decodingError = error as? DecodingError {
                switch decodingError {
                case .dataCorrupted(let context):
                    print("Data corrupted:", context.debugDescription)
                    
                case .keyNotFound(let key, let context):
                    print("Key not found:", key.stringValue)
                    print("Debug description:", context.debugDescription)
                    
                case .typeMismatch(let type, let context):
                    print("Type mismatch:", type)
                    print("Debug description:", context.debugDescription)
                    
                case .valueNotFound(let type, let context):
                    print("Value not found for type:", type)
                    print("Debug description:", context.debugDescription)
                    
                @unknown default:
                    print("Unknown decoding error")
                }
            } else {
                print("Decoding error:", error.localizedDescription)
            }
            
            throw error
        }
    }
    
    func fetch(request: URLRequest) async throws {
        let sesssion = URLSession.authorizedSession
        let request = addAuthorizationHeader(request)
#if DEBUG
        request.debug()
#endif
        let (data, response) = try await sesssion.data(for: request)
        
        try handelHttpError(data: data, response: response)
    }
    
    func fetchData(request: URLRequest) async throws -> Data {
        let sesssion = URLSession.authorizedSession
        let request = addAuthorizationHeader(request)
        
        let (data, response) = try await sesssion.data(for: request)
        
        try handelHttpError(data: data, response: response)
        
        return data
    }
    
}

fileprivate extension URLSession {
    static let authorizedSession = URLSession(configuration: .default, delegate: NetworkManager.shared, delegateQueue: OperationQueue.main)
}

fileprivate extension URLRequest {
    func debug() {
        print("\(self.httpMethod!) \(self.url!)")
        print("Headers:")
        print(self.allHTTPHeaderFields ?? "No headers")
        print("Body:")
        if let httpBody = self.httpBody {
            print(String(data: httpBody, encoding: .ascii)!)
        } else {
            print("No body :(")
        }
        
    }
}
