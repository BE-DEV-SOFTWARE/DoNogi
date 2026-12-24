//
//  PetCalendar.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 29/05/2023.
//

import SwiftUI
import CalendarKit

struct PetCalendar: View {
    @EnvironmentObject private var userVM: UserViewModel
    @Binding var date: Date
    
    var body: some View {
        ScrollView{
            VStack {
                HStack(spacing: 12){
                    Image.calendar
                        .padding(.leading, 2)
                    Text(LocalizedStringKey(DateFormatter.completeLocalized(userVM.appLanguage).string(from: date).capitalized))
                        .foregroundColor(.regularGray)
                        .font(.poppinsRegular(size: 18))
                }
                .padding(.leading, 24)
                .padding(.vertical, 18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(
                    RoundedRectangle(cornerRadius: 30)
                        .fill(Color.white)
                        .padding(.horizontal, 8)
                        .regularShadow(color: .darkBeige.opacity(0.3), radius: 4)
                )
                
                MonthCalendarDatePicker(
                    selectedDate: $date,
                    activeDateRanges: [Constant.Time.petAdActiveDateRange],
                    activeCellColor: .darkBrown,
                    activeRangeColor: .basicBrown,
                    disabledCellFontColor: .regularGray,
                    activeCellFont: .poppinsBold(size: 16),
                    disabledCellFont: .poppinsRegular(size: 16),
                    activeStrokeColor: .red,
                    disabledCellFillColor: .calendarGray,
                    activeCellFontColor: .white,
                    showOverlay: false,
                    headerColor: .darkBrown,
                    headerFont: .poppinsSemiBold(size: 24),
                    chevronSize: 24,
                    chevronColor: .regularGray,
                    daysColor: .regularGray,
                    daysFont: .poppinsSemiBold(size: 13))
                .font(.poppinsSemiBold(size: 15))
                .padding(.horizontal, 4)
            }
        }
    }
}

#if DEBUG
fileprivate struct ExampleView: View {
    @State var selectedDate = Date()
    var body: some View  {
        NavigationView{
            PetCalendar(date: $selectedDate)
                .environmentObject(UserViewModel())
        }
    }
}

// MARK: - Previews
#Preview {
    ExampleView()
}
#endif


