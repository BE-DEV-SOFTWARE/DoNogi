//
//  PetSizeSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import AdaptiveSheet

struct PetSizePicker: View {
    @Binding var size: PetSize?
    @State private var isShowingPetSizeSelection = false
    let viewSize: CGFloat = ScreenSize.isHeightLessThan670 ? 13 : 28

    var body: some View {
        Button {
            isShowingPetSizeSelection.toggle()
        } label: {
            HStack {
                Text("")
                    .padding(10)
                    .background(Circle().fill(Color.gray.opacity(0.9)))
                Text(size?.title ?? "Size")
                    .font(.poppinsRegular(size: 16))
                    .foregroundColor(Color.regularGray)
                    .padding(.leading, 4)
                Spacer()
                
                Image.chevronRight
                    .foregroundColor(.regularGray)
                    .font(.system(size: 24, weight: .medium))
            }
            .frame(maxWidth: .infinity)
            .frame(height: viewSize)
            .padding(.horizontal, 20)
            .padding(.vertical, 24)
            .background(RoundedRectangle(cornerRadius: 25))
            .foregroundColor(.lightCreamOrange)
        }
        .buttonStyle(.plain)
        .adaptiveSheet(isPresented: $isShowingPetSizeSelection) {
            ChooseSizeOfPet(selectedSize: $size)
        }
    }
}

struct PetSizePicker_Previews: PreviewProvider {
    static var previews: some View {
        PetSizePicker(size: .constant(PetSize.small))
    }
}
