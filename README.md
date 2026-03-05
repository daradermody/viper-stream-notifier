# Viper Stream Notifier

YouTube sends you a notification when Francis Higgins starts streaming, but it's not very noticeable, especially if your
notification volume is low. This app alerts you by vibrating and playing a sound using your ringtone volume so you'll always
know when he's live.

![App](images/app.jpg)

![Notification](images/notification.jpg)

## Installation

See [releases](https://github.com/daradermody/viper-stream-notifier/releases/) to download an Android APK. iOS is not supported.

## Special permissions

Be aware that this app needs permission to listen to *all* notifications you receive in order to reliably detect when Francis
starts streaming. It only looks for notifications from YouTube that mention his channel, but it unfortunately still needs to
be able to see all notifications to do that. No data is collected, shared, etc. You can verify this by looking at the
[source code](app/src/main/java/com/ca3/viperstreamnotifier/ViperStreamNotificationListenerService.kt)
and optionally building it yourself.