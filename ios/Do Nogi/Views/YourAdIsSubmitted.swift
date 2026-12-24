//
//  YourAddIsSubmitted.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/10/2023.
//

import SwiftUI

struct YourAdIsSubmitted: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var isDismissed: Bool
    
    var body: some View {
        VStack {
            Text("Your ad is submitted!")
                .font(.poppinsBold(fontSize: 24))
                .padding(.bottom)
            Text("Your ad is currently under moderation, it will be online under ").font(.poppinsRegular(fontSize: 16)).foregroundColor(.regularGray) +  Text("12 hours").font(.poppinsBold(fontSize: 16)).foregroundColor(.regularOrange)
            
            Image.submittedAdSheet
                .resizable()
                .aspectRatio(contentMode: .fit)
                .padding(.vertical)
            
            Button {
                isDismissed.toggle()
                dismiss()
            } label: {
                Text("Got it!")
            }
            .buttonStyle(Primary(isGradient: true))
            .shadow(color: .darkBrown.opacity(0.2), radius: 10.5, x: 3, y: 3)
            .padding(.bottom, 24)
        }
        .padding(.horizontal)
    }
}

struct YourAdIsSubmitted_Previews: PreviewProvider {
    static var previews: some View {
        YourAdIsSubmitted(isDismissed: .constant(false))
    }
}
