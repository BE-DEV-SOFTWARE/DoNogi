//
//  PetTypePicker.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 09/06/2023.
//

import SwiftUI

struct PetTypePicker: View {
    @Binding var selectedPetType: PetType?
    var isUsedForFilter: Bool = false
    
    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: 2), spacing: 14) {
            ForEach(PetType.allCases, id: \.self) { petType in
                SelectPetTypeLabel(
                    selectedPetType: $selectedPetType,
                    petType: petType, isUsedForFilter: isUsedForFilter)
            }
        }
    }
}

#if DEBUG
struct PetListView_Previews: PreviewProvider {
    private struct ExampleView: View  {
        @State private var selectedPet: PetType? = .dog
        
        var body: some View {
            PetTypePicker(selectedPetType: $selectedPet)
        }
    }
    
    static var previews: some View {
        ExampleView()
    }
}
#endif
