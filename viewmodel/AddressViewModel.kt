package com.nadeem.kfcapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadeem.kfcapp.data.model.Address
import com.nadeem.kfcapp.data.repository.AddressRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AddressViewModel(private val repository: AddressRepository) : ViewModel() {

    private val _userId = MutableStateFlow<Int?>(null)

    val addresses: StateFlow<List<Address>> = _userId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.getAddressesForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedAddressId = MutableStateFlow<Int?>(null)
    val selectedAddressId: StateFlow<Int?> = _selectedAddressId

    fun setUser(userId: Int?) {
        _userId.value = userId
        if (userId == null) _selectedAddressId.value = null
        else viewModelScope.launch {
            if (_selectedAddressId.value == null) {
                _selectedAddressId.value = repository.getDefault(userId)?.id
            }
        }
    }

    fun selectAddress(id: Int) { _selectedAddressId.value = id }

    fun selectedAddress(): Address? =
        addresses.value.firstOrNull { it.id == _selectedAddressId.value }

    fun save(address: Address, onSaved: (Int) -> Unit) {
        viewModelScope.launch {
            val id = repository.save(address)
            _selectedAddressId.value = id
            onSaved(id)
        }
    }

    fun delete(address: Address) {
        viewModelScope.launch {
            repository.delete(address)
            if (_selectedAddressId.value == address.id) _selectedAddressId.value = null
        }
    }

    fun setDefault(address: Address) {
        viewModelScope.launch { repository.setDefault(address.userId, address.id) }
    }

    class Factory(private val repository: AddressRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddressViewModel(repository) as T
        }
    }
}
