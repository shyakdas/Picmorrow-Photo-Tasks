@file:Suppress("MagicNumber") // Layout sizes in dp.

package com.picmorrow.feature.appupdate.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import com.picmorrow.resources.Res
import com.picmorrow.resources.soft_update_available
import com.picmorrow.resources.soft_update_downloaded
import com.picmorrow.resources.soft_update_later
import com.picmorrow.resources.soft_update_restart
import com.picmorrow.resources.soft_update_update
import org.jetbrains.compose.resources.stringResource

/**
 * A small card at the bottom of the screen that offers a newer version ([SoftUpdateState.Available])
 * or, on Android once Play has downloaded it, a restart to install it ([SoftUpdateState.ReadyToInstall]).
 * It never blocks the app: "Later" hides it until the next launch.
 */
@Composable
fun SoftUpdateBanner(
    state: SoftUpdateState,
    onUpdate: () -> Unit,
    onRestart: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    AnimatedVisibility(
        visible = state != SoftUpdateState.None,
        modifier = modifier,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
    ) {
        val readyToInstall = state == SoftUpdateState.ReadyToInstall
        Surface(
            modifier = Modifier.navigationBarsPadding().padding(16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.inverseSurface,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)) {
                Text(
                    text = stringResource(if (readyToInstall) DownloadedMessage else AvailableMessage),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                )
                SoftUpdateActions(
                    readyToInstall = readyToInstall,
                    onPrimary = {
                        if (readyToInstall) {
                            onRestart()
                        } else {
                            (state as? SoftUpdateState.Available)?.storeUrl?.let(uriHandler::openUri)
                            onUpdate()
                        }
                    },
                    onLater = onLater,
                )
            }
        }
    }
}

@Composable
private fun SoftUpdateActions(
    readyToInstall: Boolean,
    onPrimary: () -> Unit,
    onLater: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onLater) {
            Text(
                text = stringResource(Res.string.soft_update_later),
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
        Button(onClick = onPrimary) {
            Text(stringResource(if (readyToInstall) Res.string.soft_update_restart else Res.string.soft_update_update))
        }
    }
}

private val AvailableMessage = Res.string.soft_update_available
private val DownloadedMessage = Res.string.soft_update_downloaded
