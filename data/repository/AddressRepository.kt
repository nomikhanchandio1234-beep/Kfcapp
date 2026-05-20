package com.nadeem.kfcapp.data.repository

import com.nadeem.kfcapp.data.local.AddressDao
import com.nadeem.kfcapp.data.model.Address
import kotlinx.coroutines.flow.Flow

class AddressRepository(private val dao: AddressDao) {

    fun getAddressesForUser(userId: Int): Flow<List<Address>> = dao.getAddressesForUser(userId)

    suspend fun getById(id: Int): Address? = dao.getById(id)

    suspend fun getDefault(userId: Int): Address? = dao.getDefaultForUser(userId)

    suspend fun save(address: Address): Int {
        if (address.isDefault) dao.clearDefaults(address.userId)
        return if (address.id == 0) {
            dao.insert(address).toInt()
        } else {
            dao.update(address)
            address.id
        }
    }

    suspend fun delete(address: Address) = dao.delete(address)

    suspend fun setDefault(userId: Int, addressId: Int) {
        dao.clearDefaults(userId)
        dao.setDefault(addressId)
    }
}
