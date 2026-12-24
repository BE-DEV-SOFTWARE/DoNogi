//
//  DescriptionValidation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 22/02/2024.
//

import SwiftUI

struct DescriptionValidation: View {
    var text = ""
    
    var body: some View {
        let characterCount = text.count
        let isOverLimit = characterCount > 1000
        
        return HStack {
            Text("\(characterCount) / 1000")
                .font(.poppinsMedium(size: 14))
                .foregroundStyle(isOverLimit ? .red : .semiGray)
        }
    }
}

#Preview {
    DescriptionValidation()
}
