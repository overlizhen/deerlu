package com.srap.wash.ui.washlist

import com.srap.wash.myApplication

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.srap.wash.logic.model.ReserveResponse
import com.srap.wash.module.IElecBillNetworkRepo
import kotlinx.coroutines.launch

class ElectricityViewModel(
    val networkRepo: IElecBillNetworkRepo? = myApplication.elecBillRepo,
) : ViewModel() {

    var data by mutableStateOf<ReserveResponse?>(null)
        private set

    init {
        fetchWashList()
    }

    private fun fetchWashList() {
        viewModelScope.launch {
            networkRepo?.getReserve()
                ?.collect { result ->
                    data = result.getOrNull()
                    if (com.srap.wash.BuildConfig.DEBUG) Log.i("TAG", "fetchWashList: ${result.isFailure} $data")
                }
        }
    }
}
