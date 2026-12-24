//
//  PrivacySettingsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 18/05/2023.
//

import SwiftUI
import AdaptiveSheet

struct PrivacySettingsView: View {
    @Environment(\.dismiss) private var dismiss
    
    @State private var isShowingDeleteView = false
    //Not available at the moment
//    @State private var isNotificationsTurnedOn = false
//    @State private var isEmailTurnedOn = false
    
    var body: some View {
        AuthenticatedView(role: .user, inviteViewType: .fromSettings) { currentUser in
            CustomToolbar(
                navTitle: "Privacy Settings",
                backAction: {
                    dismiss()
                }
            ) {
                    VStack(alignment: .center) {
                        VStack(spacing: 16) {
                            //Not available at the moment
                            //                        Group {
                            //                            HStack {
                            //                                Text("Push notifications")
                            //                                Spacer()
                            //                                CustomSwitch(isOn: isNotificationsTurnedOn)
                            //                            }
                            //                            HStack {
                            //                                Text("Email")
                            //                                Spacer()
                            //                                CustomSwitch(isOn: isEmailTurnedOn)
                            //                            }
                            //                        }
                            //                        .font(.poppinsRegular(fontSize: 20))
                            //                        .foregroundColor(Color.regularGray)
                            //                        .frame(maxWidth: .infinity, alignment: .leading)
                            //                        .padding()
                            //                        .background(RoundedRectangle(cornerRadius: 15).fill(Color.lightCreamOrange)
                            //                            .regularShadow(radius: 10)
                            
                            //                        )
                            Text("More settings are coming soon 🐾")
                            Spacer()
                            
                            Button("Delete my account") {
                                isShowingDeleteView.toggle()
                            }
                            .buttonStyle(
                                ShadowButton(
                                    shadowColor: .red.opacity(0.5),
                                    radius: 10,
                                    moveByX: 0,
                                    moveByY: 0
                                )
                            )
                        }
                        .padding(.top)
                    }
                    .padding()
                    .navigationBarBackButtonHidden(true)
                    .adaptiveSheet(isPresented: $isShowingDeleteView) {
                        DeleteAccountView()
                    }
                
                .toolbarBackground(.white, for: .navigationBar)
            }  .background {
                BackgroundGradient()
            }
            
        }
        
    }
}

#Preview {
    CustomToolbar(
        navTitle: "Privacy settings",
        backAction: {
        }
    ) {
        Text("dd")
    }
    .background {
        BackgroundGradient()
    }
}
