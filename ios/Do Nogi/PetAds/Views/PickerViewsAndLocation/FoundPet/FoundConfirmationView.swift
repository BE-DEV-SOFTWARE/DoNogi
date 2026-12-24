//
//  FoundConfirmationView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 27/11/2023.
//

import SwiftUI
import AdaptiveSheet


struct FoundConfirmationView: View {
    @EnvironmentObject var errorVM: ErrorViewModel
    @EnvironmentObject private var userVM: UserViewModel
    @Environment(\.adaptiveDismiss) private var dismiss
    @State private var isLoading = false
    @State private var isShowingConfirmation = false
    var petAd: Ad
    @Binding var petGotFound: Bool
    
    var body: some View {
        VStack(spacing: 24) {
            Text("We are happy that you got your pet back!")
                .font(.poppinsBold(size: 24))
                .multilineTextAlignment(.center)
            
            Image.reunitedDogOwner
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(maxWidth: ScreenSize.isHeightLessThan670 ? 220 : .infinity)
                .padding(.horizontal, 29.5)
            
            Text("Please archive your ad **only** when your pet is **safely back in your home** because your will not be able to interact with it anymore.")
                .font(.poppinsRegular(size: 16))
                .foregroundStyle(Color.regularGray)
                .multilineTextAlignment(.center)
            
            VStack(spacing: 16) {
                Button {
                    isShowingConfirmation = true
                } label: {
                    Text("Mark as found")
                }
                .disabled(isLoading)
                .buttonStyle(Primary(loading: isLoading))
                .shadow(color: isLoading ? .gray.opacity(0.7) : .regularBrown.opacity(0.7), radius: 6)
                
                Button {
                    dismiss()
                } label: {
                    Text("Cancel")
                }
                .buttonStyle(Primary(isGradient: false, mainColor: Color.disabledGray))
                .shadow(color: .gray.opacity(0.7), radius: 6)
            }
        }
        .padding(.horizontal, 24)
        .adaptiveSheet(isPresented: $isShowingConfirmation, onDismiss: {
            if petGotFound {
                dismiss()
            }
        }) {
            AreYouSureItFoundView(petGotFound: $petGotFound, petAd: petAd)
        }
    }
}

#if DEBUG
fileprivate struct ExampleView: View {
    @State var isSheetIsPresented: Bool = true
    var body: some View  {
        VStack {
            Button {
                isSheetIsPresented.toggle()
            } label: {
                Text("Present Sheet")
            }
            .buttonStyle(.bordered)
        }
        .adaptiveSheet(isPresented: $isSheetIsPresented) {
            FoundConfirmationView(petAd: Ad.defaultData[0], petGotFound: .constant(false))
        }
    }
}

// MARK: - Previews
struct FoundConfirmationView_Previews: PreviewProvider {
    static var previews: some View {
        ExampleView()
            .previewDisplayName("iPhone 13")
            .previewDevice("iPhone 13")
        ExampleView()
            .previewDisplayName("iPhone SE")
            .previewDevice("iPhone SE (3rd generation)")
    }
}
#endif
