//
//  PetSizeListView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 15/06/2023.
//

import SwiftUI

struct PetSizeListView: View {
    @Binding var selectedPetSize: PetSize?
    
    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: 1)) {
            ForEach(PetSize.allCases, id: \.self) { size in
                SelectPetSizeLabel(selectedPetSize: $selectedPetSize, size: size)
            }
        }
    }
}

#if DEBUG
struct PetSizeListView_Previews: PreviewProvider {
    private struct ExampleView: View  {
        @State private var selectedPetSize: PetSize?
        
        var body: some View {
            PetSizeListView(selectedPetSize: $selectedPetSize)
        }
    }
    
    static var previews: some View {
        ExampleView()
    }
}
#endif
