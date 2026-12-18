package com.miller.rateioconta

import android.app.Application
import com.miller.rateioconta.data.RateioDatabaseHelper
import com.miller.rateioconta.data.RateioRepository
import com.miller.rateioconta.data.RateioRepositorySQLite

class RateioApplication : Application() {
    val repository: RateioRepository by lazy { RateioRepositorySQLite(RateioDatabaseHelper(this)) }
}
