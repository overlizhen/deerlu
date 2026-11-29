package com.srap.wash.ui.goodsdetail

import com.srap.wash.myApplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.srap.wash.logic.GoodsDetailCache
import com.srap.wash.logic.model.GoodsDetailsResponse
import com.srap.wash.logic.repository.NetworkRepo
import com.srap.wash.logic.state.LoadingState
import com.srap.wash.ui.base.BaseViewModel
import com.srap.wash.utils.ToastUtil
import kotlinx.coroutines.launch

class GoodsDetailViewModel constructor(
        val goodsId: Int,
    networkRepo: NetworkRepo = myApplication.networkRepo,
) : BaseViewModel(networkRepo) {
    private val TAG = javaClass.simpleName

    var data by mutableStateOf<GoodsDetailsResponse.Data?>(GoodsDetailCache.get(goodsId))
        private set

    init {
        fetchGoodsDetail()
    }


    private fun fetchGoodsDetail() {
        viewModelScope.launch {
            networkRepo.getGoodsDetails(goodsId)
                .collect { state ->
                    when (state) {
                        is LoadingState.Error -> {
                            if (data == null) ToastUtil.show("[$TAG] ${state.errMsg}")
                        }
                        is LoadingState.Success -> {
                            state.response?.let {
                                GoodsDetailCache.put(goodsId, it)
                                data = it
                            }
                        }
                    }
                }
        }
    }
}
