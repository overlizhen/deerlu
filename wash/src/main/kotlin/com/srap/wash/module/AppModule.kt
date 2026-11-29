package com.srap.wash.module

import android.util.Log

const val PROVIDER_CLASS = "com.srap.elecbill.module.ElecBillModule"

object AppModule {
    private var networkRepo: IElecBillNetworkRepo? = null

    fun provideNetworkRepo(): IElecBillNetworkRepo? {
        networkRepo?.let { return it }
        return try {
            val provider = Class.forName(PROVIDER_CLASS).kotlin.objectInstance as IElecBillNetworkRepo.Provider
            provider.get().also { networkRepo = it }
        } catch (e: ClassNotFoundException) {
            Log.w("TAG", "elecbill provider not bundled (optional feature disabled)")
            null
        } catch (e: Throwable) {
            Log.w("TAG", "elecbill provider init failed: " + e.javaClass.simpleName)
            null
        }
    }
}
