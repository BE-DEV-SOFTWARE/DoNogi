//
//  PetBreedListView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 21/09/2023.
//

import SwiftUI

struct PetBreedListView: View {
    @Environment(\.dismiss) private var dismiss
    @Binding var selectedBreed: Breed
    var selectedPetType: PetType
    
    @State private var searchText = ""
    @State private var scrollOffset: CGFloat = 0
    @State private var isShowingBackground = false
    
    private var filteredBreeds: [Breed] {
        Breed.getBreeds(of: selectedPetType).filter {
            let breedDisplayName = String(describing: $0.displayName)
            return searchText.isEmpty || breedDisplayName.localizedCaseInsensitiveContains(searchText)
        }
    }
    
    var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 16) {
                ForEach(filteredBreeds, id: \.self) {
                    BreedCell(breed: $0)
                }
                Spacer()
            }
            .padding(.top, 66)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(BackgroundGradient())
            .background(
                OffsetTrackerForScrollView(
                    scrollOffset: $scrollOffset,
                    isShowingBackground: $isShowingBackground
                )
            )
            .padding()
        }
        .overlay(
            BackButtonAndSearchField()
        )
    }
    
    @ViewBuilder
    private func BreedCell(breed: Breed) -> some View {
        let isSelected = selectedBreed == breed
        Button {
            selectedBreed = breed
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                dismiss()
            }
        } label: {
            HStack(spacing: 20) {
                CircleSelection(isSelected: isSelected)
                
                Text(breed.displayName)
                    .multilineTextAlignment(.leading)
                    .font(.poppinsRegular(size: 18))
                    .padding(.vertical, 10)
                    .foregroundColor(.regularGray)
                Spacer()
                Image(breed.breedImage)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: 76, height: 114)
            }
            .padding()
            .buttonStyle(.plain)
            .background(
                RoundedRectangle(cornerRadius: 25)
                    .fill(Color.lightCreamOrange)
            )
            .overlay(
                Group {
                    if isSelected {
                        RoundedRectangle(cornerRadius: 25)
                            .stroke(LinearGradient.lightBrown, lineWidth: 3)
                    }
                }
            )
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func BackButtonAndSearchField() -> some View {
        VStack {
            HStack(spacing: 10) {
                Button {
                    dismiss()
                } label: {
                    Image.chevronDown
                        .font(.system(size: 26, weight: .regular))
                        .padding()
                        .background(Circle().fill(Color.white))
                        .foregroundColor(.regularGray)
                }     .buttonStyle(.plain)
                
                HStack(spacing: 8) {
                    Image.magnifyingglass
                        .foregroundColor(.mediumBrown)
                    
                    TextField("", text: $searchText)
                        .multilineTextAlignment(.leading)
                        .placeholder(when: searchText.isEmpty) {
                            Text("Search...").foregroundColor(.mediumBrown)
                                .font(Font.custom("Poppins", size: 16))
                        }
                }
                .foregroundColor(.mediumBrown)
                .padding(14)
                .background(Capsule().fill(Color.white))
            }
            .padding(.horizontal)
            .padding(.bottom)
            .background(Color.bananaYellow.opacity(isShowingBackground ? 0.2 : 0))
            .background(.ultraThinMaterial.opacity(isShowingBackground ? 1 : 0))
            Spacer()
        }
    }
}

#if DEBUG
fileprivate struct ExampleView: View {
    @State private var selectedBreed: Breed = .noBreed
    let petType: PetType
    var body: some View {
        NavigationView {
            PetBreedListView(
                selectedBreed: $selectedBreed,
                selectedPetType: petType
            )
        }
    }
}

struct PetBreedListView_Previews: PreviewProvider {
    static var previews: some View {
        ExampleView(petType: .cat)
            .previewDisplayName("Cat breeds")
        ExampleView(petType: .dog)
            .previewDisplayName("Dog breeds")
    }
}
#endif
