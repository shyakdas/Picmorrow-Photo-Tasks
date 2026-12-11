@file:Suppress("MagicNumber") // Layout sizes in dp.

package com.picmorrow.feature.announcement.presentation.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.announcement.domain.Announcement
import com.picmorrow.feature.announcement.domain.AnnouncementLevel
import com.picmorrow.resources.Res
import com.picmorrow.resources.announcement_dismiss
import com.picmorrow.resources.announcement_learn_more
import org.jetbrains.compose.resources.stringResource

/**
 * A card at the bottom of the screen with a message from the team (outages, news), set in Remote
 * Config. A warning uses the error colors. The close button hides that announcement for good.
 *
 * @param padForNavigationBar false when another banner below it already keeps clear of the system bar.
 */
@Composable
fun AnnouncementBanner(
    announcement: Announcement?,
    onLinkOpened: (Announcement) -> Unit,
    onDismiss: (Announcement) -> Unit,
    modifier: Modifier = Modifier,
    padForNavigationBar: Boolean = true,
) {
    // Keeps the last announcement on screen while the banner slides away.
    var shown by remember { mutableStateOf(announcement) }
    if (announcement != null) shown = announcement
    AnimatedVisibility(
        visible = announcement != null,
        modifier = modifier,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
    ) {
        shown?.let { current ->
            AnnouncementCard(
                announcement = current,
                onLinkOpened = onLinkOpened,
                onDismiss = onDismiss,
                modifier = if (padForNavigationBar) Modifier.navigationBarsPadding() else Modifier,
            )
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onLinkOpened: (Announcement) -> Unit,
    onDismiss: (Announcement) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val warning = announcement.level == AnnouncementLevel.Warning
    val colors = MaterialTheme.colorScheme
    val container = if (warning) colors.errorContainer else colors.inverseSurface
    val content = if (warning) colors.onErrorContainer else colors.inverseOnSurface
    Surface(
        modifier = modifier.padding(16.dp).widthIn(max = 520.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = container,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = announcement.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = content,
                    modifier = Modifier.weight(1f).padding(top = 8.dp, bottom = 8.dp),
                )
                IconButton(onClick = { onDismiss(announcement) }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(Res.string.announcement_dismiss),
                        tint = content,
                    )
                }
            }
            announcement.link?.let { link ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = {
                            uriHandler.openUri(link.url)
                            onLinkOpened(announcement)
                        },
                    ) {
                        Text(
                            text = link.label ?: stringResource(Res.string.announcement_learn_more),
                            color = if (warning) content else colors.inversePrimary,
                        )
                    }
                }
            }
        }
    }
}
