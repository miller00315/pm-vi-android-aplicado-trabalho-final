package com.miller.rateioconta

import android.app.Application
import com.miller.rateioconta.data.RateioDatabaseHelper
import com.miller.rateioconta.data.RateioRepository

class RateioApplication : Application() {
    val repository: RateioRepository by lazy { RateioRepository(RateioDatabaseHelper(this)) }
}
