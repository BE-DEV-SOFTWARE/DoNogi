//
//  Buttons.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 12/05/2023.
//

import SwiftUI

struct ProfileButton: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        CircleLabel(color: Color.lightOrange, circleColor: .white, icon: .profilePicture)
            .scaleEffect(configuration.isPressed ? 0.95 : 1)
    }
}

struct Primary: ButtonStyle {
    var loading = false
    var isGradient = true
    var icon: Image?
    var mainColor: Color? = .white
    var maxHeight: CGFloat? = 60
    
    func makeBody(configuration: Configuration) -> some View {
        PrimaryButton(configuration: configuration, loading: loading, icon: icon, mainColor: mainColor, isGradient: isGradient, maxHeight: maxHeight)
    }
    
    private struct PrimaryButton: View {
        @Environment(\.isEnabled) private var isEnabled: Bool
        let configuration: ButtonStyle.Configuration
        private var disabled: Bool { !isEnabled }
        var loading: Bool
        var icon: Image?
        var mainColor: Color? = .white
        var disabledColor: Color = .disabledGray
        var isGradient = false
        var isShadow = false
        var maxHeight: CGFloat? = 60
        
        private var fontColor: Color {
            disabled ? Color.mediumGray : isGradient ? .white : .red
        }
        
        var body: some View {
            ZStack {
                if loading {
                    ProgressView()
                        .tint(.white)
                } else {
                    HStack {
                        icon
                        configuration.label
                    }
                }
            }
            .fixedSize(horizontal: false, vertical: true)
            .padding()
            .font(.poppinsSemiBold(size: 20))
            .multilineTextAlignment(.center)
            .frame(maxWidth: .infinity, maxHeight: maxHeight)
            .foregroundColor(Color(.white))
            .background(backgroundColor())
            .cornerRadius(30)
            .overlay(RoundedRectangle(cornerRadius: 30)
                .stroke((isGradient ? .clear : mainColor)!, lineWidth: 1))
            .scaleEffect(configuration.isPressed && !disabled ? 0.95 : 1)
            .buttonStyle(.plain)
        }
        
        @ViewBuilder
        private func backgroundColor() -> some View {
            if let color = mainColor, !isGradient {
                AnyView(color)
            } else if disabled {
                AnyView(disabledColor)
            } else if isGradient {
                AnyView(LinearGradient.lightBrown)
            } else {
                AnyView(Color.white)
            }
        }
    }
}

struct Secondary: ButtonStyle {
    var disabled = false
    var loading = false
    var icon: Image?
    var color: LinearGradient = .lightBrown
    
    func makeBody(configuration: Configuration) -> some View {
        ZStack {
            if loading {
                ProgressView()
                    .tint(.white)
            } else {
                HStack {
                    icon
                    configuration.label
                }
            }
        }
        .fixedSize(horizontal: false, vertical: true)
        .padding()
        .font(.poppinsSemiBold(size: 20))
        .multilineTextAlignment(.center)
        .frame(maxWidth: .infinity, maxHeight: 60)
        .foregroundStyle(color)
        .background(Color(.white))
        .cornerRadius(30)
        .scaleEffect(configuration.isPressed && !disabled ? 0.95 : 1)
        .disabled(disabled)
        .overlay(
            RoundedRectangle(cornerRadius: 30)
                .stroke(LinearGradient.brown, lineWidth: 2)
        )
        .buttonStyle(.plain)
    }
}

struct ShadowButton: ButtonStyle {
    var icon: Image?
    var textColor: Color = .red
    var shadowColor: Color = .brown
    var radius: CGFloat = 8
    var moveByX: CGFloat = 3
    var moveByY: CGFloat = 4
    func makeBody(configuration: Configuration) -> some View {
        HStack(spacing: 10) {
            icon
            configuration.label
        }
        .padding(.vertical, 16)
        .font(.poppinsRegular(size: 18))
        .foregroundColor(textColor)
        .frame(maxWidth: .infinity, maxHeight: 60)
        .background(Color.white)
        .cornerRadius(30)
        .scaleEffect(configuration.isPressed ? 0.95 : 1)
        .regularShadow(color: shadowColor, radius: radius, x: moveByX, y: moveByY)
        .overlay(RoundedRectangle(cornerRadius: 30)
            .stroke(LinearGradient.lightBrown.opacity(0.3), lineWidth: 1))
        .buttonStyle(.plain)
    }
}

struct AccountMenuButton: ButtonStyle {
    var icon: Image
    func makeBody(configuration: Configuration) -> some View {
        HStack(spacing: 10) {
            icon
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 24, height: 24)
                .padding(.trailing, 5)
            configuration.label
                .font(.poppinsRegular(size: 18))
            Spacer()
            Image.chevronRight
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 12, height: 21)
                .foregroundColor(.regularGray)
        }
        .modifier(AccountLabelModifier())
        .scaleEffect(configuration.isPressed ? 0.95 : 1)
        .buttonStyle(.plain)
    }
}

struct AccountLabelModifier: ViewModifier {
    func body(content: Content) -> some View {
        content
            .foregroundColor(.black)
            .padding(21)
            .background(
                RoundedRectangle(cornerRadius: 15)
                    .fill(Color.lightCreamOrange)
                    .regularShadow(color: .darkBeige.opacity(0.4), radius: 6)
            )
    }
}

struct NoTapAnimationStyle: PrimitiveButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .onTapGesture(perform: configuration.trigger)
    }
}

struct Button_Previews: PreviewProvider {
    static var previews: some View {
        VStack(alignment: .leading, spacing: 10) {
            Button("Press I'm a menu") {
                
            }
            .buttonStyle(AccountMenuButton(icon: .policy))
            Button("Press me") {}
                .buttonStyle(ProfileButton())
            Button("Press me ") {}
                .buttonStyle(Primary(isGradient: true, icon: .logOut))
            Button("Press me") {}
                .buttonStyle(Primary(loading: true, isGradient: true, icon: .logOut))
                .disabled(true)
            Button("Press me") {}
                .buttonStyle(Primary(isGradient: false))
                .disabled(true)
            Button("Press Me") {}
                .buttonStyle(Secondary(color: LinearGradient.lightBrown ))
            Button("Press Me") {}
                .buttonStyle(ShadowButton(icon: .logOut))
        }
        //        .preferredColorScheme(.dark)
    }
}
