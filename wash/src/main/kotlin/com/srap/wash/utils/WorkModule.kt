package com.srap.wash.utils

import android.content.Context
import androidx.work.WorkManager

object WorkModule {

    fun provideWorkManager(context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }
}
