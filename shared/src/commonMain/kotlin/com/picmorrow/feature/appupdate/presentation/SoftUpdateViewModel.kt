package com.picmorrow.feature.appupdate.presentation

import androidx.lifecycle.ViewModel
import com.picmorrow.feature.appupdate.domain.SoftUpdateController
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import kotlinx.coroutines.flow.StateFlow

/** Drives the "new version" banner: checks once per launch and forwards the user's choice. */
class SoftUpdateViewModel(private val controller: SoftUpdateController) : ViewModel() {
    val state: StateFlow<SoftUpdateState> = controller.state

    init {
        controller.check()
    }

    fun onUpdate() = controller.startUpdate()

    fun onRestart() = controller.completeUpdate()

    fun onLater() = controller.dismiss()
}
