//
//  NavigationLink.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 24/05/2023.
//

import SwiftUI

struct CustomNavigationLink<Destination>: View where Destination: View {
    let destination: () -> Destination
    
    var body: some View {
        NavigationLink(
            destination: destination(),
            label: {
                EmptyView()
            }
        )
        .opacity(0)
    }
}

struct NavigationLink_Previews: PreviewProvider {
    static var previews: some View {
        CustomNavigationLink {
            AccountView()
        }

    }
}
