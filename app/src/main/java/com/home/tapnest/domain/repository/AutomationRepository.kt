package com.home.tapnest.domain.repository

import com.home.tapnest.domain.model.Automation
import kotlinx.coroutines.flow.Flow

/** Source of TapNest automations, independent of Google Home SDK types. */
interface AutomationRepository {
    fun observeAutomations(): Flow<List<Automation>>
}
