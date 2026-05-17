package com.example.hastakalashop.data

import androidx.lifecycle.LiveData

class SaleRepository(private val saleDao: SaleDao) {

    val allSales: LiveData<List<Sale>> = saleDao.getAllSales()
    val bestSellers: LiveData<List<ItemCount>> = saleDao.getBestSellingItems()
    val popularColors: LiveData<List<ColorCount>> = saleDao.getPopularColors()

    suspend fun insert(sale: Sale) {
        saleDao.insertSale(sale)
    }

    fun getTotalIncomeSince(startTime: Long): LiveData<Double?> {
        return saleDao.getTotalIncomeSince(startTime)
    }

    suspend fun deleteAllSales() {
        saleDao.deleteAllSales()
    }
}
