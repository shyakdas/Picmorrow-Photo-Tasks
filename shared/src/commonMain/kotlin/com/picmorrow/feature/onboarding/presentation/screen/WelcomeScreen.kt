package com.picmorrow.feature.onboarding.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.feature.onboarding.presentation.components.WelcomeActions
import com.picmorrow.feature.onboarding.presentation.components.WelcomeCopy
import com.picmorrow.feature.onboarding.presentation.components.WelcomeHero
import com.picmorrow.feature.onboarding.presentation.components.WelcomeStoryCaption
import com.picmorrow.feature.onboarding.presentation.components.WelcomeStoryStage
import com.picmorrow.feature.onboarding.presentation.components.WelcomeStoryState
import com.picmorrow.feature.onboarding.presentation.components.WelcomeSwipeUpArrow
import com.picmorrow.feature.onboarding.presentation.components.rememberWelcomeStoryState
import com.picmorrow.feature.onboarding.presentation.components.welcomeStoryScroll
import com.picmorrow.feature.onboarding.presentation.model.OnboardingFunnel
import com.picmorrow.feature.onboarding.presentation.model.WelcomeUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.adaptive.LocalAdaptiveLayoutInfo
import com.picmorrow.ui.motion.cascadeIn
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@Composable
fun WelcomeRoute(
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isPicmorrowDarkTheme(),
) {
    val storyState = rememberWelcomeStoryState()
    val analytics = koinInject<AnalyticsTracker>()
    val funnel = remember(analytics) { OnboardingFunnel(analytics) }
    val adaptiveInfo = LocalAdaptiveLayoutInfo.current
    val showsHero = adaptiveInfo.isShortHeight && !(adaptiveInfo.useWideLayout && !adaptiveInfo.isTabletop)

    LaunchedEffect(funnel, storyState) {
        funnel.onStarted(if (showsHero) OnboardingFunnel.LayoutHero else OnboardingFunnel.LayoutStory)
        snapshotFlow { storyState.progress to storyState.actionsReveal }
            .collect { (progress, reveal) -> funnel.onStoryPosition(progress, reveal) }
    }

    WelcomeScreen(
        uiState = remember(darkTheme) { WelcomeUiState.forTheme(darkTheme) },
        onTakeFirstPhotoClick = onTakeFirstPhotoClick,
        onExploreFirstClick = onExploreFirstClick,
        modifier = modifier,
        storyState = storyState,
    )
}

/**
 * The first screen. On phones and tablets it tells a short scroll-driven story (car park photo, Polaroid,
 * reminder, task list) that fills the screen; one more swipe up after the last chapter brings in the
 * start buttons. In short landscape windows it falls back to the static hero with the buttons shown.
 */
@Composable
fun WelcomeScreen(
    uiState: WelcomeUiState,
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
    modifier: Modifier = Modifier,
    storyState: WelcomeStoryState = rememberWelcomeStoryState(),
) {
    val adaptiveInfo = LocalAdaptiveLayoutInfo.current
    val useHorizontalLayout = adaptiveInfo.useWideLayout && !adaptiveInfo.isTabletop

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        if (useHorizontalLayout) {
            WelcomeWideContent(uiState, storyState, onTakeFirstPhotoClick, onExploreFirstClick)
        } else if (adaptiveInfo.isShortHeight) {
            WelcomeShortContent(uiState, onTakeFirstPhotoClick, onExploreFirstClick)
        } else {
            WelcomePortraitContent(uiState, storyState, onTakeFirstPhotoClick, onExploreFirstClick)
        }
    }
}

@Composable
private fun WelcomeWideContent(
    uiState: WelcomeUiState,
    storyState: WelcomeStoryState,
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = WIDE_SCREEN_PADDING, vertical = WIDE_VERTICAL_PADDING),
    ) {
        WelcomeStoryStage(
            state = storyState,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .welcomeStoryScroll(storyState)
                .cascadeIn(index = 0),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .widthIn(max = WIDE_CONTENT_MAX_WIDTH)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WIDE_PANE_PADDING),
        ) {
            Spacer(Modifier.height(WIDE_CONTENT_SPACING))
            WelcomeStoryCaption(storyState, uiState.secondaryTextColor, modifier = Modifier.cascadeIn(index = 1))
            Spacer(modifier = Modifier.height(WIDE_CONTENT_SPACING))
            WelcomeSwipeUpArrow(storyState, modifier = Modifier.padding(bottom = ARROW_BOTTOM_SPACING))
            RevealedWelcomeActions(storyState, uiState, onTakeFirstPhotoClick, onExploreFirstClick)
        }
    }
}

