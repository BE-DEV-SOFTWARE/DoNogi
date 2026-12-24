//
//  NicknameField.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 10/08/2023.
//  Info: Not used for the moment in the project
//

import SwiftUI
import AuthNinja


struct NicknameField: View {
    @EnvironmentObject var userVM: UserViewModel
    @EnvironmentObject var errorVM: ErrorViewModel
    @Binding var nickname: String
    @State private var animate = false
    
    var body: some View {
        ZStack {
            TextField("Nickname", text: $nickname)
                .textFieldStyle(SolidTextFieldStyle(fontSize: 16, font: .poppinsRegular(size: 16), isOverlayed: false, paddingHorizontal: 24, paddingVertical: 14, cornerRadius: 100))
                .grayShadow(opacity: 0.3)
            GenerateButton(action: {
                //TODO: Generate a nickname from the backend or in local
                //                Task{
                //                    do {
                //
                //                        // nickname = try await UserService().generateNickname()
                //                    } catch {
                //                        errorVM.setContent(error)
                //                        errorVM.showBanner()
                //                    }
                //                }
            })
            .padding(.leading, 210)
        }
    }
}

#if DEBUG
struct NicknameField_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            NicknameField(nickname: .constant("SuperMan"))
        }
    }
}
#endif
