//
//  SplashScreenView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/08/2023.
//

import SwiftUI
import UIKit

struct SplashScreenView: View {
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var animationVM: SplashViewAnimationViewModel
    @EnvironmentObject var networkConnection: NetworkConnection

    @State private var showMaintenanceView = false
    @State private var showNewVersionView = false
    
    var body: some View {
        ZStack {
            BackgroundGradient()
            
            VStack {
                Image.doNogiLogo
                    .offset(y: -60)
                    .scaleEffect(animationVM.logoScaleFactor)
                    .overlay(
                        Image.pawsSplashScreen
                            .offset(y: animationVM.pawsOffset)
                            .mask(Rectangle().fill(Color.red).frame(height: 80).offset(y: -55))
                    )
                    .background(
                        Image.dogSplashScreen
                            .offset(y: animationVM.dogSplashScreenOffset)
                            .mask(Rectangle().frame(height: 300).offset(y: -145))
                    )
                    .background(
                        Image.dogSplashStroke
                            .offset(animationVM.offsetForStrokeImage)
                            .opacity(animationVM.strokeOpacity)
                    )
                Text("App to help you\nfind your pets")
                    .font(.poppinsSemiBold(size: 20))
                    .multilineTextAlignment(.center)
                    .textCase(.uppercase)
                    .foregroundColor(.darkBrown)
                    .background(
                        (userVM.appLanguage == .polish ? Image.splashscreenTextStrokePL : Image.splashscreenTextStroke)
                            .offset(animationVM.offsetForStrokeText)
                    )
                    .opacity(animationVM.strokeOpacity)
                    .offset(y: -30)

            }
            .frame(maxHeight: .infinity, alignment: .center)
            .background(
               Paws()
            )
        }
        .edgesIgnoringSafeArea([.top, .bottom])
        .task {
            //Check the app version and maintenance status
            do {
                let maintenanceInfo = try await MaintenanceInfoService().getMaintenanceInfo()
                showMaintenanceView = maintenanceInfo.maintenanceInProgress
                showNewVersionView = AppVersion.currentVersion < maintenanceInfo.minimalIOSAppVersion
            } catch {
                //Do nothing in case of error
            }
            if animationVM.isAnimationFinished {
                animationVM.resetAnimation()
            }
            await restoreSessionAndAnimate()
        }
        .fullScreenCover(isPresented: $showMaintenanceView) {
            MaintenanceView()
        }
        .fullScreenCover(isPresented: $showNewVersionView) {
            NewVersionView()
        }
        .onChange(of: networkConnection.connection) { isConnected in
            if isConnected {
                Task { await restoreSessionAndAnimate() }
            }
        }
    }
    
    //MARK: Auth function
    private func restoreSessionAndAnimate() async {
        guard networkConnection.connection else { return }
        await userVM.restoreSession()
        animationVM.startAnimation()
    }
    
    //MARK: ViewBuilders
    
    @ViewBuilder
    private func BackgroundGradient() -> some View {
        LinearGradient(
            stops: [
                SwiftUI.Gradient.Stop(color: Color(red: 0.8, green: 0.48, blue: 0).opacity(0.8), location: 0.2),
                SwiftUI.Gradient.Stop(color: Color(red: 0.89, green: 0.8, blue: 0.3).opacity(0.4), location: 0.99),
            ],
            startPoint: UnitPoint(x: 0.3, y: 1),
            endPoint: UnitPoint(x: 0.27, y: 0.23)
        )
    }
    
    @ViewBuilder
    private func Paws() -> some View {
        Group {
            ForEach(0..<PawPosition.top.numberOfPaws, id: \.self) {
                PawImage(index: $0, pawPosition: .top)
            }
            ForEach(0..<PawPosition.bottom.numberOfPaws, id: \.self) {
                PawImage(index: $0, pawPosition: .bottom)
            }
        }
    }
}

#if DEBUG
struct SplashScreenView_Previews: PreviewProvider {
    static var previews: some View {
        SplashScreenView()
            .environmentObject(UserViewModel())
    }
}
#endif
