//
//  MaintenanceInfoService.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 01/12/2023.
//

import Foundation

struct MaintenanceInfoService {
    func getMaintenanceInfo() async throws ->  MaintenanceInfo {
        var request = URLRequest(url: URL(string: "https://donogi-api.ams3.digitaloceanspaces.com/test-maintenance.json")!)
        request.cachePolicy = .reloadIgnoringLocalCacheData
        return try await NetworkManager.shared.fetchJSON(request: request, withoutAuth: true)
    }
}
