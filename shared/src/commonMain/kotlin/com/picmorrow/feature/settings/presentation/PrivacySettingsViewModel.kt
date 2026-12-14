package com.picmorrow.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.core.privacy.TelemetryConsent
import com.picmorrow.feature.settings.domain.model.DataSharing
import com.picmorrow.feature.settings.domain.repository.DataSharingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The Privacy switches in Settings: saves the choice and applies it to Firebase straight away. */
class PrivacySettingsViewModel(
    private val repository: DataSharingRepository,
    private val consent: TelemetryConsent,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ViewModel() {
    val dataSharing: StateFlow<DataSharing> =
        repository.dataSharing.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopTimeoutMillis),
            initialValue = DataSharing(),
        )

    fun setUsageData(enabled: Boolean) = update { repository.setUsageData(enabled) }

    fun setCrashReports(enabled: Boolean) = update { repository.setCrashReports(enabled) }

    @Suppress("TooGenericExceptionCaught")
    private fun update(save: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                save()
                consent.apply(repository.dataSharing.first())
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // The switch flips back on its own, because it shows the stored value.
                Logger.withTag(LogTag).e(exception) { "Could not save the data sharing choice" }
                crashReporter.recordNonFatal(exception)
            }
        }
    }

    private companion object {
        const val StopTimeoutMillis = 5_000L
        const val LogTag = "PrivacySettings"
    }
}
