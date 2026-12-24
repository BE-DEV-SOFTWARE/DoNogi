//
//  PasswordField.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 18/05/2023.
//

import SwiftUI
import AuthNinja

struct PasswordTextField: View {
    @Binding var password: String
    @State private var isSecured: Bool = true
    
    var body: some View {
        PasswordField(
            password: $password,
            imageColor: .regularGray,
            passwordText: "Password",
            promtColor: .regularGray.opacity(0.5)
        ) .buttonStyle(.plain)
    }
}

struct PasswordTextField_Previews: PreviewProvider {
    static var previews: some View {
        PasswordTextField(password: .constant("MockPassword"))
    }
}
