package com.srap.wash.logic

import com.srap.wash.logic.model.GoodsDetailsResponse

/**
 * 商品详情内存缓存：宿主首页/扫码点击洗衣机时，先用列表已有信息占位并预取详情，
 * 详情页打开时直接命中缓存，避免"点进去先转圈"。
 * 只按 goodsId 缓存最近若干条，简单 LRU。
 */
object GoodsDetailCache {
    private const val MAX = 16
    private val map = object : LinkedHashMap<Int, GoodsDetailsResponse.Data>(MAX, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, GoodsDetailsResponse.Data>?) =
            size > MAX
    }

    @Synchronized
    fun get(goodsId: Int): GoodsDetailsResponse.Data? = map[goodsId]

    @Synchronized
    fun put(goodsId: Int, data: GoodsDetailsResponse.Data) {
        map[goodsId] = data
    }
}
