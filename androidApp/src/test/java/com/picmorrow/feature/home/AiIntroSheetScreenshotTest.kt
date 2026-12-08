package com.picmorrow.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.picmorrow.feature.home.presentation.components.AiIntroSheetContent
import com.picmorrow.feature.home.presentation.model.homeColors
import com.picmorrow.testing.stillSnapshot
import com.picmorrow.ui.theme.PicmorrowTheme
import org.junit.Rule
import org.junit.Test

class AiIntroSheetScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun aiIntroSheet_light() {
        paparazzi.stillSnapshot { AiIntroSheetSnapshot(darkTheme = false) }
    }

    @Test
    fun aiIntroSheet_dark() {
        paparazzi.stillSnapshot { AiIntroSheetSnapshot(darkTheme = true) }
    }
}

@Composable
private fun AiIntroSheetSnapshot(darkTheme: Boolean) {
    PicmorrowTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (darkTheme) Color(0xFF111111) else Color(0xFF999999)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(32.dp))
                    AiIntroSheetContent(accent = homeColors(darkTheme).aiAccent, onGotIt = {})
                }
            }
        }
    }
}
