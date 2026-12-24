//
//  Password.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 17/05/2023.
//

import SwiftUI

//MARK: Validation of password
class PasswordValidationObject: ObservableObject {
    @Published var value = "" {
        didSet {
            self.isValidPassword()
        }
    }
    @Published var error = ""
    @Published var isValid = false
    
    private func isValidPassword() {
        guard !self.value.isEmpty else {
            self.error = "Required"
            return
        }
        
        if self.value.count < 8 {
            self.error = "Must be at least 8 characters"
            self.isValid = false
        } else {
            self.error = ""
            self.isValid = true
        }
    }
}

//MARK: Extension with functions which defined conditions of each parameter.
extension String {
    
    func isPasswordCorrect() -> Bool {
        return self.count >= 8
    }
}


