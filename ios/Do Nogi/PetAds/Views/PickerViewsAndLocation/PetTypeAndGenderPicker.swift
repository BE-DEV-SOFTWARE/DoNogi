//
//  PetTypeAndGenderSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import AdaptiveSheet

struct PetTypeAndGenderPicker: View {
    @State private var isShowingPetTypeSelection = false
    @Binding var gender: Gender
    @Binding var pet: PetType?
    
    let viewSize: CGFloat = ScreenSize.isHeightLessThan670 ? 50 : 80
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Button{
                isShowingPetTypeSelection.toggle()
            } label: {
                HStack {
                    (pet?.icon ?? Image.dogIcon)
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: viewSize, height: viewSize)
                        .foregroundColor(.superDarkBrown)
                        .padding(EdgeInsets(top: 40, leading: 40, bottom: 50, trailing: 40))
                        .background(RoundedRectangle(cornerRadius: 25).fill(Color.creamOrange))
                        .overlay(
                            VStack {
                                Spacer()
                                HStack {
                                    Spacer()
                                    (gender.icon)
                                        .resizable()
                                        .aspectRatio(contentMode: .fit)
                                        .foregroundColor(.brownRed)
                                        .frame(width: 25, height: 16)
                                        .padding(12)
                                        .background(
                                            Circle()
                                                .fill(Color.lightCreamOrange)
                                        )
                                        .padding(12)
                                }
                            }
                        )
                }}    .buttonStyle(.plain)
        }
        .sheetOrAdaptive(isShowingPetTypeSelection: $isShowingPetTypeSelection, gender: $gender, pet: $pet)
    }
}

struct PetTypeAndGenderPicker_Previews: PreviewProvider {
    static var previews: some View {
        PetTypeAndGenderPicker(gender: .constant(Gender.female), pet: .constant(PetType.cat))
    }
}

private extension View {
    @ViewBuilder
    func sheetOrAdaptive(isShowingPetTypeSelection: Binding<Bool>, gender: Binding<Gender>, pet: Binding<PetType?>) -> some View {
        if #available(iOS 16.4, *) {
            self.sheet(isPresented: isShowingPetTypeSelection) {
                ChooseTypeOfPet(selectedGender: gender, selectedPetType: pet)
                    .presentationDetents([.height(UIScreen.main.bounds.height * (ScreenSize.isHeightLessThan670 ? 0.85 : 0.8))])
                    .presentationCornerRadius(20)
            }
        } else {
            self.adaptiveSheet(isPresented: isShowingPetTypeSelection) {
                ChooseTypeOfPet(selectedGender: gender, selectedPetType: pet)
            }
        }
    }
}
