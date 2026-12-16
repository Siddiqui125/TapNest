package com.home.tapnest.data.repository

import com.home.tapnest.domain.model.Automation
import com.home.tapnest.domain.repository.AutomationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Temporary implementation used until Google Home and persistence are added. */
class InMemoryAutomationRepository : AutomationRepository {
    private val automations = MutableStateFlow<List<Automation>>(emptyList())

    override fun observeAutomations(): Flow<List<Automation>> = automations
}
