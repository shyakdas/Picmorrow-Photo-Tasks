package com.picmorrow.feature.home.domain.repository

import kotlinx.coroutines.flow.Flow

/** Remembers whether the one-time "AI is on" introduction has been shown. */
interface AiIntroRepository {
    val introSeen: Flow<Boolean>

    suspend fun markIntroSeen()
}
