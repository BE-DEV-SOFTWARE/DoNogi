//
//  DonationView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 12/10/2023.
//

import SwiftUI

struct DonationView: View {
    @Environment(\.dismiss) private var dismiss
    
    @State private var donationAmount: String = "20 zl"
    @State private var donationOptions = ["5 zł", "10 zł", "20 zł"]
    @State private var isKeyboardPresented = false
    @State private var dogPawsOpacity: CGFloat = 1
    
    var body: some View {
        CustomToolbar(navTitle: "Donate", backAction: { dismiss() },  content: {
            Donation()
        }, isAdProcess: false)
        .onAppear {
            NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillShowNotification, object: nil, queue: .main) { notification in
                self.isKeyboardPresented = true
            }
            
            NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillHideNotification, object: nil, queue: .main) { notification in
                self.isKeyboardPresented = false
            }
        }
        .onDisappear {
            NotificationCenter.default.removeObserver(self)
        }
        .onChange(of: isKeyboardPresented, perform: { value in
            dogPawsOpacity { opacity in
                self.dogPawsOpacity = opacity
            }
        })
    }
    
    private func hideKeyboard() {
        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
    
    private func dogPawsOpacity(completion: @escaping (Double) -> Void) {
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) {
            if self.isKeyboardPresented {
                completion(0)
            } else {
                completion(1)
            }
        }
    }
    
    @ViewBuilder
    private func Donation() -> some View {
        ZStack {
            ScrollView {
                VStack {
                    DonationText()
                    
                    PawDivider()
                    
                    DonateAmount()
                    
                    VStack(spacing: isKeyboardPresented ? 8 : 16) {
                        PawDivider()
                        
                        ShelterText()
                        
                        DonationAmountSelection()
                    }
                }
                .background (
                    Image.donation
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                )
                .onTapGesture {
                    hideKeyboard()
                }
            }
            .scrollDisabled(true)
            
            SupportDoNogi()
        }
    }
    
    @ViewBuilder
    private func SupportDoNogi() -> some View {
        VStack {
            Button {} label: {
                Text("Support DoNogi!")
            }
            .padding(.horizontal)
            .frame(width: UIScreen.main.bounds.width)
            .padding(.bottom)
            .buttonStyle(Primary(isGradient: true))
            .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
            .offset(y: ScreenSize.isHeightLessThan670 && isKeyboardPresented ? 8 : 0)
            .background (
                Rectangle().fill(Color.white).cornerRadius(40, corners: [.topLeft, .topRight])
                    .frame(height: ScreenSize.isHeightLessThan670 ? 120 : 150)
                    .frame(maxWidth: .infinity)
                    .offset(y: isKeyboardPresented ? 20 : 0)
                    .background(
                        VStack {
                            if !isKeyboardPresented {
                                Image.dogHeadDonation
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(height: ScreenSize.isHeightLessThan670 ? 110 : 144)
                                    .offset(y: ScreenSize.isHeightLessThan670 ? -110 : -130)
                            }
                        }
                    )
                    .overlay(
                        VStack {
                            if !isKeyboardPresented {
                                Image.dogPawsDonation
                                    .resizable()
                                    .aspectRatio(contentMode: .fit)
                                    .frame(height: ScreenSize.isHeightLessThan670 ? 28 : 39)
                                    .opacity(dogPawsOpacity)
                                    .offset(y: ScreenSize.isHeightLessThan670 ? -60 : -76)
                                    .mask(
                                        Rectangle()
                                            .offset(y: ScreenSize.isHeightLessThan670 ? -60 : -76)
                                    )
                            }
                        }
                    )
            )
        }
        .frame(maxHeight: .infinity, alignment: .bottom)
    }
    
    @ViewBuilder
    private func DonationAmountSelection() -> some View {
        HStack(spacing: 16) {
            ForEach(donationOptions, id: \.self) { option in
                Button {
                    hideKeyboard()
                    if donationAmount == option {
                        donationAmount = "20 zł"
                    } else {
                        donationAmount = option
                    }
                } label: {
                    Text(option)
                        .font(.poppinsRegular(fontSize: 16))
                        .foregroundColor(donationAmount == option ? .white : .regularGray)
                        .padding(.vertical, 10)
                        .frame(width: 100)
                        .background(Capsule().fill(donationAmount == option ? LinearGradient.brownGradient : LinearGradient(colors: [.white], startPoint: .leading, endPoint: .trailing)))
                }
            }
        }
    }
    
    @ViewBuilder
    private func ShelterText() -> some View {
        HStack(spacing: 16) {
            Text("50%")
                .foregroundStyle(LinearGradient.brownGradient)
                .font(.poppinsBold(fontSize: ScreenSize.isHeightLessThan670 ? 36 : 48))
            VStack(alignment: .leading) {
                Text("of your donation will")
                
                HStack {
                    Text("be given to")
                    Text("shelters.")
                        .foregroundStyle(LinearGradient.brownGradient)
                        .font(.poppinsBold(fontSize: ScreenSize.isHeightLessThan670 ? 12 : 16))
                }
            }
            .foregroundColor(.regularGray)
            .font(.poppinsRegular(fontSize: ScreenSize.isHeightLessThan670 ? 12 : 16))
        }
    }
    
    @ViewBuilder
    private func PawDivider() -> some View {
        HStack(spacing: 24) {
            ForEach(0..<12) { item in
                Image.pawSplashScreen
                    .resizable()
                    .frame(width: 20, height: 20)
                    .foregroundColor(.lightBrown).opacity(0.5)
                    .rotationEffect(Angle(degrees: 132))
            }
        }
    }
    
    @ViewBuilder
    private func DonateAmount() -> some View {
        VStack(spacing: 0) {
            Text("Donate amount")
                .font(.poppinsRegular(fontSize: 16))
            VStack {
                TextField("", text: $donationAmount)
                    .multilineTextAlignment(.center)
                    .offset(x: -25)
                    .keyboardType(.numberPad)
            }
            .offset(x: 30)
            .frame(maxWidth: .infinity)
            .font(.poppinsBold(fontSize: ScreenSize.isHeightLessThan670 ? 40 : 64))
            .padding(.bottom, 5)
            .background(
                VStack {
                    Spacer()
                    RoundedRectangle(cornerRadius: 16)
                        .fill(Color.basicBrown)
                        .frame(width: 145, height: 6)
                }
            )
        }
        .padding(.vertical, 8)
        .foregroundColor(.regularGray)
    }
    
    @ViewBuilder
    private func DonationText() -> some View {
        VStack(alignment: .leading) {
            if !isKeyboardPresented {
                HStack {
                    Text("If you like idea of")
                    Text("Do Nogi")
                        .foregroundStyle(LinearGradient.brownGradient)
                        .font(.poppinsBold(fontSize: 16))
                    Text("app and you want ")
                }
                HStack {
                    Text("support us")
                        .foregroundStyle(LinearGradient.brownGradient)
                        .font(.poppinsBold(fontSize: 16))
                    Text("here is a way you can do this!")
                }
            }
        }
        .font(.poppinsRegular(fontSize: 16))
        .foregroundColor(.regularGray)
    }
}

struct DonationView_Previews: PreviewProvider {
    static var previews: some View {
        DonationView()
    }
}
