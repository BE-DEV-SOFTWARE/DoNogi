//
//  File.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 07/11/2023.
//

import Foundation


struct File: Codable, Identifiable {
    let id: UUID
    let name: String
    let mimeType: String
    let filename: String
    let disposalPictureUrl: String?
    let containerPictureUrl: String?
}
