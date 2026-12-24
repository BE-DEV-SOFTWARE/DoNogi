//
//  PaymentViewModel.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 05/12/2023.
//

import Foundation
//import StripePaymentSheet
//import StripeApplePay
//import PassKit
//
//class PaymentViewModel: ObservableObject {
//    @Published var paymentStatus: STPPaymentHandlerActionStatus?
//    @Published var paymentIntentParams: STPPaymentIntentParams?
//    @Published var lastPaymentError: NSError?
//    @Published var paymentSheet: PaymentSheet?
//    @Published var paymentResult: PaymentSheetResult?
//    @Published var isShowingPaymentSheet: Bool = false
//    var paymentMethodType: String?
//    var currency: String?
//    
//    @MainActor
//    func preparePaymentSheet(amount: Int) async throws {
//        let stripeTransaction = try await StripeService().initiateDonation(donationIn: DonationCreate(amount: amount))
//        STPAPIClient.shared.publishableKey = stripeTransaction.publishableKey
//        
//
//        var configuration = PaymentSheet.Configuration()
//        configuration.merchantDisplayName = "Do Nogi"
//        configuration.customer = .init(id: stripeTransaction.customer, ephemeralKeySecret: stripeTransaction.ephemeralKey)
//        configuration.allowsDelayedPaymentMethods = true
//        configuration.returnURL = "DoNogiApp://stripe-redirect"
//        configuration.applePay = .init(
//            merchantId: "merchant.bereydev.do-nogi",
//            merchantCountryCode: "PL"
//        )
//        self.paymentSheet = PaymentSheet(paymentIntentClientSecret: stripeTransaction.paymentIntent, configuration: configuration)
//        isShowingPaymentSheet = true
//    }
//    
//    func onPaymentCompletion(result: PaymentSheetResult) {
//        self.paymentResult = result
//        let url = URL(string: EnvConfig.apiScheme + EnvConfig.baseURL + "create-payment-intent")!
//        var request = URLRequest(url: url)
//        let json: [String: Any] = [
//            "paymentMethodType": paymentMethodType,
//            "currency": currency
//        ]
//        request.httpMethod = "POST"
//        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
//        request.httpBody = try? JSONSerialization.data(withJSONObject: json)
//        let task = URLSession.shared.dataTask(with: request, completionHandler: {
//            (data, response, error) in
//            guard let response = response as? HTTPURLResponse,
//                  response.statusCode == 200,
//                  let data = data,
//                  let json = try? JSONSerialization.jsonObject(with: data, options: []) as? [String: Any],
//                  let clientSecret = json["clientSecret"] as? String else {
//                let message = error?.localizedDescription ?? "Failed to decode repsonse from the serwer"
//                return
//            }
//            DispatchQueue.main.async {
//                self.paymentIntentParams = STPPaymentIntentParams(clientSecret: clientSecret)
//            }
//        })
//        task.resume()
//    }
//}
