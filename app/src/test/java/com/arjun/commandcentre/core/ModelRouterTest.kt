package com.arjun.commandcentre.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelRouterTest {
    private class FakeModel(
        private val available: Boolean = true,
        private val answer: String = "test reply",
        private val failure: Exception? = null
    ) : AiModel {
        override suspend fun isAvailable(): Boolean = available
        override suspend fun generate(prompt: String): String {
            failure?.let { throw it }
            return answer
        }
    }

    @Test fun onlineModelIsUsedWhenAllowed() = runBlocking {
        val router = ModelRouter(FakeModel(answer = "online"), FakeModel(answer = "local"))
        assertEquals("online" to ModelSource.ONLINE, router.respond("hello", true))
    }

    @Test fun offlineRouteDoesNotCallOnlineModel() = runBlocking {
        val online = FakeModel(failure = IllegalStateException("must not run"))
        val router = ModelRouter(online, FakeModel(answer = "local"))
        assertEquals("local" to ModelSource.ON_DEVICE, router.respond("hello", false))
    }

    @Test fun providerFailureFallsBackToDeviceModel() = runBlocking {
        val router = ModelRouter(
            FakeModel(failure = IllegalStateException("network down")),
            FakeModel(answer = "local")
        )
        assertEquals("local" to ModelSource.ON_DEVICE, router.respond("hello", true))
    }

    @Test(expected = CancellationException::class)
    fun coroutineCancellationIsNotSwallowed() = runBlocking {
        val router = ModelRouter(
            FakeModel(failure = CancellationException("cancel")),
            FakeModel(answer = "local")
        )
        router.respond("hello", true)
        Unit
    }

    @Test fun missingModelsReturnExplicitFallback() = runBlocking {
        val router = ModelRouter(null, null)
        assertEquals(ModelSource.OFFLINE_FALLBACK, router.respond("hello", true).second)
    }
}
