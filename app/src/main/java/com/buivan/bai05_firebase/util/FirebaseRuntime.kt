package com.buivan.bai05_firebase.util

object FirebaseRuntime {
    var isInitialized: Boolean = false

    const val NOT_CONFIGURED_MESSAGE: String =
        "Firebase chưa được cấu hình. Hãy thêm google-services.json đúng package com.buivan.bai05_firebase rồi build lại."
}
