//
//  ErrorBanner.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 14/09/2023.
//

import SwiftUI

struct ErrorBannerData {
    var description: LocalizedStringKey = "An error occured - Please try again later"
    var type: BannerType = .error
    var disappearAfter: Double?
    var dismissable: Bool = true
}

enum BannerType {
    case info
    case warning
    case error
    
    var color: Color {
        switch self {
        case .info:
            return Color.blue
        case .warning:
            return Color.yellow
        case .error:
            return Color.red
        }
    }
}

struct ErrorBanner: ViewModifier {
    @State private var displayBanner: Bool = false
    @StateObject var model: ErrorViewModel
    
    var data: ErrorBannerData {
        model.data
    }
    var show: Bool {
        model.show
    }
    
    
    func body(content: Content) -> some View {
        ZStack {
            content
            ZStack(alignment: .top) {
                if displayBanner {
                    HStack {
                        Spacer()
                        Text(data.description)
                            .font(
                                Font.system(size: 18)
                            )
                            .multilineTextAlignment(.leading)
                            .fixedSize(horizontal: false, vertical: true)
                            .foregroundColor(Color.white)
                        Spacer()
                    }
                    .padding(.horizontal, 10)
                    .padding(.bottom)
                    .background(data.type.color)
                    .transition(
                        .move(edge: .top)
                        .combined(with: .opacity)
                    )
                    //If this line is removed the animation does not work when banner appears
                    .animation(.easeInOut)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
            .onTapGesture {
                guard data.dismissable else { return }
                model.hideBanner()
            }
        }
        .onChange(of: show, perform: { newValue in
            withAnimation(.easeInOut) {
                self.displayBanner = newValue
                if displayBanner {
                    guard let disappearAfter = data.disappearAfter else { return }
                    DispatchQueue.main.asyncAfter(deadline: .now() + disappearAfter) {
                        model.hideBanner()
                    }
                }
            }
        })
    }
}

extension View {
    func banner(model: ErrorViewModel) -> some View {
        self.modifier(ErrorBanner(model: model))
    }
}

struct ErrorBannerPreview: View {
    @StateObject var errorVM = ErrorViewModel()
    @State private var showErrorBanner = true
    
    var body: some View {
        VStack {
            Button("Show Error Banner") {
                errorVM.showBanner()
            }.buttonStyle(.plain)
            Text(errorVM.show ? "True" : "False")
        }
        .banner(model: errorVM)
    }
}

struct ErrorBannerPreview_Previews: PreviewProvider {
    static var previews: some View {
        ErrorBannerPreview()
            .previewDisplayName("iPhone SE")
            .previewDevice("iPhone SE (3rd generation)")
        ErrorBannerPreview()
            .previewDisplayName("iPhone 13")
            .previewDevice("iPhone 13")
    }
}
