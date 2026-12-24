//
//  UIImage.swift
//  Do Nogi
//
//  Created by Szymon Wnuk on 20/07/2023.
//

import SwiftUI

extension UIImage {
    func process() -> UIImage {
        let resultImage = self.fixOrientation()
        return resultImage.resize(toWidth: 2000)
    }
    
    func resize(toWidth width: CGFloat) -> UIImage {
        let aspectRatio = self.size.height / self.size.width
        let newHeight = width * aspectRatio

        UIGraphicsBeginImageContext(CGSize(width: width, height: newHeight))
        self.draw(in: CGRect(x: 0, y: 0, width: width, height: newHeight))
        guard let resizedImage = UIGraphicsGetImageFromCurrentImageContext() else { fatalError("Failed to create an image from context") }
        UIGraphicsEndImageContext()

        return resizedImage
    }
    
    func fixOrientation() -> UIImage {
        guard self.imageOrientation != .up else { return self }
        
        var transform: CGAffineTransform = .identity
        let height = self.size.height
        let width = self.size.width
    
        switch self.imageOrientation {
        case .down, .downMirrored:
            transform = transform.translatedBy(x: width, y: height)
            transform = transform.rotated(by: .pi)
        case .left, .leftMirrored:
            transform = transform.translatedBy(x: width, y: 0)
            transform = transform.rotated(by: .pi / 2)
        case .right, .rightMirrored:
            transform = transform.translatedBy(x: 0, y: height)
            transform = transform.rotated(by: -(.pi / 2))
        default:
            break
        }
        
        switch self.imageOrientation {
        case .upMirrored, .downMirrored:
            transform = transform.translatedBy(x: width, y: 0)
            transform = transform.scaledBy(x: -1, y: 1)
        case .leftMirrored, .rightMirrored:
            transform = transform.translatedBy(x: height, y: 0)
            transform = transform.scaledBy(x: -1, y: 1)
        default:
            break
        }
        
        // Now we draw the underlying CGImage into a new context, applying the transform
        // calculated above.
        guard let cgImage = self.cgImage else { fatalError("UIimage does not have an underlying CGImage") }
        let bitsPerComponent = cgImage.bitsPerComponent
        let colorSpace = cgImage.colorSpace
        let bitmapInfo = cgImage.bitmapInfo
        
        let ctx = CGContext(data: nil, width: Int(width), height: Int(height), bitsPerComponent: bitsPerComponent, bytesPerRow: 0, space: colorSpace!, bitmapInfo: bitmapInfo.rawValue)
        guard let ctx else { fatalError("UIimage does not have a valid CGContext") }
        ctx.concatenate(transform)
        
        switch self.imageOrientation {
        case .left, .leftMirrored, .right, .rightMirrored:
            ctx.draw(cgImage, in: CGRect(x: 0, y: 0, width: height, height: width))
        default:
            ctx.draw(cgImage, in: CGRect(x: 0, y: 0, width: width, height: height))
        }
        
        guard let cgimg = ctx.makeImage() else { fatalError("CGContext failed to create a CGImage") }
        let img = UIImage(cgImage: cgimg)
        return img
    }
}
