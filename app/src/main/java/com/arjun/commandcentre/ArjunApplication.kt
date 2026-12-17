package com.arjun.commandcentre

import android.app.Application

class ArjunApplication : Application() {
    val container: ArjunAppContainer by lazy { ArjunAppContainer(this) }
}
