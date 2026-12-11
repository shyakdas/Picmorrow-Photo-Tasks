package com.picmorrow.core.firebase

import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.core.experiments.Experiment

/** [FeatureFlags] backed by Swift's Remote Config; Swift fetches at launch, so [refresh] does nothing. */
class IosFeatureFlags(private val reader: IosRemoteFlagReader) : FeatureFlags {
    override fun isEnabled(flag: FeatureFlag): Boolean = reader.boolValue(flag.key, flag.defaultValue)

    override fun number(setting: RemoteNumber): Long = reader.longValue(setting.key, setting.defaultValue)

    override fun text(setting: RemoteText): String = reader.stringValue(setting.key, setting.defaultValue)

    override fun experimentValue(experiment: Experiment): String =
        reader.stringValue(experiment.key, experiment.control)

    override suspend fun refresh() = Unit
}
