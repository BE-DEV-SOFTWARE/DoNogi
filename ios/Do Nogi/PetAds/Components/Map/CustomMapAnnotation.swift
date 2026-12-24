//
//  CustomMapAnnotation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 01/12/2023.
//

import SwiftUI
import CoreLocation

struct CustomMapAnnotation: View {
    var coordinate: CLLocationCoordinate2D
    
    var body: some View {
        VStack {
            Image(systemName: "mappin")
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 26, height: 26)
                .foregroundColor(.red)
        }
    }
}
