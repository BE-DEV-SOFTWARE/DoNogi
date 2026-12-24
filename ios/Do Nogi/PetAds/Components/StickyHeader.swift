//
//  StickyHeader.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 23/11/2023.
//

import SwiftUI
import DynamicScaler

struct StickyHeader: View {
    @Binding var isShowingFilterSheet: Bool
    var adType: AdType?
    var filterButtonAction: (() -> Void)?
    var body: some View {

        HStack{
            Button{
                filterButtonAction?()
            }label: {
                Image.doNogiLogoV2
                    .frame(width: 100, height: 62)
            }.buttonStyle(.plain)
             
            Spacer()
           
            Button {
                isShowingFilterSheet.toggle()
            } label: {
                HStack(spacing: 16) {
                    if let adType {
                        Text(adType.title)
                            .foregroundStyle(Color.basicBrown)
                            .font(.poppinsBold(size: 20))
                    }
                    Image.filter
                        .frame(width: 40, height: 35)
                }
            }
            .buttonStyle(.plain)
        }
        .padding(.bottom, 20)
        .frame(height: 130, alignment: .bottom)

        
    }
}

#Preview {
    StickyHeader(
        isShowingFilterSheet: .constant(true),
        adType:.foundAPet,
        filterButtonAction: {}
    )
    .background(Color.yellow)
}
