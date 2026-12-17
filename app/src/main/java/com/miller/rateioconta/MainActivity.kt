package com.miller.rateioconta

import android.os.Bundle
import android.util.Log
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.miller.rateioconta.ui.RateioApp
import com.miller.rateioconta.ui.theme.RateioContaTheme

/**
 * Activity única do aplicativo. Os métodos do ciclo de vida são registrados no Logcat (tag
 * "CicloDeVida"); cada tela recarrega seus dados do SQLite ao voltar para o estado RESUMED e os
 * ViewModels preservam o estado em mudanças de configuração, como a rotação da tela.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registrar("onCreate (estado salvo: ${savedInstanceState != null})")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val repository = (application as RateioApplication).repository
        setContent {
            RateioContaTheme {
                RateioApp(repository)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        registrar("onStart")
    }

    override fun onResume() {
        super.onResume()
        registrar("onResume")
    }

    override fun onPause() {
        registrar("onPause")
        super.onPause()
    }

    override fun onStop() {
        registrar("onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        registrar("onRestart")
    }

    override fun onDestroy() {
        registrar("onDestroy")
        super.onDestroy()
    }

    private fun registrar(evento: String) {
        Log.d(TAG, evento)
    }

    private companion object {
        const val TAG = "CicloDeVida"
    }
}
