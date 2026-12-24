//
//  PetCharacteristicRows.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 23/11/2023.
//

import SwiftUI
import UIKit


struct PetCharacteristic: Identifiable, Equatable, Hashable {
    let id = UUID()
    let title: LocalizedStringKey
    var icon: Image
    var color: Color? = nil
    var isGradient: Bool = false
    let value: Any
    
    static func == (lhs: PetCharacteristic, rhs: PetCharacteristic) -> Bool {
        return lhs.id == rhs.id
    }
    
    func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}

struct PetCharacteristicRows: View {
    @State private var petCharacteristics: [PetCharacteristic] = []
    @State private var totalHeight = CGFloat.zero
    var petAd: Ad
    
    var body: some View {
        VStack {
            GeometryReader { geometry in
                self.generateContent(in: geometry)
            }
        }
        .onAppear {
            self.petCharacteristics = self.calculatePetCharacteristics()
        }
        .frame(height: totalHeight)
    }
    
    private func generateContent(in g: GeometryProxy) -> some View {
        var width = CGFloat.zero
        var height = CGFloat.zero
        
        return ZStack(alignment: .topLeading) {
            ForEach(self.petCharacteristics, id: \.self) { petCharacteristic in
                self.item(for: petCharacteristic)
                    .padding([.horizontal, .vertical], 4)
                    .alignmentGuide(.leading, computeValue: { d in
                        if (abs(width - d.width) > g.size.width)
                        {
                            width = 0
                            height -= d.height
                        }
                        let result = width
                        if petCharacteristic == self.petCharacteristics.last! {
                            width = 0
                        } else {
                            width -= d.width
                        }
                        return result
                    })
                    .alignmentGuide(.top, computeValue: {d in
                        let result = height
                        if petCharacteristic == self.petCharacteristics.last! {
                            height = 0
                        }
                        return result
                    })
            }
        }
        .background(viewHeightReader($totalHeight))
    }
    
    private func calculatePetCharacteristics() -> [PetCharacteristic] {
        var characteristics: [PetCharacteristic] = [
            PetCharacteristic(title: petAd.petType.title, icon: petAd.petType.icon, isGradient: true, value: petAd.petType),
            PetCharacteristic(title: petAd.gender.title, icon: petAd.gender.icon, value: petAd.gender),
            PetCharacteristic(title: petAd.petSize.title, icon: petAd.petSize.icon, value: petAd.petSize)
        ]
        if petAd.breed != .noBreed {
            let breedCharacteristic = PetCharacteristic(title: petAd.breed.displayName, icon: Image.paw, isGradient: true, value: petAd.breed)
            characteristics.append(breedCharacteristic)
        }
        for color in petAd.colors {
            let colorCharacteristic = PetCharacteristic(title: color.title, icon: Image.dot, color: color.color, value: color)
            characteristics.append(colorCharacteristic)
        }
        return characteristics
    }
    
    private func item(for characteristic: PetCharacteristic) -> some View {
        HStack {
            characteristic.icon
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 15, height: 15)
                .foregroundStyle(
                    characteristic.isGradient ? LinearGradient.lightBrown : characteristic.color == nil ? LinearGradient(color: .black) : LinearGradient(color: characteristic.color!)
                )
            Text(characteristic.title)
                .font(.poppinsRegular(size: 16))
                .foregroundColor(.semiGray)
                .fixedSize(horizontal: true, vertical: false)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .background(RoundedRectangle(cornerRadius: 25).fill(Color.white)
            .grayShadow(opacity: 0.3)
        )
    }
    
    private func viewHeightReader(_ binding: Binding<CGFloat>) -> some View {
        return GeometryReader { geometry -> Color in
            let rect = geometry.frame(in: .local)
            DispatchQueue.main.async {
                binding.wrappedValue = rect.size.height
            }
            return .clear
        }
    }
}

struct PetCharacteristicView : View {
    var body: some View {
        VStack {
            PetCharacteristicRows(petAd: Ad.defaultData[0])
            Divider()
            PetCharacteristicRows(petAd: Ad(id: UUID(), gender: .unknown, petType: .cat, petSize: .big, pictures: [""], breed: .catAmericanShorthair, colors: [.black, .blue, .gray, .green, .orange, .green, .orange, .blue, .blue, .red, .white, .pink, .orange, .blue], coordinates: Coordinates(lat: 0, lng: 0), date: Date(), description: "", adType: .foundAPet, createdAt: Date()))
        }
    }
}


#Preview {
    PetCharacteristicView()
}
