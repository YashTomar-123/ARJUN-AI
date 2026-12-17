package com.arjun.commandcentre.core

enum class AssistantMode {
    ONLINE, OFFLINE, MANUAL;

    companion object {
        fun fromStored(value: String?): AssistantMode =
            entries.firstOrNull { it.name == value } ?: MANUAL
    }
}
