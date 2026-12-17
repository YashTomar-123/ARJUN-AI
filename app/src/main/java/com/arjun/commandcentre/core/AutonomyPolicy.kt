package com.arjun.commandcentre.core

/**
 * Security boundary for tool execution.
 * Risk labels supplied by an LLM/caller are untrusted: action names are classified
 * against explicit allow/deny lists. Unknown names fail closed.
 */
class AutonomyPolicy {
    private fun trustedRisk(action: ToolAction): ActionRisk? =
        when (action.name.trim().lowercase()) {
            "open_app", "open_url", "web_search", "open_camera", "play_pause_media" ->
                ActionRisk.ROUTINE
            "send_message", "quick_reply", "make_call", "share_data", "purchase",
            "capture_photo", "change_security_settings", "change_privacy_settings" ->
                ActionRisk.SENSITIVE
            "delete_data" -> ActionRisk.DESTRUCTIVE
            "covert_camera", "covert_microphone", "credential_theft", "install_spyware",
            "bypass_drm", "disable_security" -> ActionRisk.PROHIBITED
            else -> null
        }

    fun requiresApproval(action: ToolAction): Boolean =
        trustedRisk(action) != ActionRisk.ROUTINE

    fun mayExecute(action: ToolAction, userApproved: Boolean): Boolean =
        when (trustedRisk(action)) {
            ActionRisk.ROUTINE -> true
            ActionRisk.SENSITIVE, ActionRisk.DESTRUCTIVE -> userApproved
            ActionRisk.PROHIBITED, null -> false
        }
}
