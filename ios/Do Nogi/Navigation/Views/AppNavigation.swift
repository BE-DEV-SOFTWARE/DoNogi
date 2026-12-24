//
//  HomeView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 11/05/2023.
//
import SwiftUI

struct AppNavigation: View {
    @EnvironmentObject private var userVM: UserViewModel
    @EnvironmentObject private var tabBarAnimationVM: TabBarAnimationViewModel
    @State private var isShowingCreateAdProcess = false
    private let ads = NotifiedAd.defaultData
    @State private var pressedButtonPosition: CGPoint?
    private var notifications: [Tab: Int] = [
        .home: 0,
        .messages: 0,
        .notifications: 0,
        .profile: 0
    ]
    
    init() {
        let transparentAppearence = UITabBarAppearance()
        transparentAppearence.configureWithTransparentBackground()
        UITabBar.appearance().standardAppearance = transparentAppearence
    }
    
    var body: some View {
        ZStack {
            TabBarNavigation()
            VStack {
                Spacer()
                GeometryReader { geometry in
                    VStack(spacing: 0) {
                        Spacer()
                        HStack {
                            ForEach(Tab.allCases, id: \.self) { tab in
                                Button {
                                    tabBarAnimationVM.animateTabTransition(to: tab, geometry: geometry)
                                } label: {
                                    TabBarIconAndText(tab: tab, notificationCount: notifications[tab] ?? 0)
                                }.buttonStyle(.plain)
                                .foregroundColor(tabBarAnimationVM.currentTab == tab ? Color.regularBrown : .gray)
                                Spacer()
                                // TODO: Still not the best but at least we don't have the add as a tab cause it is not a tabItem
                                if tab == .notifications {
                                    AddButton()
                                }
                            }
                        }
                        .background(
                            Rectangle()
                                .fill(Color.white)
                                .frame(height: 120)
                                .cornerRadius(40, corners: [.topLeft, .topRight])
                                .overlay(
                                    tabBarAnimationVM.dogSpriteView
                                )
                        )
                    }
                    .onAppear {
                        tabBarAnimationVM.resetCurrentTabPosition(geometry: geometry)
                    }
                }
                .edgesIgnoringSafeArea(.bottom)
            }
            .fullScreenCover(
                isPresented: $isShowingCreateAdProcess,
                content: {
                    NavigationView {
                        AdProcessView()
                    }
                }
            )
        }
    }
    
    @ViewBuilder
    private func AddButton() -> some View {
        Button {
            isShowingCreateAdProcess.toggle()
        } label: {
            Image.plusButton
                .resizable()
                .frame(width: 56, height: 56)
                .offset(y: -44)
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    private func TabBarNavigation() -> some View {
        TabView(selection: $tabBarAnimationVM.currentTab) {
            HomeView().tag(Tab.home)
            NotifiedAdsView().tag(Tab.notifications)
            ConversationsView().tag(Tab.messages)
            AccountView().tag(Tab.profile)
        }
    }
    
    @ViewBuilder
    private func TabBarIconAndText(tab: Tab, notificationCount: Int) -> some View {
        VStack {
            tab.icon
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 26, height: 26)
            
            Text(tab.text)
                .font(.poppinsRegular(size: 10))
                .fixedSize(horizontal: true, vertical: false)
        }
        .padding(.bottom)
        .frame(width: 65)
        .frame(maxWidth: .infinity)
        .overlay {
            if notificationCount > 0 {
                GradientBadge(number: notificationCount)
            }
        }
        .padding(.bottom)
    }
}

struct HomeViewNavigation_Previews: PreviewProvider {
    static var previews: some View {
        AppNavigation()
    }
}
