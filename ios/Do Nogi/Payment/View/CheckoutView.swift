//
//  PaymentService.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 17/11/2023.
//

//import SwiftUI
////import StripePaymentSheet
////import StripeApplePay
////import PassKit
//
//
//struct CheckoutView: View {
////  @ObservedObject var paymentVM = PaymentViewModel()
//
//  var body: some View {
//    VStack {
//        
//        if let paymentSheet = paymentVM.paymentSheet {
//               PaymentSheet.PaymentButton(
//                 paymentSheet: paymentSheet,
//                 onCompletion: paymentVM.onPaymentCompletion
//               ) {
//                 Text("Buy")
//               }
//      } else {
//        Text("Loading…")
//      }
//        if let result = paymentVM.paymentResult {
//              switch result {
//              case .completed:
//                Text("Payment complete")
//              case .failed(let error):
//                Text("Payment failed: \(error.localizedDescription)")
//              case .canceled:
//                Text("Payment canceled.")
//              }
//            }
//    }
////    .onAppear { paymentVM.preparePaymentSheet() }
//  }
//}
//
//
//struct CheckoutView_Previews: PreviewProvider {
//    static var previews: some View {
//        NavigationView {
//         CheckoutView()
//        }
//    }
//}
