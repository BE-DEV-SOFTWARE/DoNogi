//
//  EmailTextField.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 24/10/2023.
//

import SwiftUI
import AuthNinja

struct EmailField: View {
    @Binding var email: String
    
    var body: some View {
        VStack {
            EmailTextfield(
                email: $email,
                emailText: "Your email",
                promtColor: .regularGray.opacity(0.5)
            )
        }
    }
}

struct EmailTextField_Previews: PreviewProvider {
    static var previews: some View {
        ZStack {
            Color.gray.opacity(0.2)
            EmailField(email: .constant("textEmail@gmail.com"))
        }
    }
}
