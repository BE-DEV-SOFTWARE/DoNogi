//
//  YourAdIsSubmitted.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 10/12/2023.
//

import SwiftUI

struct YourAdIsSubmitted: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var isLoading: Bool
    
    var body: some View {
        VStack {
            Text("Your ad is submitted!")
                .font(.poppinsBold(size: 24))
                .padding(.bottom)
            Text("Your ad is currently under moderation, it will be online as soon as possible")
                .font(.poppinsRegular(size: 16))
                .foregroundColor(.regularGray)
            
            Image.submittedAdSheet
                .resizable()
                .aspectRatio(contentMode: .fit)
                .padding(.vertical)
            
            Button("Got it!") {
                dismiss()
            }
            .disabled(isLoading)
            .buttonStyle(Primary(loading: isLoading, isGradient: true))
            .shadow(color: .darkBrown.opacity(0.2), radius: 10.5, x: 3, y: 3)
            .padding(.bottom, 24)
        }
        .padding(.horizontal)
    }
}

#Preview {
    YourAdIsSubmitted(isLoading: .constant(false))
}
