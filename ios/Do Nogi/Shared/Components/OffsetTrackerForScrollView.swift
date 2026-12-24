//
//  OffsetTrackerForScrollView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 03/10/2023.
//

import SwiftUI

struct OffsetTrackerForScrollView: View {
    @Binding var scrollOffset: CGFloat
    @Binding var isShowingBackground: Bool
    
    var body: some View {
        GeometryReader { contentGeometry in
            let safeAreaTop = UIApplication.shared.windows.first?.safeAreaInsets.top ?? 0
            Color.clear.onAppear {
                scrollOffset = contentGeometry.frame(in: .global).minY - safeAreaTop
            }
            .onChange(of: contentGeometry.frame(in: .global).minY) { newOffset in
                scrollOffset = newOffset - safeAreaTop
                withAnimation {
                    isShowingBackground = scrollOffset <= 5
                }
            }
        }
    }
}
