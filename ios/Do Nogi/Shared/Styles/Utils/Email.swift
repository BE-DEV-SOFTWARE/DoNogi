//
//  Email.swift
//  do-nogi
//
//  Created by Szymon Wnuk on 17/05/2023.
//

import SwiftUI

//MARK: Validation of email
class EmailValidationObject: ObservableObject {
    @Published var email = "" {
        didSet {
            if self.email.isEmpty {
                self.error = "Required"
                self.isValid = false
            }
            else if !self.email.isValidEmail(){
                self.error = "Wrong email format"
                self.isValid = false
            }
            else {
                self.error = ""
                self.isValid = true
            }
        }
    }
    @Published var error = ""
    @Published var isValid = false
}

//MARK: Extension with functions which defined conditions of each parameter.
extension String {
    
    func isValidEmail() -> Bool {
        let emailRegEx = "(?:[a-zA-Z0-9._+]+)(?:\\.[a-zA-Z0-9_+]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?"
        let emailValidation = NSPredicate(format:"SELF MATCHES[c] %@", emailRegEx)
        return emailValidation.evaluate(with: self)
    }
}
