package com.nadeem.kfcapp.data.repository

import android.content.Context
import com.nadeem.kfcapp.data.local.UserDao
import com.nadeem.kfcapp.data.model.User

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class UserRepository(
    private val userDao: UserDao,
    context: Context
) {
    private val prefs = context.applicationContext
        .getSharedPreferences("kfc_session", Context.MODE_PRIVATE)

    suspend fun signup(name: String, email: String, phone: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        if (userDao.findByEmail(normalizedEmail) != null) {
            return AuthResult.Error("An account with this email already exists")
        }
        val newId = userDao.insert(
            User(name = name.trim(), email = normalizedEmail, phone = phone.trim(), password = password)
        ).toInt()
        val user = userDao.findById(newId)!!
        saveSession(user.id)
        return AuthResult.Success(user)
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = userDao.findByEmail(email.trim().lowercase())
            ?: return AuthResult.Error("No account found with this email")
        if (user.password != password) {
            return AuthResult.Error("Incorrect password")
        }
        saveSession(user.id)
        return AuthResult.Success(user)
    }

    suspend fun currentUser(): User? {
        val id = prefs.getInt(KEY_USER_ID, -1)
        if (id == -1) return null
        return userDao.findById(id)
    }

    fun logout() {
        prefs.edit().remove(KEY_USER_ID).apply()
    }

    private fun saveSession(userId: Int) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply()
    }

    companion object {
        private const val KEY_USER_ID = "logged_in_user_id"
    }
}
