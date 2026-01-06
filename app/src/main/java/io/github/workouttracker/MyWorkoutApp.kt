package io.github.workouttracker

import android.app.Application
import io.github.workouttracker.di.AppContainer

class MyWorkoutApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
