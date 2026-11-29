package com.srap.wash

import android.app.Application
import android.content.Context
import com.srap.wash.logic.network.NetworkModule
import com.srap.wash.logic.repository.NetworkRepo
import com.srap.wash.module.AppModule

/**
 * 合并进宿主后，宿主不会实例化本类作为 Application。
 * 用一个真正的全局 Context 引用（由 wash 的 MainActivity.onCreate 注入）
 * 来支撑依赖 getSharedPreferences / applicationContext 的逻辑。
 */
object AppGlobal {
    @Volatile
    var context: Context? = null
        private set

    fun init(ctx: Context) {
        if (context == null) context = ctx.applicationContext ?: ctx
    }

    fun requireContext(): Context =
        context ?: throw IllegalStateException("AppGlobal not initialized")
}

val myApplication: MyApplication by lazy { MyApplication() }

class MyApplication : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        base?.let { AppGlobal.init(it) }
    }

    override fun getApplicationContext(): Context = AppGlobal.context ?: this

    override fun getBaseContext(): Context = AppGlobal.context ?: this

    val networkRepo: NetworkRepo by lazy {
        NetworkRepo(NetworkModule.provideUserService(NetworkModule.provideUserServiceRetrofit(NetworkModule.provideOkHttpClient())))
    }

    val elecBillRepo: com.srap.wash.module.IElecBillNetworkRepo? by lazy { AppModule.provideNetworkRepo() }
}
