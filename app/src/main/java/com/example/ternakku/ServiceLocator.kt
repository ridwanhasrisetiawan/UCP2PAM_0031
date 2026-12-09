package com.example.ternakku

import android.content.Context
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/**
 * Service locator sederhana: satu tempat untuk membuat ApiService,
 * SessionManager, dan repository. Dipanggil sekali dari MainActivity.
 */
object ServiceLocator {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiService: ApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var hewanRepository: HewanRepository
        private set

    fun init(context: Context) {
        if (::sessionManager.isInitialized) return

        val appContext = context.applicationContext
        sessionManager = SessionManager(appContext)
        apiService = ApiClient.create()
        authRepository = AuthRepository(apiService, sessionManager)
        hewanRepository = HewanRepository(apiService)
    }
}
