package com.home.tapnest.domain.model

/**
 * A user-created smart-home automation that can later be associated with an NFC tag.
 * Google Home SDK types should stay inside the integration/data layer.
 */
data class Automation(
    val id: String,
    val name: String,
    val description: String? = null
)
