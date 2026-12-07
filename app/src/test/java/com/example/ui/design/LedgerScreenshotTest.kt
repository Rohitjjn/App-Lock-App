package com.example.ui.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.ui.AppItem
import com.example.ui.AppLibraryLedgerPreview
import com.example.ui.ProtectionIllustration
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Design screenshots for the ledger restyle. These do not assert pixels; they
 * record what the two key surfaces look like so a reviewer can open the PNGs
 * without an emulator.
 *
 *   ./gradlew :app:recordRoborazziDebug \
 *     --tests "com.example.ui.design.LedgerScreenshotTest"
 *
 * Images land in app/build/outputs/roborazzi/.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class LedgerScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val sampleApps = listOf(
        AppItem("com.android.chrome", "Chrome", true),
        AppItem("com.whatsapp", "WhatsApp", true),
        AppItem("com.android.gallery3d", "Gallery", false),
        AppItem("com.example.notes", "Notes", false)
    )

    @Test
    fun appLibraryLedgerLight() {
        compose.setContent {
            MyApplicationTheme(darkTheme = false, accentColorHex = "Default") {
                AppLibraryLedgerPreview(
                    items = sampleApps,
                    lockedCount = 2,
                    shieldOn = true
                )
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/ledger-app-library-light.png")
    }

    @Test
    fun appLibraryLedgerDark() {
        compose.setContent {
            MyApplicationTheme(darkTheme = true, accentColorHex = "Default") {
                AppLibraryLedgerPreview(
                    items = sampleApps,
                    lockedCount = 2,
                    shieldOn = false
                )
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/ledger-app-library-dark.png")
    }

    @Test
    fun keyholePlateLight() {
        compose.setContent {
            MyApplicationTheme(darkTheme = false, accentColorHex = "Default") {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    ProtectionIllustration(modifier = Modifier.size(160.dp))
                }
            }
        }
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/ledger-keyhole-light.png")
    }
}
