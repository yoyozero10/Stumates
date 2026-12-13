package com.aistudyloop

import android.app.Application
import com.aistudyloop.di.AppContainer

class StudyLoopApplication : Application() {
    val container by lazy { AppContainer(this) }
}
