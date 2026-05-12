package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.model.TransactionHistoryItem
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TransactionHistoryViewModel : ViewModel() {

    private val pageSize = 20

    private val _items = MutableStateFlow<List<TransactionHistoryItem>>(emptyList())
    val items: StateFlow<List<TransactionHistoryItem>> = _items

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore

    private val _hasMore = MutableStateFlow(true)
    val hasMore: StateFlow<Boolean> = _hasMore

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var nextPage = 1

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            nextPage = 1
            try {
                val response = RetrofitClient.instance.getTransactionHistoryPage(page = 1, pageSize = pageSize)
                if (response.isSuccessful) {
                    val body = response.body()
                    _items.value = body?.results.orEmpty()
                    _hasMore.value = body?.hasMore == true
                    nextPage = 2
                } else {
                    _items.value = emptyList()
                    _hasMore.value = false
                    _error.value = "Could not load transaction history."
                }
            } catch (e: Exception) {
                _items.value = emptyList()
                _hasMore.value = false
                _error.value = "Connection failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMore() {
        if (_isLoading.value || _isLoadingMore.value || !_hasMore.value) return

        viewModelScope.launch {
            _isLoadingMore.value = true
            try {
                val response = RetrofitClient.instance.getTransactionHistoryPage(page = nextPage, pageSize = pageSize)
                if (response.isSuccessful) {
                    val body = response.body()
                    val newItems = body?.results.orEmpty()
                    _items.value = (_items.value + newItems).distinctBy { it.id }
                    _hasMore.value = body?.hasMore == true
                    if (newItems.isNotEmpty()) {
                        nextPage += 1
                    } else {
                        _hasMore.value = false
                    }
                } else {
                    _hasMore.value = false
                }
            } catch (_: Exception) {
            } finally {
                _isLoadingMore.value = false
            }
        }
    }
}
