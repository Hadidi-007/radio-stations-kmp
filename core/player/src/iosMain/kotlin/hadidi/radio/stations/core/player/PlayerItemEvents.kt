package hadidi.radio.stations.core.player

import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemFailedToPlayToEndTimeErrorKey
import platform.AVFoundation.AVPlayerItemFailedToPlayToEndTimeNotification
import platform.Foundation.NSError
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.darwin.NSObjectProtocol

/**
 * Notifications of the current [AVPlayerItem] that state sampling cannot detect: a failure after the
 * stream started (network loss) and the real end of the file. Block based observers work from Kotlin,
 * unlike Key-Value Observing. Callbacks run on the main queue.
 */
internal class PlayerItemEvents(private val onFailed: (NSError?) -> Unit, private val onEnded: () -> Unit) {

    private var observers: List<NSObjectProtocol> = emptyList()

    fun observe(item: AVPlayerItem) {
        clear()
        val center = NSNotificationCenter.defaultCenter
        observers = listOf(
            center.addObserverForName(
                AVPlayerItemFailedToPlayToEndTimeNotification,
                item,
                NSOperationQueue.mainQueue,
            ) { notification ->
                onFailed(notification?.userInfo?.get(AVPlayerItemFailedToPlayToEndTimeErrorKey) as? NSError)
            },
            center.addObserverForName(
                AVPlayerItemDidPlayToEndTimeNotification,
                item,
                NSOperationQueue.mainQueue,
            ) { _ -> onEnded() },
        )
    }

    fun clear() {
        observers.forEach(NSNotificationCenter.defaultCenter::removeObserver)
        observers = emptyList()
    }
}
