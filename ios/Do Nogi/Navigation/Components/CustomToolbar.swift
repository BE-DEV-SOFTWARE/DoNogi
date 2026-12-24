//
//  CustomToolbar.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 24/05/2023.
//

import SwiftUI

struct CustomToolbar<Content: View>: View {
    @Environment(\.dismiss) private var dismiss
    var navTitle: LocalizedStringKey
    var backAction: (() -> Void)?
    var closeAction: (() -> Void)?
    var isCircled: Bool = true
    var circleColor: Color = .white
    var color: Color = .regularGray
    var fontSize: CGFloat = 24
    var content: () -> Content?
   
    
    var body: some View {
            VStack {
                HStack {
                    if let backAction {
                            // Display back button
                            Button {
                                backAction()
                            } label: {
                                CircleLabel(isCircled: true, color: .regularGray, circleColor: .white, icon: .chevronLeft, fontWeight: .medium)
                            }
                            .buttonStyle(.plain)
                        } else {
                            Color.clear
                                .frame(width: 50, height: 50)
                        }
                    Spacer()
                    // Display the title
                    Text(navTitle)
                        .font(.poppinsExtraBold(size: fontSize))
                        .foregroundStyle(LinearGradient.lightBrown)
                    Spacer()
                    if let closeAction {
                            // Display the close button
                            Button {
                                closeAction()
                            } label: {
                                CircleLabel(isCircled: isCircled, color: .regularGray, icon: .xmark, fontWeight: .semibold)
                            }
                            .buttonStyle(.plain)
                        } else {
                        Color.clear
                            .frame(width: 50, height: 50)
                    }
                }
                .offset(y: UIScreen.main.bounds.midY * -0.03)
                .padding(.vertical, 10)
                .padding(.horizontal, 16)
                Spacer()
                content()
                Spacer()
            }
            .navigationBarBackButtonHidden()
            .navigationBarTitleDisplayMode(.inline)
            .toolbar(.hidden, for: .navigationBar)
        }
}

struct DetailedCustomToolbar <Content: View>: View {
    @Environment(\.dismiss) private var dismiss
    var backAction: (() -> Void)?
    var moreAction: (() -> Void)?
    var isCircled: Bool = true
    var isMoreActionDisplayed: Bool = false
    var content: () -> Content?
 
    
    var body: some View {
        ZStack(alignment: .top) {
            content()
                .ignoresSafeArea()
            HStack {
                Button{
                    if let backAction = backAction {
                        backAction()}
                } label: {
                    UltraThinCircleLabel(isCircled: true, color: .white, circleColor: .black.opacity(0.45), icon: .chevronLeft, fontWeight: .medium)
                }      .buttonStyle(.plain)
                Spacer()
                if isMoreActionDisplayed {
                    Button {
                        if let moreAction = moreAction {
                            moreAction()}
                    } label: {
                        UltraThinCircleLabel(isCircled: isCircled, color: .white, circleColor: .black.opacity(0.45), icon: Image(systemName: "ellipsis"), fontWeight: .medium)
                    }
                    .buttonStyle(.plain)}
                else {
                    Color.clear
                        .frame(width: 50, height: 50)
                }}
            .offset(y: UIScreen.main.bounds.midY * -0.05)
            .padding(.horizontal, 16)
        }
            .navigationBarBackButtonHidden()
            .navigationBarTitleDisplayMode(.inline)
            .toolbar(.hidden, for: .navigationBar)
        }}


struct CustomToolbar_Previews: PreviewProvider {
    static var previews: some View {
        NavigationView {
            CustomToolbar(navTitle: "Title title", backAction: {
                print("back")
            }, closeAction: {
                print("close")
            }, isCircled: true, color: .bananaYellow, fontSize: 26) {
                VStack {
                    Text("Text")
                        .padding(90)
                        .background(Color.orange)
                    Text("Text")
                        .padding(90)
                        .background(Color.orange)
                    NavigationLink("Link", destination: { PrivacySettingsView() })
                }
            }
        }
        .environmentObject(UserViewModel())
    }
}
