//
//  TextFieldPlaceHolderColor.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 24/07/2023.
//

import SwiftUI

//For displaying the custom color placeholder text in our textfields
extension View {
    func placeholder<Content: View>(
        when shouldShow: Bool,
        alignment: Alignment = .leading,
        @ViewBuilder placeholder: () -> Content) -> some View {
            
            ZStack(alignment: alignment) {
                placeholder().opacity(shouldShow ? 1 : 0)
                self
            }
        }
}
