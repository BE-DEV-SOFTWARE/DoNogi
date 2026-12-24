//
//  ProgressiveAnimation.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 05/09/2023.
//

import SwiftUI


struct GenerateButton: View {
    var action: () -> Void?
    var body: some View {
            ZStack {
                GradientProgressView(action: action)
                    .frame(height: 24)
                    .padding(.horizontal)
                    .mask {
                        HStack {
                            Text("Generate")
                                .font(.poppinsMedium(size: 15))
                            Image.shuffle
                        }
                    }
            }
    }
}
// A view representing a rounded rectangle with a gradient fill effect
struct GradientProgressView: View, Animatable {
    var action: () -> Void?
    // State variables to control the animation and interaction
    @State private var animate = CGFloat(0.1)
    @State private var isActive = true
    @State private var animationTime = 0.0
    
    // Flag to determine if the view is tapped
    @State private var isTapped = false
    
    var body: some View {
        RoundedRectangle(cornerRadius: 12)
            .fill(.clear)
            .modifier(GradientProgressEffect(position: animate))
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .animation(.linear(duration: animationTime), value: animate)
            .onTapGesture {
                action()
                isActive.toggle()}
            .onChange(of: isActive) { newValue in
                
                    // When the animation progress is less than 0.9 (90%)
                if animate < 0.9 {
                    
                    // Set the animation progress to 90% (almost complete)
                    animate = 0.9
                    
                    // Set the animation time to 2 seconds
                    animationTime = 2
                    
                    // If the animation is at 90% progress
                } else if animate == 0.9 {
                    
                    // Reset the animation progress to 10% (starting point)
                    animate = 0.1
                    
                    // Set the animation time to 0 seconds (instantaneous)
                    animationTime = 0.0
                    
                    // Toggle the isActive flag, which controls the animation state
                    isActive.toggle()
                    
                }
            }
            .onAppear {
                animate = 0.9
            }
    }
}
struct GradientProgressEffect: AnimatableModifier {
    var position: CGFloat = 0
    
    // The data being animated
    var animatableData: CGFloat {
        get {
            position
        } set {
            position = newValue
        }
    }
    
    // Apply the gradient fill effect to the content
    func body(content: Content) -> some View {
        content.background(
            LinearGradient(
                stops: [
                    .init(color: .lightBrown, location: 0.0),
                    .init(color: .regularBrown, location: position - 0.05),
                    .init(color: .gray, location: position + 0.05),
                ],
                startPoint: .leading,
                endPoint: .trailing
            )
            .padding(.horizontal, -40)
            .clipped()
        )
    }
}
struct GenerateButton_Previews: PreviewProvider {
    static var previews: some View {
        GenerateButton {
            print("I am a test button")
        }
    }
}
