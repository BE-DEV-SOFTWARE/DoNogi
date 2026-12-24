//
//  NicknameView.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 07/08/2023.
//

import SwiftUI

struct NicknameView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var nickname = ""
    
    var body: some View {
        AdvertisementLayout(
            navTitle: "Your nickname",
            subtitle: "To keep your privacy, choose a nickname.",
            content: ContentView,
            continueButton: ContinueButton,
            backAction: { dismiss() },
            color: .regularGray
        )
    }

    @ViewBuilder
    private func ContentView() -> some View {
        ZStack {
            VStack {
                Spacer()
                Image.dogImage
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .padding()
                Spacer()
            }
            VStack {
//                NicknameField(generateNickname: .constant("Nickname"))
//                    .padding(.top)
                Spacer()
            }
        }
    }
    
    @ViewBuilder
    private func ContinueButton() -> some View {
        Button("Continue") {}
            .buttonStyle(Primary(isGradient: true))
    }
}
    
struct NicknameView_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            NicknameView()
        }
    }
}
