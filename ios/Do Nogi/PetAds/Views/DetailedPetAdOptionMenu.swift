//
//  AdSettingsView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 18/10/2023.
//

import SwiftUI

fileprivate struct SettingRowView: View {
    let image: Image
    let title: LocalizedStringKey
    let action: () -> Void
    var displayTheDivider = true
    var width: CGFloat = 17.5
    var height: CGFloat = 20.0
    var color: Color = .black
    
    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading) {
                HStack(spacing: 12) {
                    image
                        .resizable()
                        .frame(width: width, height: height)
                        .aspectRatio(contentMode: .fit)
                        .foregroundStyle(color)
                    Text(title)
                        .foregroundStyle(Color.regularGray)
                        .font(.poppinsRegular(size: 16))
                        .multilineTextAlignment(.leading)
                }
                .padding(.vertical, 12)
                .padding(.leading)
                
                if displayTheDivider {
                    Rectangle().fill(Color.regularCream).frame(height: 1)
                }
            }
            .buttonStyle(.plain)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .buttonStyle(.plain)
    }
}

struct DetailedPetAdOptionMenu: View {
    @EnvironmentObject private var userVM: UserViewModel
    @Binding var petAdGotDeleted: Bool
    @Binding var isShowingFoundConfirmView: Bool
    @Binding var isShowingDeleteConfirmation: Bool
    var isPetAdAuthor: Bool
    var petAd: Ad
    
    var body: some View {
        VStack(alignment: .leading) {
            if isPetAdAuthor {
                //Option not available for the moment
                //                SettingRowView(image: .shareTheAd, title: "Share", action: {})
                SettingRowView(image: .markAsFoundAd, title: "Mark as found", action: {
                    isShowingFoundConfirmView.toggle()
                }, height: 12.2 )
                SettingRowView(image: .deleteAd, title: "Delete", action: {
                    isShowingDeleteConfirmation = true
                }, displayTheDivider: false)
            } else {
                EmptyView()
                //Options not available for the moment
//                SettingRowView(image: .shareTheAd, title: "Share", action: {} )
//                SettingRowView(image: .reportTheAd, title: "Report", action: {}, displayTheDivider: false)
            }
        }
        .frame(width: 200, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 20)
                .fill(.white)
                .overlay(
                    RoundedRectangle(cornerRadius: 20).stroke(lineWidth: 1).fill(Color.regularCream)
                )
        )
    }
}

struct ChatOptionMenu: View {
    @Binding var showBlockUserAlert: Bool

    var body: some View {
        VStack(alignment: .leading) {
                //Options not available for the moment //Update// Report was removed for now and block added
                SettingRowView(
                    image: .blockUser,
                    title: "Block",
                    action: {
                        showBlockUserAlert = true
                    },
                    displayTheDivider: false,
                    width: 20,
                    height: 20,
                    color: .red
                )
        }
        .frame(width: 280, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 20)
                .fill(Color.white)
                .overlay(
                    RoundedRectangle(cornerRadius: 20).stroke(lineWidth: 1).fill(Color.regularCream)
                )
        )
    }
}

#Preview {
    Group {
        VStack {
            DetailedPetAdOptionMenu(
                petAdGotDeleted: .constant(false),
                isShowingFoundConfirmView: .constant(false),
                isShowingDeleteConfirmation: .constant(false),
                isPetAdAuthor: true,
                petAd: Ad.defaultData[0]
            )
            ChatOptionMenu(showBlockUserAlert: .constant(false))
            
            SettingRowView(image: .setting, title: "Setting") {
                //
            }
        }
    }
}
