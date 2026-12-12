import Shared
import SwiftUI

struct CourseSlotPickerComposeView: UIViewControllerRepresentable {
    let sharedHost: IosSharedHost
    let draft: CourseFilterDraft

    func makeUIViewController(context: Context) -> some UIViewController {
        sharedHost.courseSlotPickerController(draft: draft)
    }

    func updateUIViewController(_ uiViewController: UIViewControllerType, context: Context) {
    }
}
