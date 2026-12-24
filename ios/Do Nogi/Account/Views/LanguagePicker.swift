//
//  LanguagePicker.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 15/05/2023.
//

import SwiftUI

struct LanguagePicker: View {
    @EnvironmentObject var userVM: UserViewModel
    @Environment(\.adaptiveDismiss) private var dismiss
    @Binding var selectedLanguage: Language
    

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Change language")
                .font(.poppinsSemiBold(size: 28))
                .padding(.bottom)

            ForEach(Language.allCases, id: \.self) { language in
                Button {
                    selectedLanguage = language
                    print("Selected: \(selectedLanguage)")
                    Task {
                        try? await userVM.updateCurrentUserLanguage( selectedLanguage)
                        dismiss()
                    }
                } label: {
                    LanguageLabel(language: language)
                        .accessibilityIdentifier("\(language)")
                }
                .buttonStyle(LanguageButtonStyle(isSelected: selectedLanguage == language))
                .buttonStyle(.plain)
            }
            .frame(maxWidth: .infinity, alignment: .center)
        }
        .padding()
    }

    @ViewBuilder
    private func LanguageLabel(language: Language) -> some View {
        HStack {
            Spacer()
            language.image
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 32, height: 32)
                .clipShape(Circle())
            Text(language.name)
            Spacer()
        }
        .font(.poppinsRegular(size: 20))
        .padding(25)
        .frame(maxWidth: .infinity, alignment: .leading)
        .cornerRadius(12)
        .tint(.regularGray)
    }
}

fileprivate struct LanguageButtonStyle: ButtonStyle {
    var isSelected: Bool

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(isSelected ? Color.mediumGray : Color.white)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .stroke(Color.mediumGray, lineWidth: 2)
                    )
            )
            .foregroundColor(isSelected ? .white : .regularGray)
    }
}

struct LanguagePicker_Previews: PreviewProvider {
    static var previews: some View {
        LanguagePicker(selectedLanguage: .constant(Language.polish))
    }
}
