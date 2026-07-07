package androidx.compose.ui.platform

import androidx.compose.runtime.staticCompositionLocalOf

class Configuration {
    val orientation: Int = 2 // Hardcoded landscape for Desktop window layouts
}

object LocalConfiguration {
    val current: Configuration = Configuration()
}
