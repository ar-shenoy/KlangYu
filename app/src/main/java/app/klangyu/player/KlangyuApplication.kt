package app.klangyu.player

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point.
 * Hilt root; later milestones add WorkManager configuration, device probe, etc.
 */
@HiltAndroidApp
class KlangyuApplication : Application()
