//
//  Font.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 15/05/2023.
//

import SwiftUI

extension Font {
    //TODO: In the future to favorise accessibility it would be good to ajust the different views
    // with scallable fonts -> fixed = false
    // For the moment by default all the font are not scalling dynamically
    // to make the project easier to manager
    static func poppinsBold(size: CGFloat = 20, fixed: Bool = true) -> Font {
        customFont("Poppins-Bold", size: size, fixed: fixed)
    }
    static func poppinsExtraBold(size: CGFloat = 20, fixed: Bool = true) -> Font {
        customFont("Poppins-ExtraBold", size: size, fixed: fixed)
    }
    static func poppinsMedium(size: CGFloat = 20, fixed: Bool = true) -> Font {
        customFont("Poppins-Medium", size: size, fixed: fixed)
    }
    static func poppinsRegular(size: CGFloat = 20, fixed: Bool = true) -> Font {
        customFont("Poppins-Regular", size: size, fixed: fixed)
    }
    static func poppinsSemiBold(size: CGFloat = 20, fixed: Bool = true) -> Font {
        customFont("Poppins-SemiBold", size: size, fixed: fixed)
    }
    private static func customFont(_ fontName: String, size: CGFloat, fixed: Bool) -> Font {
        fixed ? Font.custom(fontName, fixedSize: size) : Font.custom(fontName, size: size)
    }
 }
