package com.example.hastakalashop.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): LiveData<List<Sale>>

    @Query("SELECT itemName, COUNT(*) as count FROM sales GROUP BY itemName ORDER BY count DESC")
    fun getBestSellingItems(): LiveData<List<ItemCount>>

    @Query("SELECT color, COUNT(*) as count FROM sales GROUP BY color ORDER BY count DESC")
    fun getPopularColors(): LiveData<List<ColorCount>>

    @Query("SELECT SUM(price) FROM sales WHERE timestamp >= :startTime")
    fun getTotalIncomeSince(startTime: Long): LiveData<Double?>

    @Query("DELETE FROM sales")
    suspend fun deleteAllSales()
}

data class ItemCount(val itemName: String, val count: Int)
data class ColorCount(val color: String, val count: Int)
