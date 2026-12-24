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
    var detail: String
}

enum APIError: Error {
    case errorCreatingURL
    case errorCreatingRequest
    case decodingError
}


extension Notification.Name {
    static let sessionExpired = Notification.Name("sessionExpired")
}

/// Requests that fail at the same time wait for the same refresh
private actor TokenRefresher {
    static let shared = TokenRefresher()
    private var currentRefresh: Task<Void, Error>?
    
    func refresh(usedToken: Token) async throws {
        // Another request already refreshed the token
        if let token = KeychainManager.shared.getToken(), token.token != usedToken.token { return }
        if let currentRefresh { return try await currentRefresh.value }
        let task = Task {
            let response = try await AuthService().refresh(refreshBody: RefreshBody(refreshToken: usedToken.refreshToken))
            _ = KeychainManager.shared.saveToken(token: Token(from: response))
        }
        currentRefresh = task
        defer { currentRefresh = nil }
        try await task.value
    }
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
    
    private func send(_ request: URLRequest) async throws -> Data {
#if DEBUG
        request.debug()
#endif
        let (data, response) = try await URLSession.authorizedSession.data(for: request)
        try handelHttpError(data: data, response: response)
        return data
    }
    
    /// Sends a request with the token of the user if there is one, and refreshes it when it expired
    private func sendWithAuth(_ request: URLRequest) async throws -> Data {
        guard let token = KeychainManager.shared.getToken() else { return try await send(request) }
        do {
            return try await send(addAuthorizationHeader(request))
        } catch NetworkError.httpStatus(.http401Unauthorized) {
            do {
                try await TokenRefresher.shared.refresh(usedToken: token)
            } catch NetworkError.httpStatus(.http401Unauthorized), NetworkError.httpStatus(.http403Forbidden) {
                // The session is over: continue without an account
                _ = KeychainManager.shared.deleteToken()
                NotificationCenter.default.post(name: .sessionExpired, object: nil)
            }
            return try await send(addAuthorizationHeader(request))
        }
    }
    
    func fetchJSON<T:Decodable>(request: URLRequest, withoutAuth: Bool = false) async throws -> T {
        let data = try await withoutAuth ? send(request) : sendWithAuth(request)
        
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
    
    func fetch(request: URLRequest, withoutAuth: Bool = false) async throws {
        _ = try await withoutAuth ? send(request) : sendWithAuth(request)
    }
    
    func fetchData(request: URLRequest) async throws -> Data {
        try await sendWithAuth(request)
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
            print(String(data: httpBody, encoding: .utf8) ?? "\(httpBody.count) bytes")
        } else {
            print("No body :(")
        }
        
    }
}
