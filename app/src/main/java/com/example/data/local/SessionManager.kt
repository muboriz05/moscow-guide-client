package com.example.data.local

import android.content.Context
import com.example.domain.model.User

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("moscow_guide_session", Context.MODE_PRIVATE)

    fun saveSession(user: User) {
        prefs.edit().apply {
            putString("KEY_EMAIL", user.email)
            putString("KEY_NAME", user.displayName)
            putString("KEY_REG_DATE", user.registrationDate)
            apply()
        }
    }

    fun getSession(): User? {
        val email = prefs.getString("KEY_EMAIL", null) ?: return null
        val name = prefs.getString("KEY_NAME", "Пользователь")!!
        val regDate = prefs.getString("KEY_REG_DATE", "30.05.2026")!!
        return User(email, name, regDate)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
