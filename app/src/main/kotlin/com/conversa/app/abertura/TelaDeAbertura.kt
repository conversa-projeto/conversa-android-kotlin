package com.conversa.app.abertura

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.conversa.app.R
import com.conversa.app.core.registro.resumoDoErro
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber

/** Trecho de entrada do `conversa_splash.json` (quadros 0–120, 2 s a 60 fps): termina no ícone parado. */
private const val MARCADOR_ENTRADA = "entrada"

/** Teto da abertura: se o Lottie não carregar ou travar, o app segue mesmo assim. */
private const val LIMITE_MS = 3_000L

/**
 * Tela de abertura, logo depois da splash do sistema (que só tem o fundo e o ícone da cabeça):
 * toca uma vez a entrada do ícone completo (`res/raw/conversa_splash.json`) sobre o fundo do tema
 * (claro ou escuro) e chama [aoTerminar]. Com as animações do sistema desligadas, o Lottie vai
 * direto ao último quadro e a abertura termina na hora.
 */
@Composable
fun TelaDeAbertura(aoTerminar: () -> Unit) {
    val resultado = rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.conversa_splash))
    val animacao = rememberLottieAnimatable()
    val terminar by rememberUpdatedState(aoTerminar)

    LaunchedEffect(Unit) {
        val inicio = SystemClock.elapsedRealtime()
        withTimeoutOrNull(LIMITE_MS) {
            val composicao =
                try {
                    resultado.await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    Timber.tag("Ciclo").w("Abertura sem a animação: %s", e.resumoDoErro())
                    null
                }
            if (composicao != null) {
                val clip = if (composicao.getMarker(MARCADOR_ENTRADA) != null) LottieClipSpec.Marker(MARCADOR_ENTRADA) else null
                animacao.animate(composicao, clipSpec = clip)
            }
        }
        Timber.tag("Ciclo").i("Abertura: %d ms", SystemClock.elapsedRealtime() - inicio)
        terminar()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        LottieAnimation(
            composition = resultado.value,
            progress = { animacao.progress },
            modifier = Modifier.size(240.dp),
        )
    }
}
