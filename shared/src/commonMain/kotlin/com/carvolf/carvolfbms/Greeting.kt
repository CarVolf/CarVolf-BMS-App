package com.carvolf.carvolfbms

class Greeting(private val platform: Platform = getPlatform()) {
    fun greet(): String = "CarVolf BMS on ${platform.name}"
}
