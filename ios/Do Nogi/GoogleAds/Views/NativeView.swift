//
//  NativeView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 28/11/2023.
//

//import SwiftUI
//import AdmobSwiftUI
//
//
//
//struct AdCard: View {
//    var isNotification: Bool = true
//    @StateObject var nativeVM: NativeAdViewModel = NativeAdViewModel(
//        adUnitID: EnvConfig.googleAdMobNative,
//        requestInterval: 120
//    )
//    var body: some View {
//        ZStack {
//            VStack {
//                NativeAdView(nativeViewModel: nativeVM, style: .card)
//            }
//            .frame(height: isNotification ? 350 : 450)
//            .background(.white)
//            .cornerRadius(12, corners: .allCorners)
//          
//        }
//        .onAppear {
//            nativeVM.refreshAd()
//        }
//    }
//}
//
//#Preview {
//    AdCard(isNotification: false)
//        .padding()
//}
