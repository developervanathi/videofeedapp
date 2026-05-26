package com.example.vanathiinterviewtask

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. Hilt uses this as the component root for dependency injection.
 */
@HiltAndroidApp
class VideoFeedApplication : Application()