package com.arjun.commandcentre.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutonomyPolicyTest {
    private val policy = AutonomyPolicy()

    @Test fun allowlistedRoutineActionRunsWithoutApproval() {
        val action = ToolAction("1", "open_app", "Open an app", ActionRisk.ROUTINE)
        assertFalse(policy.requiresApproval(action))
        assertTrue(policy.mayExecute(action, userApproved = false))
    }

    @Test fun callerCannotDowngradeSensitiveActionToRoutine() {
        val action = ToolAction("2", "send_message", "Send a message", ActionRisk.ROUTINE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = false))
        assertTrue(policy.mayExecute(action, userApproved = true))
    }

    @Test fun destructiveActionRequiresApproval() {
        val action = ToolAction("3", "delete_data", "Delete data", ActionRisk.ROUTINE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = false))
        assertTrue(policy.mayExecute(action, userApproved = true))
    }

    @Test fun prohibitedActionNeverRunsEvenWhenApproved() {
        val action = ToolAction("4", "covert_camera", "Hidden camera capture", ActionRisk.ROUTINE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = true))
    }

    @Test fun unknownActionFailsClosedEvenIfCallerLabelsItRoutine() {
        val action = ToolAction("5", "unregistered_tool", "Unknown action", ActionRisk.ROUTINE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = true))
    }

    @Test fun photoCaptureRequiresApproval() {
        val action = ToolAction("6", "capture_photo", "Capture photo", ActionRisk.ROUTINE)
        assertTrue(policy.requiresApproval(action))
        assertFalse(policy.mayExecute(action, userApproved = false))
    }
}
