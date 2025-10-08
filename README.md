# PaymentsApp (skeleton)
Минимальный Android проект (Kotlin + Jetpack Compose + Room + WorkManager).

Содержит:
- UI: Compose (Main screen + payments list)
- Room entities: Card, Payment
- Repository + ViewModel
- Worker: PaymentReminderWorker (WorkManager)
- Gradle build scripts (Kotlin DSL)

Как собрать:
1. Скачайте/распакуйте проект.
2. Откройте в Android Studio (Arctic Fox+ / Bumblebee+).
3. Дождитесь синхронизации Gradle.
4. Запустите на эмуляторе или устройстве API 24+.

Дальше:
- Добавьте экраны создания/редактирования платежа.
- Подключите шифрование БД если нужно (SQLCipher или EncryptedFile/EncryptedSharedPreferences).
- Реализуйте планирование уведомлений (WorkManager enqueue при создании платежа).
