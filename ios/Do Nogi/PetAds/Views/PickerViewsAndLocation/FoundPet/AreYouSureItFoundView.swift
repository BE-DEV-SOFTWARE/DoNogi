//
//  AreYouSureThatItFound.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 20/02/2024.
//

import SwiftUI


struct AreYouSureItFoundView: View {
    @Environment(\.adaptiveDismiss) private var dismiss
    @EnvironmentObject var errorVM: ErrorViewModel
    @EnvironmentObject private var userVM: UserViewModel
    @Binding var petGotFound: Bool
    @State private var isLoading = false
    var petAd: Ad
    
    var body: some View {
        VStack(spacing: 24) {
            Text("Are you sure that you want to mark this pet as found?")
                .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 20 : 22))
            
            Text("This action is definitive and you will not be able to recover this ad.")
                .font(.poppinsRegular(size: ScreenSize.isHeightLessThan670 ? 14 : 15))
            
            VStack(spacing: 16) {
                Button {
                    isLoading = true
                    Task {
                        do {
                            _ = try await AdService().markPetAsFound(adId: petAd.id)
                            petGotFound = true
                        }
                        catch {
                            errorVM.setContent(error)
                            errorVM.showBanner()
                        }
                        isLoading = false
                        dismiss()
                    }
                } label: {
                    Text("Yes, mark as found")
                }
                .disabled(isLoading)
                .buttonStyle(Primary(loading: isLoading))
                .shadow(color: isLoading ? .gray.opacity(0.7) : .regularBrown.opacity(0.7), radius: 6)
                Button {
                    dismiss()
                } label: {
                    Text("No, cancel")
                }
                .buttonStyle(Primary(isGradient: false, mainColor: Color.disabledGray))
            }
        }
        .multilineTextAlignment(.center)
        .frame(maxWidth: .infinity)
        .padding(.horizontal, 24)
    }
}


#Preview {
    AreYouSureItFoundView(petGotFound: .constant(true), petAd: Ad.defaultData[1])
}
