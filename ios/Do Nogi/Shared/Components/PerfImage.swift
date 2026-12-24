//
//  PerfImage.swift
//  Do Nogi
//
//  Created by Jonathan Bereyziat on 12/12/2023.
//

import SwiftUI
import Combine

class ImageCache {
    static let shared = ImageCache()
    
    private var cache = NSCache<NSString, UIImage>()
    
    private init() {
        cache.totalCostLimit = 100 * 1024 * 1024 // Limit the cache size to 100MB
    }
    
    func set(_ image: UIImage, forKey key: String) {
        cache.setObject(image, forKey: key as NSString)
    }
    
    func get(forKey key: String) -> UIImage? {
        return cache.object(forKey: key as NSString)
    }
    
    func clear() {
        cache.removeAllObjects()
    }
}

class ImageLoader: ObservableObject {
    @Published var image: UIImage?
    
    private var cancellable: AnyCancellable?
    
    func load(from url: URL) {
        // Check if the image is already cached, if so, use it
        if let cachedImage = ImageCache.shared.get(forKey: url.absoluteString) {
            image = cachedImage
            return
        }
        
        cancellable = URLSession.shared.dataTaskPublisher(for: url)
            .map(\.data)
            .compactMap { data in
                UIImage(data: data)
            }
            .receive(on: DispatchQueue.main)
            .sink(receiveCompletion: { _ in }, receiveValue: { [weak self] image in
                self?.image = image
                // Cache the downloaded image
                ImageCache.shared.set(image, forKey: url.absoluteString)
            })
    }
}

struct PerfImage: View {
    var imageURL: URL
    @StateObject private var imageLoader = ImageLoader()
    
    var body: some View {
        if let uiImage = imageLoader.image {
            Image(uiImage: uiImage)
                .resizable()
                .aspectRatio(contentMode: .fill)
            
        } else {
            ProgressView()
                .onAppear {
                    imageLoader.load(from: imageURL)
                }
        }
    }
}
