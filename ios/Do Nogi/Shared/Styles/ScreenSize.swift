//
//  ScreenSize.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 06/11/2023.


import SwiftUI

struct ScreenSize {
    static var isHeightLessThan670: Bool {
        return UIScreen.main.bounds.height <= 670
    }
}
