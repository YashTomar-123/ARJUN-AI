package com.arjun.commandcentre.core

/** Unknown actions must be classified as sensitive; policy fails closed. */
class AutonomyPolicy {
    fun requiresApproval(action: ToolAction): Boolean = when (action.risk) {
        ActionRisk.ROUTINE -> false
        ActionRisk.SENSITIVE, ActionRisk.DESTRUCTIVE, ActionRisk.PROHIBITED -> true
    }

    fun mayExecute(action: ToolAction, userApproved: Boolean): Boolean = when (action.risk) {
        ActionRisk.ROUTINE -> true
        ActionRisk.SENSITIVE, ActionRisk.DESTRUCTIVE -> userApproved
        ActionRisk.PROHIBITED -> false
    }
}
