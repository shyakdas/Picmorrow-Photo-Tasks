@file:Suppress("MagicNumber") // Layout sizes in dp.

package com.picmorrow.feature.appupdate.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.force_update_body
import com.picmorrow.resources.force_update_button
import com.picmorrow.resources.force_update_no_store_link
import com.picmorrow.resources.force_update_title
import com.picmorrow.ui.accessibility.a11yHeading
import org.jetbrains.compose.resources.stringResource

/**
 * Blocks the app when this build is no longer supported (see CheckForceUpdateUseCase). There is no
 * way past it except updating; back leaves the app. With no [storeUrl] the button is replaced by a
 * hint to open the store.
 */
@Composable
fun ForceUpdateScreen(
    storeUrl: String?,
    modifier: Modifier = Modifier,
    onUpdateClick: () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(20.dp).size(40.dp),
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(Res.string.force_update_title),
                    modifier = Modifier.a11yHeading(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.force_update_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(32.dp))
                ForceUpdateAction(
                    storeUrl = storeUrl,
                    onOpenStore = { url ->
                        onUpdateClick()
                        uriHandler.openUri(url)
                    },
                )
            }
        }
    }
}

@Composable
private fun ForceUpdateAction(
    storeUrl: String?,
    onOpenStore: (String) -> Unit,
) {
    if (storeUrl != null) {
        Button(
            onClick = { onOpenStore(storeUrl) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(Res.string.force_update_button))
        }
    } else {
        Text(
            text = stringResource(Res.string.force_update_no_store_link),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
