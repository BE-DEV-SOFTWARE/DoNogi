////
////  DonationView.swift
////  Do Nogi
////
////  Created by Pavel Kurzo on 12/10/2023.
////
//
//import Combine
////import PassKit
////import StripeApplePay
////import StripePaymentSheet
//import SwiftUI
//import AdaptiveSheet
//
//struct DonationView: View {
//    @Environment(\.dismiss) private var dismiss
//    @EnvironmentObject private var errorVM: ErrorViewModel
//    @ObservedObject private var paymentVM = PaymentViewModel()
//    @StateObject private var donationVM = DonationViewModel()
//
//    @State private var donationAmount: String = "20"
//    @State private var donationOptions = ["5", "10", "20"]
//    @State private var isKeyboardPresented = false
//    @State private var dogPawsOpacity: CGFloat = 1
//    @State private var isShowingConfirmCheckoutSheet = false
//    @State private var isLoading = false
//    
//    private var isValidDonation: Bool {
//        guard let amount = Int(donationAmount) else {
//            return false
//        }
//        return amount >= 5 && !donationAmount.isEmpty
//    }
//    
//    private var dynamicOffsetForZl: CGFloat {
//        let characterCount = min(donationAmount.count, 4)
//        let offsetMultiplier = CGFloat(characterCount) * 14
//        return offsetMultiplier
//    }
//    
//    var body: some View {
//        AuthenticatedView(role: .visitor) { _ in
//            CustomToolbar(
//                navTitle: "Support the app",
//                backAction: { dismiss() }
//            ) {
//                Content()
//            }
//            .onAppear {
//                NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillShowNotification, object: nil, queue: .main) { _ in
//                    self.isKeyboardPresented = true
//                }
//                
//                NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillHideNotification, object: nil, queue: .main) { _ in
//                    self.isKeyboardPresented = false
//                }
//            }
//            .onDisappear {
//                NotificationCenter.default.removeObserver(self)
//            }
//            .onChange(of: isKeyboardPresented) { _ in
//                dogPawsOpacity { opacity in
//                    self.dogPawsOpacity = opacity
//                }
//            }
//        }
//        .banner(model: errorVM)
//    }
//    
//    private func hideKeyboard() {
//        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
//    }
//    
//    private func dogPawsOpacity(completion: @escaping (Double) -> Void) {
//        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) {
//            if self.isKeyboardPresented {
//                completion(0)
//            } else {
//                completion(1)
//            }
//        }
//    }
//    
//    @ViewBuilder
//    private func Content() -> some View {
//        ZStack {
//            ScrollView {
//                VStack {
//                    DonationText()
//                    
//                    PawDivider()
//                    
//                    DonationAmount()
//                    
//                    VStack(spacing: isKeyboardPresented ? 8 : 16) {
//                        PawDivider()
//                        
//                        ShelterText()
//                        
//                        DonationAmountSelection()
//                    }
//                }
//                .background(
//                    Image.donation
//                        .resizable()
//                        .aspectRatio(contentMode: .fill)
//                )
//                .onTapGesture {
//                    hideKeyboard()
//                }
//            }
//            .scrollDisabled(true)
//            
//            SupportDoNogi()
//        }
//    }
//    
//    @ViewBuilder
//    private func SupportDoNogi() -> some View {
//        VStack {
//            Button(isValidDonation ? "Support Do Nogi!" : "Minimal donation is 5 zł 🥺") {
//                guard let amount = Int(donationAmount) else {
//                    fatalError("Not a valid number - this should not happen")
//                }
//                Task {
//                    isLoading = true
//                    do {
//                        try await paymentVM.preparePaymentSheet(amount: amount * 100)
//                        isShowingConfirmCheckoutSheet = true
//                    } catch {
//                        errorVM.setContent(error)
//                        errorVM.showBanner()
//                        isShowingConfirmCheckoutSheet = false
//                    }
//                    isLoading = false
//                }
//            }
//            .disabled(isLoading || !isValidDonation)
//            .buttonStyle(Primary(loading: isLoading, isGradient: true))
//            .adaptiveSheet(isPresented: $isShowingConfirmCheckoutSheet) {
//                VStack {
//                    Text("Confirm the donation of:")
//                        .font(.poppinsBold(size: 20))
//                    Text("\(donationAmount) zł")
//                        .font(.poppinsBold(size: 64))
//                    if let paymentSheet = paymentVM.paymentSheet {
//                        PaymentSheet.PaymentButton(
//                            paymentSheet: paymentSheet,
//                            onCompletion: { result in
//                                switch result {
//                                case .completed:
//                                    donationVM.addDonation(donationAmount: Int(donationAmount)!)
//                                case .canceled:
//                                    errorVM.setContent(
//                                        data: ErrorBannerData(description: "Payment canceled.")
//                                    )
//                                    errorVM.showBanner()
//                                case .failed(let error):
//                                    errorVM.setContent(error)
//                                    errorVM.showBanner()
//                                }
//                                paymentVM.onPaymentCompletion(result: result)
//                            }
//                        ) {
//                            Text("Go to payment!")
//                        }
//                        .buttonStyle(Primary(isGradient: true))
//                    }
//                }
//                .padding()
//            }
//        }
//        .padding(.horizontal)
//        .frame(width: UIScreen.main.bounds.width)
//        .padding(.bottom)
//        .shadow(color: .regularBrown.opacity(0.4), radius: 6, x: 3, y: 3)
//        .offset(y: ScreenSize.isHeightLessThan670 && isKeyboardPresented ? 8 : 0)
//        .background(
//            Rectangle().fill(Color.white).cornerRadius(40, corners: [.topLeft, .topRight])
//                .frame(height: ScreenSize.isHeightLessThan670 ? 120 : 150)
//                .frame(maxWidth: .infinity)
//                .offset(y: isKeyboardPresented ? 20 : 0)
////                .background(
////                    VStack {
////                        if !isKeyboardPresented {
////                            Image.dogHeadDonation
////                                .resizable()
////                                .aspectRatio(contentMode: .fit)
////                                .frame(height: ScreenSize.isHeightLessThan670 ? 110 : 144)
////                                .offset(y: ScreenSize.isHeightLessThan670 ? -110 : -130)
////                        }
////                    }
////                )
////                .overlay(
////                    VStack {
////                        if !isKeyboardPresented {
////                            Image.dogPawsDonation
////                                .resizable()
////                                .aspectRatio(contentMode: .fit)
////                                .frame(height: ScreenSize.isHeightLessThan670 ? 28 : 39)
////                                .opacity(dogPawsOpacity)
////                                .offset(y: ScreenSize.isHeightLessThan670 ? -60 : -76)
////                                .mask(
////                                    Rectangle()
////                                        .offset(y: ScreenSize.isHeightLessThan670 ? -60 : -76)
////                                )
////                        }
////                    }
////                )
//        )
//        .frame(maxHeight: .infinity, alignment: .bottom)
//    }
//    
//    @ViewBuilder
//    private func DonationAmountSelection() -> some View {
//        HStack(spacing: 16) {
//            ForEach(donationOptions, id: \.self) { option in
//                Button {
//                    hideKeyboard()
//                    if donationAmount == option {
//                        donationAmount = "20"
//                    } else {
//                        donationAmount = option
//                    }
//                } label: {
//                    Text(option)
//                        .font(.poppinsRegular(size: 16))
//                        .foregroundColor(donationAmount == option ? .white : .regularGray)
//                        .padding(.vertical, 10)
//                        .frame(width: 100)
//                        .background(Capsule().fill(donationAmount == option ? LinearGradient.lightBrown : LinearGradient(colors: [.white], startPoint: .leading, endPoint: .trailing)))
//                }
//                .buttonStyle(.plain)
//            }
//        }
//    }
//    
//    @ViewBuilder
//    private func ShelterText() -> some View {
//        HStack(spacing: 16) {
//            Text("50%")
//                .foregroundStyle(LinearGradient.lightBrown)
//                .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 36 : 48))
//            VStack(alignment: .leading) {
//                Text("of your donation will")
//                
//                HStack {
//                    Text("be given to")
//                    Text("shelters.")
//                        .foregroundStyle(LinearGradient.lightBrown)
//                        .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 12 : 16))
//                }
//            }
//            .foregroundColor(.regularGray)
//            .font(.poppinsRegular(size: ScreenSize.isHeightLessThan670 ? 12 : 16))
//        }
//    }
//    
//    @ViewBuilder
//    private func PawDivider() -> some View {
//        let numberOfItems = Int(UIScreen.main.bounds.width / 42)
//        HStack(spacing: 24) {
//            ForEach(0 ..< numberOfItems, id: \.self) { _ in
//                Image.pawSplashScreen
//                    .resizable()
//                    .frame(width: 20, height: 20)
//                    .foregroundColor(.lightBrown).opacity(0.5)
//                    .rotationEffect(Angle(degrees: 132))
//            }
//        }
//    }
//    
//    @ViewBuilder
//    private func DonationAmount() -> some View {
//        VStack(spacing: 0) {
//            Text("Donation amount")
//                .font(.poppinsRegular(size: 16))
//            VStack {
//                HStack(spacing: 0) {
//                    TextField("", text: $donationAmount)
//                        .multilineTextAlignment(.center)
//                        .offset(x: -25)
//                        .keyboardType(.numberPad)
//                        .frame(width: 170)
//                        .onChange(of: donationAmount) { newValue in
//                            let trimmedDonnation = newValue.trimmingCharacters(in: .whitespacesAndNewlines)
//                            
//                            if let amount = Int(trimmedDonnation), amount > 9999 {
//                                donationAmount = "9999"
//                            } else if donationAmount.count > 4 {
//                                donationAmount = String(donationAmount.prefix(4))
//                            }
//                        }
//                    Text("zł")
//                        .offset(x: -75)
//                        .offset(x: dynamicOffsetForZl)
//                }
//            }
//            .offset(x: 30)
//            .frame(maxWidth: .infinity)
//            .font(.poppinsBold(size: ScreenSize.isHeightLessThan670 ? 40 : 64))
//            .padding(.bottom, 5)
//            .background(
//                VStack {
//                    Spacer()
//                    RoundedRectangle(cornerRadius: 16)
//                        .fill(Color.basicBrown)
//                        .frame(width: 145, height: 6)
//                }
//            )
//        }
//        .padding(.vertical, 8)
//        .foregroundColor(.regularGray)
//    }
//    
//    @ViewBuilder
//    private func DonationText() -> some View {
//        if !isKeyboardPresented {
//            Text("If you like Do Nogi App and you want to support us, here is a way to do so!")
//                .multilineTextAlignment(.leading)
//                .fixedSize(horizontal: false, vertical: true)
//                .frame(maxWidth: .infinity)
//                .font(.poppinsRegular(size: 16))
//                .foregroundColor(.regularGray)
//                .padding(.horizontal)
//        }
//    }
//}
//
//struct DonationView_Previews: PreviewProvider {
//    static var previews: some View {
//        DonationView()
//    }
//}
