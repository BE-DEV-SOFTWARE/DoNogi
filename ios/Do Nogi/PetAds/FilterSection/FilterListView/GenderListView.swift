//
//  GenderListView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI

struct GenderListView: View {
    @Binding var selectedGender: Gender?
    
    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: 1)) {
            ForEach(Gender.allCases, id: \.self) { gender in
                SelectGenderLabel(selectedGender: $selectedGender, gender: gender)
            } 
        }
    }
}

#if DEBUG
struct GenderListView_Previews: PreviewProvider {
    private struct ExampleView: View  {
        @State private var selectedGender: Gender?
        
        var body: some View {
            GenderListView(selectedGender: $selectedGender)
        }
    }
    
    static var previews: some View {
        ExampleView()
    }
}
#endif
