//
//  AddPhotosView.swift
//  Do Nogi
//
//  Created by Pavel Kurzo on 16/05/2023.
//

import SnapPix
import SwiftUI

struct AddPhotosView: View {
    @State private var isShowingImageSourceTypeActionSheet = false
    @State private var isShowingImagePicker = false
    @State private var sourceType: UIImagePickerController.SourceType?
    @Binding var petUIImages: [UIImage]

    // TODO: Make it work even if the images are not all sent
    var body: some View {
        SnapPix(
            uiImages: $petUIImages,
            maxImageCount: Constant.PetAdProcess.maxNumberOfPictures,
            allowDeletion: true,
            imagePreview: { image in
                image
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: 100, height: 100)
                    .clipShape(RoundedRectangle(cornerRadius: 20))
                    .shadow(color: .darkBeige.opacity(0.3), radius: 16, x: 3, y: 3)
            }
        )
        .buttonStyle(.plain)
    }
}

#if DEBUG
struct AddPhotosView_Previews: PreviewProvider {
    @State static var selectedImages: [UIImage] = [UIImage(imageLiteralResourceName: "AppIcon"), UIImage(imageLiteralResourceName: "AppIcon"), UIImage(imageLiteralResourceName: "AppIcon")]
    static var previews: some View {
        let step: AdProcessStep = .photoSelection
        NavigationView {
            AdvertisementLayout(
                navTitle: "Add an ad",
                title: step.title,
                subtitle: step.subtitle,
                content: {
                    AddPhotosView(petUIImages: $selectedImages)
                },
                continueButton: {
                    Button("Continue") {}
                        .buttonStyle(Primary(isGradient: true))
                },
                selectedDotIndex: 1,
                numberOfSteps: 5
            )
        }
    }
}
#endif
