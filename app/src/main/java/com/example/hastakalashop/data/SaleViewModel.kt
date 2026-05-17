package com.example.hastakalashop.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SaleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SaleRepository
    val allSales: LiveData<List<Sale>>
    val bestSellers: LiveData<List<ItemCount>>
    val popularColors: LiveData<List<ColorCount>>

    init {
        val saleDao = AppDatabase.getDatabase(application).saleDao()
        repository = SaleRepository(saleDao)
        allSales = repository.allSales
        bestSellers = repository.bestSellers
        popularColors = repository.popularColors
    }

    fun insert(sale: Sale) = viewModelScope.launch {
        repository.insert(sale)
    }

    fun getTotalIncomeSince(startTime: Long): LiveData<Double?> {
        return repository.getTotalIncomeSince(startTime)
    }

    fun clearAllSales() = viewModelScope.launch {
        repository.deleteAllSales()
    }
}