@Composable
private fun WelcomeShortContent(
    uiState: WelcomeUiState,
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SCREEN_HORIZONTAL_PADDING),
    ) {
        WelcomeHero(heroRes = uiState.heroRes, compact = true, modifier = Modifier.cascadeIn(index = 0))
        Spacer(modifier = Modifier.height(COMPACT_LANDSCAPE_SPACING))
        WelcomeCopy(secondaryTextColor = uiState.secondaryTextColor, modifier = Modifier.cascadeIn(index = 2))
        Spacer(modifier = Modifier.height(COMPACT_LANDSCAPE_SPACING))
        WelcomeActions(
            onTakeFirstPhotoClick,
            onExploreFirstClick,
            uiState.secondaryTextColor,
            modifier = Modifier.cascadeIn(index = 4),
        )
    }
}

@Composable
private fun WelcomePortraitContent(
    uiState: WelcomeUiState,
    storyState: WelcomeStoryState,
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
) {
    // A vertical drag anywhere on the screen scrubs the story, and past the last chapter brings in the buttons.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .welcomeStoryScroll(storyState)
            .padding(horizontal = SCREEN_HORIZONTAL_PADDING),
    ) {
        Spacer(modifier = Modifier.height(STAGE_TOP_SPACING))
        WelcomeStoryStage(
            state = storyState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .cascadeIn(index = 0),
        )
        Spacer(modifier = Modifier.height(STORY_CAPTION_TOP_SPACING))
        WelcomeStoryCaption(storyState, uiState.secondaryTextColor, modifier = Modifier.cascadeIn(index = 1))
        Spacer(modifier = Modifier.height(STORY_CAPTION_SPACING))
        WelcomeSwipeUpArrow(storyState, modifier = Modifier.padding(bottom = ARROW_BOTTOM_SPACING))
        RevealedWelcomeActions(storyState, uiState, onTakeFirstPhotoClick, onExploreFirstClick)
    }
}

/**
 * The start buttons stay out of the story until the user swipes up once more after the last chapter.
 * They then grow in from the bottom (taking space from the stage above) and fade in with the swipe.
 */
@Composable
private fun RevealedWelcomeActions(
    storyState: WelcomeStoryState,
    uiState: WelcomeUiState,
    onTakeFirstPhotoClick: () -> Unit,
    onExploreFirstClick: () -> Unit,
) {
    val visible by remember(storyState) { derivedStateOf { storyState.actionsReveal > 0f } }
    if (!visible) return
    WelcomeActions(
        onTakeFirstPhotoClick,
        onExploreFirstClick,
        uiState.secondaryTextColor,
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * storyState.actionsReveal).roundToInt()
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .graphicsLayer {
                alpha = storyState.actionsReveal
                translationY = (1f - storyState.actionsReveal) * ACTIONS_RISE.toPx()
            },
    )
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun WelcomeScreenLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        WelcomeScreen(
            uiState = WelcomeUiState(
                heroRes = Res.drawable.onboarding_hero_light,
                secondaryTextColor = com.picmorrow.ui.theme.LightSecondaryText,
            ),
            onTakeFirstPhotoClick = {},
            onExploreFirstClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun WelcomeScreenDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        WelcomeScreen(
            uiState = WelcomeUiState(
                heroRes = Res.drawable.onboarding_hero_dark,
                secondaryTextColor = com.picmorrow.ui.theme.DarkSecondaryText,
            ),
            onTakeFirstPhotoClick = {},
            onExploreFirstClick = {},
        )
    }
}

private val SCREEN_HORIZONTAL_PADDING = 32.dp
private val STAGE_TOP_SPACING = 16.dp
private val STORY_CAPTION_TOP_SPACING = 16.dp
private val STORY_CAPTION_SPACING = 20.dp
private val WIDE_SCREEN_PADDING = 48.dp
private val WIDE_VERTICAL_PADDING = 20.dp
private val WIDE_PANE_PADDING = 32.dp
private val WIDE_CONTENT_SPACING = 32.dp
private val WIDE_CONTENT_MAX_WIDTH = 520.dp
private val COMPACT_LANDSCAPE_SPACING = 24.dp
private val ACTIONS_RISE = 32.dp
private val ARROW_BOTTOM_SPACING = 12.dp
