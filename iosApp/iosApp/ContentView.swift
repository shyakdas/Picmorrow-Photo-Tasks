import Shared
import SwiftUI
import UIKit

/// Hosts the shared Compose Multiplatform UI.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        PicmorrowIos.shared.mainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        // Compose handles the status bar, home indicator and keyboard insets itself.
        ComposeView()
            .ignoresSafeArea()
            // Universal Links (https://shyakdas.github.io/Picmorrow-Photo-Tasks/open/...) arrive here.
            .onOpenURL { url in
                PicmorrowIos.shared.openWebLink(url: url.absoluteString)
            }
    }
}
