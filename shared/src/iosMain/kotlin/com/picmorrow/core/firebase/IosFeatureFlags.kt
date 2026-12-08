package com.picmorrow.core.firebase

import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags

/** [FeatureFlags] backed by Swift's Remote Config; Swift fetches at launch, so [refresh] does nothing. */
class IosFeatureFlags(private val reader: IosRemoteFlagReader) : FeatureFlags {
    override fun isEnabled(flag: FeatureFlag): Boolean = reader.boolValue(flag.key, flag.defaultValue)

    override suspend fun refresh() = Unit
}
