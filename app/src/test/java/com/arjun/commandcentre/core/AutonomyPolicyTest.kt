package com.arjun.commandcentre.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutonomyPolicyTest {
    private val policy = AutonomyPolicy()

    @Test fun routineActionsCanRunWithoutApproval() {
        val action = ToolAction("1", "open_app", "Open an app", ActionRisk.ROUTINE)
        assertFalse(policy.requiresApproval(action))
        assertTrue(policy.mayExecute(action, userApproved = false))
    }

    @Test fun sensitiveActionsRequireApproval() {
        val action = ToolAction("2", "send_message", "Send a message", ActionRisk.SENSITIVE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = false))
        assertTrue(policy.mayExecute(action, userApproved = true))
    }

    @Test fun destructiveActionsRequireApproval() {
        val action = ToolAction("3", "delete_data", "Delete data", ActionRisk.DESTRUCTIVE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = false))
        assertTrue(policy.mayExecute(action, userApproved = true))
    }

    @Test fun prohibitedActionsNeverRun() {
        val action = ToolAction("4", "blocked", "Prohibited action", ActionRisk.PROHIBITED)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = true))
    }
}
