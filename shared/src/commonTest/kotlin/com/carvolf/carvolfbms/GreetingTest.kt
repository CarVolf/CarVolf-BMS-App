package com.carvolf.carvolfbms

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {
    private val fake = object : Platform { override val name = "Test" }

    @Test
    fun greetIncludesPlatformName() {
        assertEquals("CarVolf BMS on Test", Greeting(fake).greet())
    }
}
