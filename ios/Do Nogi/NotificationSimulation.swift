//
//  NotificationSimulation.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 07/11/2023.
//

import SwiftUI

//MARK: Notification works in case if the app is in the background or closed. So to test it you need to press the button and close the app, or just put it into the background.

struct NotificationSimulation: View {
    var body: some View {
        VStack {
            Button {
                scheduleLocalNotification()
            } label: {
                Text("Test Notification")
            }
            .buttonStyle(Primary(isGradient: true))
        }
        .padding()
    }
    
    func scheduleLocalNotification() {
        let content = UNMutableNotificationContent()
        content.title = "Local Notification"
        content.subtitle = "This is a test notification."
        content.body = "You pressed a button to send this notification."
        content.sound = UNNotificationSound.default
        
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: 5, repeats: false)
        let request = UNNotificationRequest(identifier: UUID().uuidString, content: content, trigger: trigger)
        
        UNUserNotificationCenter.current().add(request) { error in
            if let error = error {
                print("Error scheduling notification: \(error.localizedDescription)")
            } else {
                print("Notification scheduled successfully.")
            }
        }
    }
}

#Preview {
    NotificationSimulation()
}
