package com.yuyan.app

import android.app.Application
import com.yuyan.core.ai.provider.OpenAiProvider
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class YuyanApplication : Application() {

    @Inject lateinit var openAiProvider: OpenAiProvider

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // Configure LLM provider with Zhipu GLM
        openAiProvider.configure(
            apiKey = BuildConfig.ZHIPU_API_KEY,
            baseUrl = "https://open.bigmodel.cn/api/paas/v4",
        )
    }
}
