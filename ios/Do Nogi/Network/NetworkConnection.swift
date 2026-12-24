//
//  NetworkConnection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 14/11/2023.
//

import SwiftUI
import Network

class NetworkConnection: ObservableObject {
    @Published var connection: Bool = true
      
    private let monitor = NWPathMonitor()
    private let queue = DispatchQueue(label: "NetworkMonitor")
    
    init() {
        startNetworkMonitoring()
    }
    
    private func startNetworkMonitoring() {
        monitor.pathUpdateHandler = { [weak self] path in
            DispatchQueue.main.async {
                self?.connection = path.status == .satisfied
            }
        }
        monitor.start(queue: queue)
    }
}
