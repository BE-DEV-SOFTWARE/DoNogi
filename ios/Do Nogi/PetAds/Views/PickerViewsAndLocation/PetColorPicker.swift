//
//  PetColorSelection.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 04/09/2023.
//

import SwiftUI
import AdaptiveSheet

struct PetColorPicker: View {
    @State private var isShowingColorSelection = false
    @Binding var colors: [PetColor]
    
    let viewSize: CGFloat = ScreenSize.isHeightLessThan670 ? 13 : 28
    
    var body: some View {
        Button {
            isShowingColorSelection.toggle()
        } label: {
            ColorPicker()
                .padding(.horizontal, 20)
                .padding(.vertical, 24)
                .frame(maxWidth: .infinity)
                .background(RoundedRectangle(cornerRadius: 25))
                .foregroundColor(.lightCreamOrange)
                .contentShape(RoundedRectangle(cornerRadius: 25))
        }
        .buttonStyle(.plain)
        .sheetOrAdaptive(isShowingColorSelection: $isShowingColorSelection, selectedPetColors: $colors)
    }
    
    @ViewBuilder
    private func ColorPicker() -> some View {
        HStack {
            if colors.isEmpty {
                Image.droplet
                    .resizable()
                    .frame(width: 24, height: 31)
                Text("Colors")
                    .font(.poppinsRegular(size: 16))
                    .foregroundColor(Color.regularGray)
                    .padding(.leading, 3)
            } else {
                HStack(spacing: 4) {
                    ForEach(colors.prefix(3), id: \.self) { color in
                        if color == .white {
                            Circle()
                                .stroke(Color.basicOrange, lineWidth: 2)
                                .background(Circle().fill(color.color))
                        } else {
                            Circle()
                                .fill(color.color)
                        }
                    }
                    .frame(width: 30, height: 30)
                    .padding(.horizontal, 1)
                    if colors.count > 3 {
                        Text("+\(colors.count - 3)")
                            .font(.poppinsRegular(size: 14))
                            .foregroundColor(Color.regularGray)
                    }
                }
            }
            Spacer()
            
            Image.chevronRight
                .foregroundColor(Color.regularGray)
                .font(.system(size: 24, weight: .medium))
        }
        .frame(height: viewSize)
    }
}

struct PetColorPicker_Previews: PreviewProvider {
    static var previews: some View {
        PetColorPicker(colors: .constant([]))
    }
}

private extension View {
    @ViewBuilder
    func sheetOrAdaptive(isShowingColorSelection: Binding<Bool>, selectedPetColors: Binding<[PetColor]>) -> some View {
        if #available(iOS 16.4, *) {
            self.sheet(isPresented: isShowingColorSelection) {
                SelectColorView(selectedColors: selectedPetColors)
                    .presentationDetents([.height(UIScreen.main.bounds.height * (ScreenSize.isHeightLessThan670 ? 0.55 : 0.4))])
                    .presentationCornerRadius(20)
            }
        } else {
            self.adaptiveSheet(isPresented: isShowingColorSelection) {
                SelectColorView(selectedColors: selectedPetColors)
            }
        }
    }
}
