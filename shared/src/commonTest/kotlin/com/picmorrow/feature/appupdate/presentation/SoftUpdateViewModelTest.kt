package com.picmorrow.feature.appupdate.presentation

import com.picmorrow.feature.appupdate.domain.NoSoftUpdates
import com.picmorrow.feature.appupdate.domain.SoftUpdateController
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals

class SoftUpdateViewModelTest {
    @Test
    fun checksOnceOnStartAndForwardsEachChoice() {
        val controller = RecordingController()

        val viewModel = SoftUpdateViewModel(controller)
        viewModel.onUpdate()
        viewModel.onRestart()
        viewModel.onLater()

        assertEquals(listOf("check", "start", "complete", "dismiss"), controller.calls)
        assertEquals(SoftUpdateState.ReadyToInstall, viewModel.state.value)
    }

    @Test
    fun noSoftUpdatesNeverOffersAnything() {
        val viewModel = SoftUpdateViewModel(NoSoftUpdates)
        viewModel.onUpdate()
        viewModel.onRestart()
        viewModel.onLater()

        assertEquals(SoftUpdateState.None, viewModel.state.value)
    }

    private class RecordingController : SoftUpdateController {
        val calls = mutableListOf<String>()
        override val state = MutableStateFlow<SoftUpdateState>(SoftUpdateState.ReadyToInstall)

        override fun check() {
            calls += "check"
        }

        override fun startUpdate() {
            calls += "start"
        }

        override fun completeUpdate() {
            calls += "complete"
        }

        override fun dismiss() {
            calls += "dismiss"
        }
    }
}
