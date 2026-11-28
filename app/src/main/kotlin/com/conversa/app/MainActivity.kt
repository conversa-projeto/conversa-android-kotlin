package com.conversa.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.conversa.app.abertura.TelaDeAbertura
import com.conversa.app.core.data.presenca.UsoDoApp
import com.conversa.app.core.data.sistema.SistemaRepositorio
import com.conversa.app.core.model.PermissoesDeUso
import com.conversa.app.core.model.PreferenciaTema
import com.conversa.app.core.ui.componentes.AreaDeAvisos
import com.conversa.app.core.ui.componentes.LocalPermissoesDeUso
import com.conversa.app.core.ui.tema.BarrasDoSistema
import com.conversa.app.core.ui.tema.ConversaTema
import com.conversa.app.feature.chamada.ComBannerDaChamada
import com.conversa.app.navegacao.ConversaNavHost
import com.conversa.app.registro.DiarioDoApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @Inject lateinit var sistema: SistemaRepositorio

    @Inject lateinit var uso: UsoDoApp

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Abertura animada (Lottie) só quando a pessoa abre o app pelo ícone; link, notificação,
        // "Compartilhar" e a Activity recriada (girar a tela, trocar o tema) vão direto ao app.
        val tocarAbertura = savedInstanceState == null && intent?.action == Intent.ACTION_MAIN
        // A splash do sistema fica até saber o tema (sem piscar). Sem a abertura, também até saber
        // para onde ir (servidor configurado? sessão?); com ela, isso se resolve enquanto ela toca.
        splash.setKeepOnScreenCondition {
            viewModel.tema.value == null || (!tocarAbertura && viewModel.destinoInicial.value == null)
        }
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.receberLink(intent?.data)
            viewModel.receberCompartilhamento(intent?.let(::lerCompartilhamento))
        }
        setContent {
            // Tema escolhido nas Configurações (8.5); "Sistema" acompanha o aparelho na hora.
            val tema = viewModel.tema.collectAsStateWithLifecycle().value ?: PreferenciaTema.PADRAO
            val escuro = tema.escuro(isSystemInDarkTheme())
            BarrasDoSistema(this, escuro)
            // Permissões de uso (GER-09): cada tela esconde o que a pessoa não pode, como o web.
            val permissoes = sistema.permissoesDeUso.collectAsStateWithLifecycle(PermissoesDeUso()).value
            ConversaTema(escuro = escuro) {
                CompositionLocalProvider(LocalPermissoesDeUso provides permissoes) {
                    AreaDeAvisos {
                        val destino = viewModel.destinoInicial.collectAsStateWithLifecycle().value
                        var aberturaTerminou by remember { mutableStateOf(!tocarAbertura) }
                        Box(Modifier.fillMaxSize()) {
                            // O app entra quando a abertura acaba, e não por baixo dela: os avisos e
                            // diálogos da primeira tela não aparecem por cima da animação.
                            // Em chamada, a faixa "Toque para voltar à chamada" fica no topo de todas as telas (6.12).
                            if (destino != null && aberturaTerminou) {
                                ComBannerDaChamada { ConversaNavHost(destinoInicial = destino, principal = viewModel) }
                            }
                            // Some num esmaecer curto sobre a primeira tela; se o destino ainda não
                            // saiu, fica no último quadro (o ícone parado) até sair.
                            AnimatedVisibility(
                                visible = tocarAbertura && (!aberturaTerminou || destino == null),
                                enter = EnterTransition.None,
                                exit = fadeOut(tween(DURACAO_SAIDA_ABERTURA_MS)),
                            ) {
                                TelaDeAbertura(aoTerminar = { aberturaTerminou = true })
                            }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        /** Esmaecer da abertura sobre a primeira tela. */
        const val DURACAO_SAIDA_ABERTURA_MS = 250
    }

    /** `singleTask`: links com o app aberto chegam aqui. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Timber.tag("Ciclo").i("MainActivity recebeu: %s", DiarioDoApp.resumoDoIntent(intent))
        viewModel.receberLink(intent.data)
        viewModel.receberCompartilhamento(lerCompartilhamento(intent))
    }

    /** Toque ou tecla em qualquer tela: em uso (a presença fica parada depois de 30 s sem nada, PRE-02). */
    override fun onUserInteraction() {
        super.onUserInteraction()
        uso.marcarUso()
    }
}
