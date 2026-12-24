//
//  TabItems.swift
//  do-nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//

import SwiftUI

struct TabItems: Identifiable {
    var id = UUID()
    var text: LocalizedStringKey
    var icon: String
    var tab: Tab
}

var tabItems = [
    TabItems(text: "Home", icon: "house-heart-regular", tab: .home),
    TabItems(text: "Notifications", icon: "bell-regular", tab: .notifications),
    TabItems(text: "Add", icon: "PlusButton", tab: .add),
    TabItems(text: "Messages", icon: "envelope-regular", tab: .messages),
    TabItems(text: "Profile", icon: "circle-user-regular", tab: .profile)
]

enum Tab: String, CaseIterable {
    case home
    case notifications
    case add
    case messages
    case profile
}
