//
//  NewVersionView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 25/09/2023.
//

import SwiftUI

struct NewVersionView: View {
    var inSheet: Bool = false
    
    private var isScreenHeightLessThan670: Bool {
        return UIScreen.main.bounds.height <= 670
    }
    
    private var backgroundImage: Image {
        if isScreenHeightLessThan670 {
            return .newVersionImageIphoneSE
        } else {
            return .newVersionImageIphone14
        }
    }
    
    var body: some View {
        ZStack {
            BackgroundImage()
            VStack {
                Spacer()
                Texts()
                Buttons()
            }
            .padding(.horizontal)
        }
    }
    
    @ViewBuilder
    private func BackgroundImage() -> some View {
        backgroundImage
            .resizable()
            .edgesIgnoringSafeArea(.all)
    }
    
    @ViewBuilder
    private func Texts() -> some View {
        VStack(spacing: 8) {
            VStack(spacing: -10) {
                Text("New version")
                    .font(.poppinsBold(size: isScreenHeightLessThan670 ? 38 : 44))
                    .foregroundColor(.midBrown)
                Text("is available!")
                    .font(.poppinsBold(size: isScreenHeightLessThan670 ? 36 : 42))
                    .foregroundColor(.midBrown)
            }
            Text("Please update the app to have better \nexperience while using it.")
                .font(.poppinsRegular(size: 16))
                .multilineTextAlignment(.center)
                .foregroundColor(.regularGray)
                .padding(.bottom, inSheet ? 16 : 24)
        }
    }
    
    @ViewBuilder
    private func Buttons() -> some View {
        VStack(spacing: 16)  {
            if inSheet {
                Button {} label: {
                    Text("Maybe later")
                        .font(.poppinsSemiBold(size: 20))
                        .foregroundStyle(LinearGradient.lightBrown)
                }
                .buttonStyle(Primary())
            }
            
            Button {} label: {
                Text("Update app")
                    .font(.poppinsSemiBold(size: 20))
                    .foregroundColor(.white)
            }
            .padding(.bottom)
            .buttonStyle(Primary(isGradient: true))
        }
    }
}

#Preview("FullScreen") {
    NewVersionView()
}

#Preview("In sheet") {
    //TODO: Sheet button "Maybe later" is not the right design
    PreviewWithPresentedAsSheetFunction()
}


fileprivate struct PreviewWithPresentedAsSheetFunction: View {
    @State private var showSheet = false
    
    var body: some View {
        Button("Show new version sheet") {
            showSheet.toggle()
        }
        .sheet(isPresented: $showSheet) {
            NewVersionView(inSheet: true)
        }
    }
}
