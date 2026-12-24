//
//  AddMoreInfoView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 16/05/2023.
//

import SwiftUI

struct AddMoreInfoView: View {
    @Binding var description: String
    var size: CGFloat = 200
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            ZStack {
                if description.isEmpty {
                    VStack {
                        HStack {
                            Text("Type here...")
                                .foregroundColor(.black.opacity(0.6))
                                .font(.poppinsRegular(size: 16))
                                .padding(.top, 2)
                            Spacer()
                        }
                        Spacer()
                    }
                    .padding([.top, .leading], 4)
                }
                VStack {
                    HStack {
                        if #available(iOS 16.0, *) {
                            TextEditor(text: $description)
                                .scrollContentBackground(.hidden)
                            Spacer()
                        } else {
                            TextEditor(text: $description)
                            Spacer()
                        }
                    }
                    .padding(.horizontal)
                    .padding(.top)
                    
                    HStack {
                        Spacer()
                        DescriptionValidation(text: description)
                    }
                    .padding(.trailing)
                    .padding(.bottom, 4)
                    .offset(y: -2)
                }
                .background(
                    Rectangle()
                        .fill(Color.white)
                        .cornerRadius(25, corners: [.allCorners])
                )
            }
            .frame(height: size)
            .frame(maxWidth: .infinity)
        }
        .padding(.horizontal, 8)
    }
}

struct AddMoreInfoView_Previews: PreviewProvider {
    @State static var adCreate = AdCreate()
    static var previews: some View {
        let step: AdProcessStep = .moreInformation
        NavigationView{
            AdvertisementLayout(
                navTitle: "Add an ad",
                title: "",
                subtitle: step.subtitle,
                content: {
                    AddMoreInfoView(description: $adCreate.description)
                },
                continueButton: {
                    Button("Continue") {
                        print("I'm a happy preview 🚀")
                    }
                    .buttonStyle(Primary(isGradient: true))
                },
                selectedDotIndex: 1,
                numberOfSteps: 5
            )
        }
    }
}
