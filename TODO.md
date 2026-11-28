# TODO — Android Conversa (nova base)

> **Como usar:** cada linha é **uma ação concreta**, pequena (de 5 min a 2 h), que dá para marcar como feita.
> **Ao concluir:** marcar `[x]` e, quando houver, anotar o commit ao lado (`✔ abc1234`).
> As linhas **Teste:** provam que a seção terminou. Só passe para a seção seguinte com elas marcadas.
> **Referências:**
> - `FC-xxx` = item da fila (`docs/auditoria-2026-10/06-fila-de-correcoes.md`)
> - `#n` = problema da auditoria do app (`04`)
> - `§x` = contrato do servidor (`01`)
> - `AUT-01` etc. = funcionalidade do web (`03`/`05`)
> - `Sn` = pendência do servidor (`08`)
>
> **Ordem:** seguir as etapas na ordem. Dentro de cada etapa, a ordem das linhas é a sugerida.

---

## Etapa 0 — Preparação do repositório

> Executada em 2026-10-06. Detalhe em `docs/historico/2026-10-06-05-etapa-0-repositorio.md`.

### 0.1 Salvar tudo que existe (FC-002)
- [x] Conferir em que branch estou: `git branch --show-current` (era `novo`)
- [x] Ver o que está pendente: `git status` → o trabalho de abril já estava commitado pelo usuário em `bb22aa2` ("atualizacao"); não precisou de commit "wip"
- [x] Criar a branch de preservação em `bb22aa2`: `git branch legado/abril-2026 HEAD`
- [x] Criar a pasta: `mkdir -p docs/legado/stashes`
- [x] Listar os stashes: `git stash list` (11)
- [x] Guardar cada stash sem perda numa tag: `git tag legado/stash-NN stash@{N}` (00…10)
- [x] Exportar cada stash como patch de texto, sem `.gradle/`, `.idea/` e `build/`: `docs/legado/stashes/NN.patch`
- [x] Ler o `commit.md` do `stash@{0}` (rascunhos de mensagens de commit de abril) e salvar em `docs/legado/commit-md-stash00.md`
- [x] Conferir os patches: sem senhas nem chaves
- [x] **Teste:** 11 patches na pasta e 11 tags `legado/stash-*`

### 0.2 Publicar (FC-003)
- [x] Criar a tag anotada: `git tag -a legado-v1-final legado/abril-2026`
- [ ] Enviar `novo`, `legado/abril-2026`, `legado-v1-final` e as tags dos stashes ⛔ o push foi bloqueado pela permissão automática do Claude Code; o usuário precisa rodar:
  `git push origin novo legado/abril-2026 legado-v1-final` e `git push origin "refs/tags/legado/stash-*"`
- [ ] **Teste:** branch e tags aparecem no GitHub

### 0.3 Gradle wrapper e limpeza (FC-004, FC-005)
- [x] No `.gitignore`, logo abaixo de `*.jar`, adicionar `!gradle/wrapper/gradle-wrapper.jar` ✔ 855e72d
- [x] Versionar o jar ✔ 855e72d
- [x] Remover os temporários (`tmpclaude-*-cwd`, `temp_function.kt`) ✔ 855e72d
- [x] Remover os `.OLD`/`.REMOVIDO` de `ui/chamada/` ✔ 855e72d
- [x] Remover o relatório de build versionado (`build/reports`) ✔ 855e72d
- [x] Parar de versionar `local.properties` e `.claude/settings.local.json` (os arquivos locais continuam) ✔ 855e72d
- [x] Conferir o `.gitignore` (`local.properties`, `.claude/settings.local.json`, `tmpclaude-*`) ✔ 855e72d
- [ ] Apagar do disco `conversa-android-kotlin (2).rar` (36 MB, não versionado) ⛔ é um backup local; apagar é irreversível, fica a critério do usuário
- [x] **Teste:** `./gradlew --version` roda com o JBR do Android Studio (Gradle 9.1.0, JVM 21)
- [ ] **Teste:** clone limpo + `gradlew assembleDebug` (fazer depois do push)

### 0.4 Documentação (FC-006, FC-007, FC-001)
- [x] Mover `legado/*.md` para `docs/legado/` (`git mv`)
- [x] Mover `documentacao-oficial/*.md` para `docs/legado/documentacao-oficial/`
- [x] Mover `legado/chamada-tcp/` para `docs/legado/chamada-tcp/`
- [x] Apagar `legado/erros.md` (vazio)
- [x] Criar `docs/legado/LEIA.md` (aviso de desatualizado + mapa dos stashes e de onde está o código legado)
- [x] Reescrever o `README.md`: o que é o app, "em reescrita", links para os docs
- [x] README → "Como compilar" (JDK 17+, `JAVA_HOME` do Android Studio, Git Bash e PowerShell)
- [x] README → "Servidor de desenvolvimento" (porta 443, `/api/` `/ws/` `/webrtc/` `/storage/`, IP da rede, CA do mkcert)
- [x] Apagar o `build_completo.bat` e o `rebuild_project.bat`
- [x] Escrever `docs/adr/0001-nova-base.md`
- [x] Criar o `CLAUDE.md` (onde está cada coisa, regra do histórico, TODO, build, convenções)
- [x] Criar `docs/historico/` (`indice.md` por fluxo, `_modelo.md`, entradas 01–05 do dia)
- [x] Commitar: `docs: organiza documentação, registra a nova base e cria o histórico` ✔ 87ba4b5

### 0.5 Spike de mídia, para provar a chamada antes de investir (doc 07 §9) — ⛔ precisa do servidor de dev rodando e de um aparelho/emulador
- [ ] Criar o projeto descartável `spike-midia` (fora do app, Compose vazio)
- [ ] Adicionar OkHttp e `io.github.webrtc-sdk:android` (versão mais nova)
- [ ] Exportar a CA do mkcert do servidor de dev (`mkcert -CAROOT` → `rootCA.pem`)
- [ ] Copiar a CA para `res/raw/mkcert_ca.pem`
- [ ] Criar `res/xml/network_security_config.xml` com `<debug-overrides>` confiando em `@raw/mkcert_ca`
- [ ] Botão "Login": `POST /api/login {login, senha}`; logar o `id` e **só o tamanho** do token
- [ ] Abrir o WS em `wss://<host>/ws/` (com a barra final) e enviar `{"tipo":1,"token":"…"}`
- [ ] Mandar uma mensagem pelo web para esse usuário; conferir no log o evento `tipo:2`
- [ ] Chamar `GET /api/ice`; logar quantos servidores e as `urls` (a resposta é em camelCase)
- [ ] No web, ligar (áudio) para o usuário do spike; pegar o `chamada_id` do evento 51
- [ ] Spike: `POST /api/chamada/entrar {id}`
- [ ] Criar a PeerConnection com os `iceServers` do `/ice` e uma trilha de microfone (`SEND_ONLY`)
- [ ] Esperar o ICE gathering (`GATHER_ONCE`, até 5 s) e mandar o SDP completo
- [ ] Publicar: `POST /webrtc/call-<chamada>-u-<eu>/whip` com `Content-Type: application/sdp`
- [ ] Assistir: `POST /webrtc/call-<chamada>-u-<id do web>/whep` (`RECV_ONLY`), com retry em 404
- [ ] **Teste:** áudio nos dois sentidos, celular ↔ web, **em 4G** (Wi-Fi desligado)
- [ ] Sair: `POST /api/chamada/sair {id}`
- [ ] Repetir com vídeo e `setCodecPreferences` H264 → VP9 → VP8
- [ ] **Teste:** a gravação aparece no servidor (pasta de gravações do MediaMTX)
- [ ] Anotar: tempo até conectar, latência, falhas
- [ ] Escrever `docs/adr/0002-midia-webrtc.md` com o resultado

### 0.6 Pedidos ao servidor (abrir no repo `conversa`; detalhes no doc 08) — ⛔ abrir issues no GitHub depende de aprovação do usuário
- [ ] S1 — push de chamada (data-only, prioridade alta, TTL ~30 s) + push de "chamada encerrada"
- [ ] S2 — `android.priority: high` no push de mensagem; push por aparelho, não por usuário; vários dispositivos ativos
- [ ] S3 — `conversa_id`, `mensagem_id` e `remetente_id` no evento WS 2 e no push
- [ ] S4 — conferir a participação em `GET /anexo`; autenticação no MediaMTX; checar o acesso em `mensagem_referencia`
- [ ] S13 — refresh token
- [ ] S7, S8, S9, S11 — erros 409/400 amigáveis, criação de conversa atômica, visualizar em lote, `tipo` da chamada
- [ ] S5, S6, S10, S12, S14 — figurinhas no build, `DELETE /conversa`, `/recursos`, esquemas de resposta no OpenAPI, rate limit

---

## Etapa 1 — Fundação do app novo

> Executada em 2026-10-07 na branch `reescrita` (commit `2127356`). Detalhe em `docs/historico/2026-10-07-02-etapa-1-fundacao.md`. Itens com ⛔ dependem de aparelho, do servidor rodando ou do push.

### 1.1 Projeto (FC-100)
- [x] Criar a branch `reescrita` a partir de `novo`
- [x] Renomear o `app/` atual para `app-legado/` e tirá-lo do `settings.gradle.kts`
- [x] Criar o módulo `app/` novo (Empty Compose Activity) — `MainActivity` Compose + splash + navegação
- [x] `applicationId = "com.conversa.conversa"` (atualiza por cima do instalado) e `namespace = "com.conversa.app"`
- [x] `compileSdk 36`, `targetSdk 36`, `minSdk 28` — **compileSdk 37**: as bibliotecas estáveis atuais (Compose 1.12, core 1.19, OkHttp 5.5, Coil 3.6) exigem; o AGP instalou a plataforma 37.0 no SDK
- [x] `jvmToolchain(17)` — feito com `compileOptions`/`jvmTarget` 17 (sem toolchain: a máquina só tem o JDK 21)
- [x] Limpar o `gradle.properties`: remover `android.builtInKotlin=false`, `android.newDsl=false` e as demais flags depreciadas
- [x] Pôr **todas** as dependências e plugins no `gradle/libs.versions.toml` — AGP 9.4.1, Kotlin 2.4.20, KSP 2.3.12, Hilt 2.60.1, Gradle 9.8.0
- [x] Atualizar o Kotlin, o Compose BOM, o AndroidX e as coroutines para as versões estáveis mais novas — Compose BOM 2026.09.00, coroutines 1.11.0
- [x] **Teste:** `gradlew assembleDebug` passa — `BUILD SUCCESSFUL`, APK debug gerado (2026-10-07)

### 1.2 Módulos (FC-101)
- [x] Criar `:core:model` (Kotlin puro)
- [x] Criar `:core:network`
- [x] Criar `:core:database`
- [x] Criar `:core:datastore`
- [x] Criar `:core:data`
- [x] Criar `:core:ui`
- [x] Criar `:core:media` — criado na 4.5 (ver etapa 4) ✔ 1ceaad0
- [x] Criar `:core:webrtc` — criado no começo da etapa 6 (`MidiaChamada`, `MidiaWebRtc`) ✔ ceeec72
- [x] Criar `:core:testing`
- [x] Criar `:feature:auth`, `:feature:conversas`, `:feature:chat`, `:feature:chamada`, `:feature:atividades`, `:feature:pesquisa`, `:feature:config` — todos criados, cada um no começo da sua etapa (`:feature:conversas` ✔ 0d595af, `:feature:chat` ✔ d3f51e6, `:feature:chamada` ✔ ceeec72, `:feature:atividades` ✔ 84a6ec3, `:feature:pesquisa` ✔ 28cef66, `:feature:config` ✔ 143d8d6)
- [x] Criar convention plugins em `build-logic/` (android-library, compose, hilt, feature) — `Plugins.kt`: application, library, compose, hilt, feature, jvm
- [x] **Teste:** o build passa e não há dependência circular — o build com todos os módulos passou

### 1.3 CI e qualidade (FC-102)
- [x] Adicionar ktlint (ou spotless) e detekt com configuração inicial — ktlint (estilo `android_studio`, `.editorconfig`) passando em todos os módulos; **detekt adiado**: a versão estável (1.23) não roda com Kotlin 2.4
- [x] Ativar o Android Lint com `warningsAsErrors` só para as categorias de segurança — `app/lint.xml`: problemas de segurança viram erro; resultado "No issues found"
- [x] Criar `.github/workflows/android.yml`: checkout → JDK 17 → cache do Gradle → `assembleDebug lint detekt test` — `.github/workflows/android.yml` (instala a plataforma 37; ktlint → testes → lint → APK)
- [x] Publicar o APK de debug como artefato do workflow
- [ ] **Teste:** abrir um PR e ver o check verde — ⛔ depende do push para o GitHub (bloqueado aqui; ver etapa 0.2)

### 1.4 Hilt e padrão de telas (FC-103)
- [x] Adicionar o Hilt e criar a `ConversaApplication` com `@HiltAndroidApp` — `ConversaApplication` (Timber só no debug; Coil com o OkHttp do app)
- [x] Criar a `MainActivity` (`@AndroidEntryPoint`) com `enableEdgeToEdge()` — com splash (`core-splashscreen`)
- [x] Criar `UiState<T>` (`Carregando` / `Conteudo` / `Vazio` / `Erro`) em `:core:ui` — `core/ui/estado/UiState.kt`
- [x] Criar a base de ViewModel com `StateFlow<UiState>` + `Channel` de eventos únicos — `EventosUnicos` (Channel) + `ColetarEventos`
- [x] Criar uma tela de exemplo + teste de ViewModel com `kotlinx-coroutines-test` e Turbine — tela "Servidor" + `ServidorViewModelTest` (6 testes, mockk + Turbine)
- [x] **Teste:** `gradlew test` passa — 65 testes, 0 falhas (rodado 3× seguidas)

### 1.5 Design system (FC-104)
- [x] Tema Material 3: cores claras/escuras (partir das cores do web), tipografia, formas — **cores do conversa-windows-fmx** (pedido do usuário; `docs/design/cores.md`), não do web; escuro é proposta e fica desligado
- [x] Componente `Avatar(url, nome)` com fallback para a inicial — primeiro grafema, que funciona com emoji (GER-07) — `Avatar` + `inicialDoNome` (BreakIterator)
- [x] Componente `ConfirmDialog` com variante "perigo" (foco em Cancelar) (GER-03) — `DialogoConfirmacao` e `DialogoAviso`
- [x] `SnackbarHost` global para erros (GER-01) — `AreaDeAvisos` + `LocalAvisos` na raiz da `MainActivity`
- [x] Correção (2026-10-31): os avisos ficam acima da barra de abas (`LocalBarraDeBaixo`); sem servidor, o aviso fixo "(tentando de novo…)" cobria as abas e bloqueava o toque ✔ a8ba3e2
- [x] Componentes `EstadoVazio`, `EstadoErro` (com "Tentar de novo") e `Carregando` — `Carregando`, `EstadoVazio`, `EstadoErro`
- [x] Ícones: adicionar `material-icons-extended`, ou vetores próprios — `material-icons-extended`
- [x] Back preditivo: `android:enableOnBackInvokedCallback="true"` e `BackHandler` onde precisar — `enableOnBackInvokedCallback` no manifest; `BackHandler` entra quando alguma tela precisar
- [x] `strings.xml` como regra: nenhum texto literal na UI — regra no `CLAUDE.md`; todo texto de tela está em `strings.xml`
- [x] Previews de todos os componentes (claro e escuro) — previews em todos os componentes e na tela Servidor; escuro no Avatar (o escuro é proposta)

### 1.6 Configuração do servidor (FC-105)
- [x] `ServerConfig(base)` com `api`, `ws` (`wss://host[:porta]/ws/`) e `webrtc` derivados
- [x] Teste unitário: `https://x` → `wss://x/ws/`; `http://x:8080` → `ws://x:8080/ws/`; barra final sempre presente — `ServerConfigTest` (8 testes)
- [x] Guardar a `base` no DataStore e expor um `StateFlow<ServerConfig?>` — `PreferenciasStore` + `ServidorRepositorio.atual`
- [x] Interceptor do OkHttp que troca o host pela configuração atual (não recriar o Retrofit) — `EnderecoInterceptor` (base fictícia `conversa.invalid`)
- [x] Tela "Servidor": campo URL, botão "Testar conexão" (espera 401 numa rota protegida = servidor OK), "Salvar" — `ServidorTela` + `ServidorViewModel`: testar espera 401 com `{error}` em `/api/usuario/permissoes`; salvar sempre testa antes
- [x] Mostrar o erro amigável: certificado inválido, host inacessível, não é um servidor Conversa — certificado, host não encontrado, indisponível, não é Conversa, sem conexão
- [x] **Teste:** trocar a URL em tempo de execução muda REST, WS e WebRTC sem reiniciar o app — REST: teste `trocar o servidor vale na proxima requisicao`; WS: `ConexaoTempoReal` reabre ao mudar o servidor; WebRTC lê a mesma config (etapa 6)

### 1.7 TLS (FC-106)
- [x] `res/xml/network_security_config.xml`: `cleartextTrafficPermitted="false"`
- [x] `<debug-overrides>` com `@raw/mkcert_ca` (só no debug) — **mudou**: em vez de embutir `@raw/mkcert_ca`, o debug confia nas CAs instaladas pelo usuário (`certificates src=user`) — nada de certificado no repositório; instruções no XML e no README
- [x] Referenciar no manifest (`android:networkSecurityConfig`)
- [x] 🆕 Servidor interno no debug, sem instalar nada no aparelho: "Confiar neste certificado" na tela Servidor (mostra a SHA-256; fixa só aquele certificado, `ConfiancaServidor` no `core:network`, vale para API, WebSocket, imagens, WHIP/WHEP e vídeo) e HTTP sem TLS em qualquer endereço (o app tenta `http://` sozinho quando foi digitado sem esquema e o HTTPS não responde). O release continua só com as CAs do sistema. No emulador: `10.0.2.2` (fora do certificado do mkcert) → impressão igual à do `openssl` → login e chamadas; `10.0.2.2:8081` → passou para `http://` e o tempo real funcionou ✔ f4a9be3
- [ ] **Teste:** debug conecta ao servidor de dev com mkcert; release recusa certificado inválido — ⛔ instalar a CA do mkcert altera a segurança do aparelho: fica para a pessoa fazer num aparelho de teste. Enquanto isso, o emulador usa a API sem TLS só em `localhost` (debug; `docs/desenvolvimento/emulador.md`)
- [x] Garantir que não existe `TrustManager` "aceita tudo" em lugar nenhum (busca no código) — busca por `TrustManager`/`hostnameVerifier`/`sslSocketFactory` no código novo: nada; lint de segurança como erro

### 1.8 Rede (FC-107, FC-109)
- [x] Prover um **único** `OkHttpClient` via Hilt (timeouts, `pingInterval(20s)`)
- [x] `HttpLoggingInterceptor`: `BODY` só em `BuildConfig.DEBUG`, com `redactHeader("Authorization")` — nível `BASIC` no debug (`BODY` exporia conteúdo de mensagens), `NONE` no release
- [x] `AuthInterceptor`: adiciona `Authorization: Bearer <token>` quando há sessão — `AutenticacaoInterceptor`; rotas públicas marcadas com cabeçalho e não disparam sessão expirada
- [x] 🆕 O token só vai para a API do servidor configurado (`<base>/api/`): nunca para as URLs assinadas do MinIO (que recusam duas autenticações), imagens ou outros endereços — achado na etapa 4 (+ teste no `RedeTest`)
- [x] Retrofit + converter kotlinx.serialization (`ignoreUnknownKeys = true`, `explicitNulls = false`, `coerceInputValues = true`)
- [x] Ler o erro padrão do servidor: corpo `{error: string}` (§3)
- [x] Mapear 401 → evento global `SessaoExpirada` — `EventosSessao.sessaoExpirada`
- [x] Mapear resposta HTML (502/504 do nginx) → "Servidor indisponível"
- [x] Mapear 400/403/404/429/500 → mensagens amigáveis (manter a original no log de debug) — `ErroApi` + `mensagemAmigavel()`
- [x] Testes com MockWebServer: sucesso, 401, `{error}`, HTML, timeout — `RedeTest` (12 testes): sucesso, query, troca de servidor, 401 de sessão, 401 do login, `{error}`, 500, HTML 502, 503 de limite, sem servidor, tempo esgotado, JSON inválido

### 1.9 Modelos do contrato (FC-108)
- [x] Baixar o OpenAPI do servidor (`/api/docs/json`) para `docs/contrato/openapi.json`, como referência das entradas de cada rota — baixado em 2026-10-07 do servidor de dev (servidor `8031fa5`): 68 operações = as 67 rotas REST da `ConversaApi` (método e caminho conferidos um a um) + `/ws/`
- [x] Copiar JSONs reais de `conversa/tests/*.test.ts` para `:core:testing/fixtures/` — fixtures montadas a partir dos exemplos do doc 01 (os testes do servidor são TypeScript, não JSON)
- [x] Serializer de data: ISO-8601 com `Z` → `Instant`, tolerante (aceita sem `Z`, aceita espaço)
- [x] Serializer de id tolerante (número ou string → `Long`)
- [x] DTO login: `{id, nome, email, telefone, avatar_identificador, dispositivo{…}, token}`
- [x] DTO conversa (§9 do doc 01 / CON-01)
- [x] DTO mensagem (§10.2): `excluida_em`, `visivel_em`, `mensagem_referencia` (recursivo, opcional), `reacoes` (opcional), conteúdos com `transcricao_status`/`transcricao`
- [x] DTO conteúdo de chamada (tipo 6), com datas fora do padrão (§9.8)
- [x] DTOs de status (`/mensagem/status` = booleanos; `/mensagem/status/detalhe` = datas)
- [x] DTOs de anexo (`PUT /anexo` nos dois formatos de resposta; `GET /anexo` → `{url}`; `/anexos`)
- [x] DTOs de chamada (`dados da chamada`, `pendentes` **sem `usuarios`**, histórico `ChamadaHistoricoItem`)
- [x] DTO ICE (camelCase: `urls`, `username`, `credential`)
- [x] DTOs de atividade, permissões, parâmetros, SIP, contatos, membros
- [x] DTO `Enquete` (`opcoes[].votantes[]`, `total_votantes`, `meus_votos`) e resposta do `PUT /enquete` (mensagem + `enquete_id`)
- [x] Mapeadores DTO → modelo de domínio em `:core:model` — ficaram em `:core:network` (`dto/Mapeadores.kt`): o `:core:model` não conhece o servidor
- [x] Um teste de desserialização por DTO, usando as fixtures — `DesserializacaoTest` (12) + `ConversaJsonTest`

### 1.10 Banco local (FC-110)
- [x] Entidades Room: `ConversaEntity`, `MensagemEntity`, `ConteudoEntity`, `ReacaoEntity`, `ContatoEntity`, `AtividadeEntity`, `ChamadaHistoricoEntity`, `EnvioPendenteEntity`, `SyncEstadoEntity` (cursor `ate`) — nomes em português: `ConversaEntidade` etc.
- [x] DAOs com `Flow` para a UI
- [x] Exportar o schema (`room.schemaLocation`) e criar o teste de migração — esquemas 1–7 em `core/database/schemas`; `MigracoesTest` (Robolectric, `MigrationTestHelper` com o `AndroidSQLiteDriver`): cada versão migra para a seguinte com o esquema esperado, e os dados da versão 1 chegam à 7 ✔ 953aa2e
- [x] **Teste:** inserir e ler cada entidade — `BancoTest` (Robolectric, Room em memória): todas as entidades

### 1.11 Sessão segura (FC-111)
- [x] `SessaoStore`: token, `usuario_id`, nome e `dispositivo_id`, cifrados (Tink/Keystore)
- [x] **Nunca** salvar a senha
- [x] `allowBackup="false"` (ou `data_extraction_rules` excluindo a sessão) — `allowBackup=false`, `fullBackupContent=false` e `regras_extracao.xml` excluindo tudo
- [x] `SessaoRepository` com `StateFlow<Sessao?>` — `SessaoRepositorio` (também encerra a sessão em qualquer 401)
- [x] **Teste:** matar o app, reabrir e a sessão continua; um backup não contém o token — `SessaoStoreTest` + `allowBackup=false`/regras de extração vazias; no emulador (2026-10-07): `am force-stop` e reabrir → entra direto na lista

### 1.12 WebSocket — `RealtimeClient` (FC-112)
- [x] Sealed class `EventoSocket` com todos os tipos: 0, 2, 3, 4, 5, 7, 9, 40, 51–57, 60, 61, 62 (`EnqueteAtualizada {enquete_id, conversa_id}`) e `Desconhecido`
- [x] Parser JSON → `EventoSocket` (testes com um payload real de cada tipo, §6.6) — 🔄 parser feito, testes a seguir — `EventoSocketParserTest` (10 testes, todos os tipos)
- [x] Máquina de estados: `Desconectado` / `Conectando` / `Autenticando` / `Conectado` / `Aguardando` — estados `DESCONECTADO`, `CONECTANDO`, `CONECTADO`, `AGUARDANDO` (sem "autenticando": o servidor não confirma o login)
- [x] No `onOpen`: enviar `{"tipo":1,"token":…}` (sem resposta de sucesso; erro vem como 0/9)
- [x] `SharedFlow<EventoSocket>` multi-assinante (`extraBufferCapacity = 64`) — buffer de 256
- [x] Id de geração por conexão; ignorar callbacks de sockets antigos
- [x] Backoff com jitter: 1 s → 2 → 4 → … → 30 s
- [x] Conectar só com sessão válida **e** app em primeiro plano (`ProcessLifecycleOwner`) **ou** chamada ativa — `ConexaoTempoReal` + `MonitorPrimeiroPlano`; a flag `chamadaAtiva` será ligada na etapa 6
- [x] Desconectar ao ir para segundo plano (com uma pequena tolerância, ex.: 10 s) — tolerância de 10 s
- [x] `enviarSinal(chamadaId, dados)` → `{tipo:57, chamada_id, dados}`
- [x] Nenhum log de frame com token ou conteúdo
- [x] **Teste:** derrubar o Wi-Fi → reconecta sozinho; nunca há 2 sockets abertos — `RealtimeClientTest`; no emulador (2026-10-07) derrubando a **API** (`docker stop api`, sem mexer na rede do aparelho): tentativas em 2/4/8 s, faixa após 5 s, reconectou sozinho ao voltar e a faixa sumiu

### 1.13 Sincronização (FC-113)
- [x] `SyncManager.ressincronizar()` disparado ao conectar, ao voltar ao primeiro plano e ao receber push — `SyncManager.ressincronizar()` ao conectar (cobre a volta ao primeiro plano); a chamada pelo push entra na etapa 5
- [x] `GET /mensagens/novas?desde=<cursor>` → buscar as mensagens que faltam por conversa → Room → salvar `ate` — busca a partir da última mensagem salva (100) ou as 80 últimas
- [x] `GET /conversas` → Room
- [x] `GET /contatos/online` → presença — `SyncManager.online` + WS 60
- [x] `GET /atividades/novas` → badge — `SyncManager.atividadesNovas` + WS 61
- [x] `GET /chamadas/pendentes` → `CallManager` — `SyncManager.chamadasPendentes` (o `CallManager` consome na etapa 6)
- [x] Tratar o WS 2 (sem `conversa_id`, pode chegar duplicado) como gatilho de sincronização incremental, com debounce — debounce de 300 ms
- [ ] **Teste:** desligar a rede por 2 min, mandar mensagens pelo web e religar → tudo aparece, sem duplicar — ⛔ precisa do servidor e de aparelho; a lógica tem `SyncManagerTest` (4 testes: cursor, falha parcial, eventos, debounce)

---

## Etapa 2 — Sessão, conversas, contatos e presença

> Executada em 2026-10-07 na branch `reescrita`. Detalhe em `docs/historico/2026-10-07-03`, `-04` e `-05`. Testada no emulador contra o servidor de dev (`docs/desenvolvimento/emulador.md`). Itens ⛔ dependem das notificações (etapa 5), do web rodando ou do servidor (S15).

- [x] Criar o módulo `:feature:conversas` (adiado da 1.2) — `feature/conversas` (lista, nova conversa, criar grupo, membros)
### 2.1 Login e entrada (FC-200, AUT-01)
- [x] Tela Splash/decisão: sem servidor → Servidor; sem sessão → Login; com sessão → Principal — `MainViewModel` (splash fica até decidir)
- [x] Tela Login: logo, "Usuário", "Senha", botão "Entrar"/"Entrando…", link "Não tem conta? Criar conta" — `LoginTela` (ícone + "Conversa", mostrar/esconder senha, autofill de usuário/senha, último login preenchido, servidor atual com "Trocar")
- [x] Correção (2026-10-31): o campo de usuário (login e cadastro) com teclado de e-mail, sem maiúscula nem correção automática; o SwiftKey trocava "teste.android.b" por "teste. Android. b" ✔ a8ba3e2
- [x] `POST /api/login {login, senha, dispositivo_id?}` (reenviar o `dispositivo_id` salvo) — `AutenticacaoRepositorio.entrar`
- [x] Salvar o token e `dispositivo.id`; `trim()` no login — token na sessão cifrada; `dispositivo.id` nas preferências (sobrevive ao logout)
- [x] Tratar 429/503 (limite de 10/min do nginx) → "Muitas tentativas, aguarde" — `ErroApi.MuitasTentativas` → "Muitas tentativas. Aguarde um minuto e tente de novo."
- [x] Tratar resposta sem token → "Resposta de login inválida" — "Resposta de login inválida: token ausente."
- [x] **Teste:** logar, matar o app, abrir → entra direto — no emulador: `am force-stop` e reabrir → entra direto

### 2.2 Dispositivo (FC-201, AUT-04)
- [x] Após o login: `PATCH /dispositivo {id, nome, modelo, versao_so, plataforma:"android"}` — feito a cada início de sessão (`IniciadorSessao`), não só no login
- [x] Cortar os textos nos limites (nome/modelo 50, versão 15) para não dar 500 — `AutenticacaoRepositorio.registrarDispositivo` (+ teste)
- [x] **Teste:** conferir a linha do dispositivo no banco — no emulador (2026-10-07): linha `dispositivo` com "Google sdk_gphone64_x86_64" / "Android 16" / "android"

### 2.3 Sessão expirada e logout (FC-202, AUT-03, AUT-05)
- [x] Observar `SessaoExpirada` (401) em qualquer lugar → limpar a sessão → Login com o aviso "Sessão expirada" — `SessaoRepositorio` encerra → `MainViewModel` leva ao login com "Sua sessão expirou. Entre novamente."
- [x] Outros erros na inicialização mantêm a sessão e tentam de novo (como no web) — `IniciadorSessao`: Snackbar "<erro> (tentando de novo…)" e nova tentativa a cada 5 s
- [x] Logout: `PATCH /dispositivo {id, token_fcm:null}` — `AutenticacaoRepositorio.sair` (3 s de limite; sai mesmo sem rede)
- [x] Logout: fechar o WS e encerrar a chamada ativa — 🔄 o WS fecha na hora sem sessão (`ConexaoTempoReal`); encerrar a chamada ativa entra com o `CallManager` (etapa 6) — concluído depois (conferido em 2026-10-09): o `GerenciadorChamadas` encerra a chamada quando a sessão acaba ✔ ceeec72
- [x] Logout: limpar o Room, o cache de imagens e de áudio e cancelar todas as notificações — 🔄 Room (`LimpezaSessao`), imagens do Coil e notificações (`ConversaApplication`); cache de áudio entra na etapa 4 — concluído depois (conferido em 2026-10-09): o cache de áudio e de arquivos sai com `ArquivosLocais.limpar()` na `LimpezaSessao` ✔ c5cefbb
- [ ] **Teste:** depois do logout, mensagens do web não geram notificação — ⛔ não há notificações antes da etapa 5; o logout já cancela todas e limpa o `token_fcm` (conferido no banco: nulo)

### 2.4 Cadastro (FC-203, AUT-02)
- [x] Tela "Crie sua conta": Nome, Usuário, E-mail, Senha — `CadastroTela`
- [x] `PUT /api/usuario {nome, login, email, senha}` (rota pública) — `AutenticacaoRepositorio.cadastrar`
- [x] Respeitar os limites (nome 100, login 50, e-mail 100) — o campo para de aceitar texto no limite; validação de e-mail e senha ≥ 4 (como o web)
- [x] E-mail duplicado (500 do Postgres hoje) → "E-mail já cadastrado" — `EmailJaCadastradoException` → "E-mail já cadastrado."
- [x] Sucesso → "Conta criada com sucesso!" → voltar ao Login com o usuário preenchido — volta ao login com o usuário preenchido e o aviso no Snackbar (sem a espera de 1,5 s do web)
- [x] 🆕 `ef13c22` Cadastro fechado pelo administrador: `GET /cadastro` → `{aberto}` (rota pública) antes de mostrar "Não tem conta? Criar conta"; fechado, o link some (o `PUT /usuario` responde 403) (AUT-02, FC-220) — `AutenticacaoRepositorio.cadastroAberto()` (sem resposta, oferece, como o web), lido ao abrir o login e ao trocar de servidor; e a seção "Cadastro" no Sistema ("Permitir que as pessoas se cadastrem", `cadastro_aberto`). No emulador: fechado pela tela Sistema, o link sumiu; religado, voltou ✔ f427612

### 2.5 Navegação principal
- [x] NavHost com rotas tipadas: Servidor, Login, Cadastro, Principal, Chat(conversaId, mensagemId?), Membros, Perfil, Visualizador, Configurações… — 🔄 `navegacao/Rotas.kt`: Servidor, Login, Cadastro, Principal, Chat, NovaConversa, CriarGrupo, Membros; Perfil e Visualizador entram nas etapas 4 e 8 — concluído depois (conferido em 2026-10-09): Perfil (`RotaPerfil`) veio no 8.3; o visualizador é um diálogo dentro do chat ✔ 143d8d6
- [x] Barra inferior: Conversas, Chamadas, Atividades (com badge), Configurações — `PrincipalTela`; Chamadas e Atividades são provisórias (etapas 6 e 8); badge de atividades novas já funciona; Configurações provisória com Servidor e Sair
- [x] Deep link `conversa://chat/{id}?mensagem={id}` — intent-filter + `MainViewModel.receberLink` (sem sessão, abre depois do login); `LinkConversaTest`

### 2.6 Lista de conversas (FC-204, FC-205, CON-01, CON-13)
- [x] Repositório: Room como fonte; `GET /conversas` para atualizar — `ConversasRepositorio` + `ConversasViewModel`
- [x] Ordem: fixadas por `fixada_ordem`, depois as demais por `mensagem_id` desc — `ordenarConversas` (+ teste)
- [x] Título: `descricao || nome || "Conversa #id"` — `Conversa.titulo`
- [x] Item: avatar, bolinha online (direta), título, etiqueta "Grupo", alfinete se fixada — `LinhaConversa`: avatar com bolinha, título (negrito com não lidas), "Grupo", alfinete
- [x] Prévia: menção `@[Nome](id)` → `@Nome`; bloco de código → `Código (linguagem)`; vazio → "Sem mensagens" — porte de `resumirTexto` do web (`TextoTest`); vazio com mensagem → "Anexo ou chamada" (pendência S16)
- [x] Badge de não lidas (`mensagens_sem_visualizar`), escondido nas arquivadas — contador azul (99+), zerado nas arquivadas
- [x] Hora: hoje `HH:mm`, ontem "Ontem", senão `dd/MM/aa` — `rotuloData` (+ teste)
- [x] Correção (2026-10-31): a hora sempre encostada na direita e o nome sem cortar cedo; o nome e um espaçador dividiam o espaço por peso (o mesmo no histórico de chamadas). Conferido no celular ✔ a2c879c
- [x] Três pontinhos animados quando alguém digita naquela conversa — `IndicadorDigitando` (WS 4, expira em 4 s); testado no emulador com um 2º cliente
- [x] Atualizar (sem spinner por cima da lista) em WS 2, 3 e 40, ao enviar e ao ler — 🔄 WS 2, 3 e 40 atualizam o Room e a lista acompanha (WS 40 testado no emulador: grupo criado por outro usuário apareceu sozinho); "ao enviar e ao ler" entram na etapa 3 — concluído depois (conferido em 2026-10-09): ao enviar, `EnvioMensagens` atualiza a lista (✔ 0bdfe08); ao ler, o contador desconta na hora (3.8)
- [x] Mensagem nova com a lista no topo: a conversa que sobe aparece em primeiro (conferido em 2026-10-09, a pedido) — **corrigido**: o `LazyColumn` mantinha na tela, pela chave, a conversa que já estava em primeiro, e a que subiu ficava escondida acima (só com a lista maior que a tela; a pessoa via só uma linha sumir). `ManterNoTopo` no `core:ui` (+ 5 testes Robolectric, dois reproduzem o problema sem o ajuste); quem rolou para baixo continua onde estava. No emulador, contra mensagens do B pela API: chegada, prévia, hora e contador em menos de 1 s; rajada de 3 → contador 4; abrir zera; com a conversa aberta a nova aparece embaixo e a tela desce; versão antiga × corrigida com a lista maior que a tela ✔ 5e7e17b
- [x] Pull-to-refresh — `PullToRefreshBox` (conversas + contatos)
- [x] Estados vazio e de erro — carregando (até a 1ª carga), vazio, nada encontrado, erro em tela cheia com "Tentar de novo" (só com cache vazio)
- [ ] **Teste:** comparar lado a lado com o web (8 casos do CON-01) — ⛔ o web não está rodando nesta máquina; as regras do CON-01 têm teste unitário (`ListaConversasTest`, `ConversasViewModelTest`) e foram vistas no emulador
- [x] 🆕 `769bd7d` Seção recolhível "Chamadas (N)" no fim da lista, antes de "Arquivadas": conversas com `chamada:true` não fixadas nem arquivadas; com termo no filtro, tudo junto (CON-01, FC-218) — `chamada` na conversa (Room v6); no emulador, "Chamadas (4)" com os chats das ligações ✔ 04c5c14
- [x] 🆕 `b8ea0c2` Emoji ou imagem do grupo no lugar da inicial em todos os avatares de grupo (`emoji`, `avatar_url`) (CON-15, GER-07, FC-217) — `Avatar(emoji = …)` na lista, no cabeçalho do chat e no "Enviar para" ✔ 04c5c14
- [x] 🆕 `e33ecba` Ícone de pessoas com a descrição "Conversa em grupo" no lugar da etiqueta "Grupo" (CON-01, FC-219) — ícone `Group` ✔ 04c5c14
- [x] 🆕 `f351190` "Gravando áudio…" na lista (pontinhos e texto na cor de gravando), com prioridade sobre o "digitando" (CON-01, ENV-16, FC-224) — `presenca.gravando` no item; no emulador, o C avisou que gravava e a direta mostrou "Gravando áudio…" em vermelho ✔ 08e2e77

### 2.7 Filtro e "Nova conversa" (FC-206, CON-02)
- [x] Campo de busca: filtra por título e prévia — sem acento e sem maiúscula (`conversaCombina`)
- [x] Pesquisa só na barra de título (pedido em 2026-10-09, com mockup aprovado): a linha do campo some; a lupa à direita de "Conversas" se estica até ocupar a barra, com o campo focado e o teclado; "←" (ou o voltar do sistema) fecha e limpa o filtro, "×" apaga, o ícone de "Pesquisar em todos os chats" (8.2) continua; com termo guardado já abre aberta — `BarraConversas` (+ 6 testes Robolectric). No emulador: abrir, filtrar "lista", "×", fechar pela seta e pelo voltar (o 1º voltar fecha o teclado, o 2º a pesquisa, sem sair do app); tema escuro conferido ✔ 489b2f0
- [x] Com termo, mostrar também as arquivadas (com a etiqueta "Arquivada") — com a etiqueta "Arquivada"
- [x] Seção "Nova conversa" com contatos sem conversa direta (nome/login/e-mail) — também na tela "Nova conversa" (botão lápis)

### 2.8 Menu da conversa, fixar e arquivar (FC-207, FC-208, FC-209)
- [x] Toque longo no item → bottom sheet: Fixar/Desafixar, Arquivar/Desarquivar — `MenuConversa` (+ "Mover para cima/baixo" e "Membros do grupo"); ação de acessibilidade "Mais opções"
- [x] Fixar: adicionar ao fim das fixadas → `PATCH /conversa/fixadas {conversas:[ids na ordem]}` — conferido no banco pelo emulador
- [x] Reordenar fixadas: arrastar (ou "mover para cima/baixo") → mesmo PATCH com a lista inteira — "Mover para cima/baixo" no menu (arrastar fica para depois); conferido no banco
- [x] Otimista; erro → recarregar `GET /conversas` e mostrar o aviso — `ConversasRepositorioTest`: erro → recarrega; aviso no Snackbar
- [x] Arquivar: `PATCH /conversa/arquivada {conversa, arquivada:true}` → tirar das fixadas, cancelar a notificação — 🔄 arquivar desfixa e reordena as outras (conferido no banco); cancelar a notificação entra na etapa 5 — concluído depois (conferido em 2026-10-09): a notificação some ao arquivar (NOT-03, 5.6) ✔ 199ce1b
- [x] Seção recolhível "Arquivadas (N)" no fim da lista
- [x] Arquivada: sem som e sem notificação — ⛔ notificações são da etapa 5 — concluído depois (conferido em 2026-10-09): a regra `decidirAviso` (arquivada → nada) veio com as notificações (5.4) ✔ 199ce1b

### 2.9 Contatos e conversa direta (FC-210, CON-06, CON-11)
- [x] Tela/aba Contatos: `GET /usuario/contatos`, busca local — tela "Nova conversa" (lápis na lista): contatos, filtro e "Novo grupo"; atualiza ao abrir
- [x] Avatar: usar o `avatar_url` do contato ou, na falta, o da conversa direta — `avatarDoContato`
- [x] "Obter ou criar direta": procurar `tipo=1 && destinatario_id=contato` — `diretaCom`
- [x] Se não existe: `PUT /conversa {descricao:"", tipo:1}`
- [x] → `PUT /conversa/usuario {conversa_id, usuario_id:eu}`
- [x] → `PUT /conversa/usuario {conversa_id, usuario_id:contato}` — ordem conferida em `ConversasRepositorioTest`; no emulador a conversa nasceu com os 2 membros
- [x] → `GET /conversas` → abrir o chat — abre o chat (provisório até a etapa 3)
- [x] Falha no meio → mostrar o erro (e registrar a conversa órfã no log); depende de S8 para ficar atômico — erro no Snackbar; `Timber.w` com o id da conversa incompleta
- [x] 🆕 `ef13c22`/`9c6e8a6` Bots de IA: ler `bot` nos contatos e na conversa; pílula "Bot" no cabeçalho da direta; não oferecer ligação para bot; tirar o bot da lista de quem precisa confirmar (o bot nunca marca `recebida`) (CON-16, FC-221) — `Contato.bot` (Room v9, coluna nova com padrão 0); na direta com bot: a pílula "Bot", sem ligar (cabeçalho e folha do perfil) e sem pedir confirmação; nos grupos, o "Quem precisa confirmar" sem os bots e o "todos" vira a lista explícita sem eles (`listaDeConfirmacao`); bot fora do "Adicionar à chamada". No emulador, com o C marcado como bot por instantes na base de dev (`ativo = false`, apagado depois) ✔ 9594d53
- [x] 🆕 `ac710eb` Contatos relidos no WS 66 (conta criada, renomeada ou excluída) e na reconexão, como o web; guardar o `criado_em` (Room) para o "Usuário desde" (CON-11, AUT-11, FC-222) — `EventoSocket.ContatosAtualizados` e a reconexão no `SyncManager`; `criado_em` no Room (v12). No emulador, o C mudou o nome e a "Nova conversa", aberta, acompanhou ✔ 08e2e77

### 2.10 Grupos (FC-211, FC-212, CON-07, CON-08)
- [x] Tela "Criar grupo": "Nome do grupo", busca, checkboxes de contatos — `CriarGrupo.kt`
- [x] Validações: "Informe o nome do grupo." / "Selecione ao menos um usuário." — `CriarGrupoViewModelTest` + emulador
- [x] `PUT /conversa {descricao, tipo:2}` → `PUT /conversa/usuario` para cada membro **e para mim** → abrir o grupo — em paralelo, sem duplicar; testado no emulador
- [x] Tela "Membros do grupo": `GET /conversa/usuarios?conversa=` (id = `conversa_usuario_id`) — `Membros.kt`; lista vazia = "Você não faz parte deste grupo."
- [x] Renomear: `PATCH /conversa {id, descricao}` → "Grupo renomeado com sucesso." — testado no emulador (conferido no banco)
- [x] Adicionar: seletor de contatos fora do grupo → `PUT /conversa/usuario` — seletor em bottom sheet com quem está fora do grupo
- [ ] Remover (não para mim mesmo): `DELETE /conversa/usuario?id=<conversa_usuario_id>` — ⛔ o servidor só aceita remover o próprio vínculo (403 para os outros; o botão do web sempre falha). Não oferecido; a tela explica. Pendência S15
- [x] Sair do grupo: `DELETE /conversa/usuario?id=<meu conversa_usuario_id>` — com confirmação de perigo; volta à lista
- [x] 🆕 `eaa8bac` Tocar no avatar/nome do grupo no cabeçalho do chat abre os dados do grupo (no web, o painel "Dados do grupo"; no Android, a tela "Membros do grupo"); os anexos do grupo entram nessa tela com o 8.6 — avatar e nome clicáveis só em grupo (ação "Membros do grupo" para o TalkBack); testado no emulador ✔ fffcc10
- [x] 🆕 `769bd7d` Imagem ou emoji do grupo na tela do grupo: "Imagem" (recorte 256 px JPEG, upload tipo 2, `PATCH /conversa {id, avatar_anexo_id, emoji:null}`), "Emoji" (`{avatar_anexo_id:null, emoji}`), "Remover"; um tira o outro (CON-15, FC-217) — `AvatarDoGrupo` + `EscolhaAvatarGrupo`; no emulador: emoji, imagem e remover conferidos no servidor ✔ 943dbdb
- [x] 🆕 `e33ecba` Imagem ou emoji já ao criar o grupo ("Criando..."); `PATCH /conversa` depois de incluir os membros (CON-07, FC-217) — no emulador, "Aniversario" nasceu com 🎂 ✔ 943dbdb

### 2.11 Presença e conexão (FC-213, FC-214, PRE-01, GER-02)
- [x] `PresencaRepository`: conjunto de ids online a partir de `GET /contatos/online` + WS 60 `{usuario_id, online}` — `PresencaRepositorio` (+ teste)
- [x] Bolinha verde na lista, no cabeçalho do chat (direta) e nos contatos — lista, cabeçalho do chat e contatos ("Nova conversa")
- [x] Banner "Sem conexão em tempo real", depois de 5 s desconectado, com "Tentar agora" — `FaixaSemConexao` + `ConexaoTempoReal.semTempoReal` (+ `ConexaoTempoRealTest`); texto do web
- [x] Atualização periódica de 8 s (mensagens novas + chamadas pendentes) só enquanto o socket está fora, como o web (§1.4 do doc 03) — `ConexaoTempoReal` → `SyncManager.atualizacaoPeriodica` (+ teste)
- [x] **Teste:** abrir e fechar o web com outro usuário → a bolinha acende e apaga no celular — no emulador com um 2º cliente (Node, conta B): bolinha e "digitando" acendem e apagam

---
- [x] 🆕 `b8ea0c2`/`769bd7d` Presença ativo/ausente/offline: `GET /contatos/presenca` no lugar de `/contatos/online`; WS 60 com `estado` e `visto_em` (guardar o último `visto_em`; chega também o meu próprio estado); bolinha verde (ativo) e amarela (ausente) (PRE-01, FC-215) — `PresencaRepositorio.presencas`; a amarela é proposta (`cores.md`, pergunta 13). No emulador, com o C pelo WebSocket: verde, amarela e o visto por último ✔ c7bef01
- [x] 🆕 `769bd7d` Enviar o WS 63 `{tipo:63, ativo, conversa_id}` pelo ciclo de vida: ativo em primeiro plano, `conversa_id` = chat aberto, `ativo:false` em segundo plano; só reenviar quando muda — sem isso o Android aparece "ativo" para os outros enquanto o socket está aberto (PRE-02, FC-215) — vai depois do meu WS 60 (o login no socket já valeu) e de novo a cada login. No emulador, o C recebeu: "aberta" ao sair e voltar ao chat, "ausente" ao ir para segundo plano e "offline" 10 s depois ✔ c7bef01
- [x] 🆕 `769bd7d` Subtítulo da direta: "nesta conversa", "ativo agora", "ausente", "visto por último hoje às HH:MM" / "ontem às" / "em dd/MM às" (`GET /conversa/presentes` ao abrir, WS 63 `aberta`); " · nesta conversa" nos membros do grupo (PRE-03, FC-216) — `subtituloPresenca` (+ testes de hoje/ontem/data no fuso); "nesta conversa" em azul. No emulador: "nesta conversa", "ativo agora", "ausente" e "visto por último hoje às 23:27" ✔ c7bef01
- [x] 🆕 `17c49a4` Subtítulo da direta com o visto por último: "ausente · visto por último …" e, com a pessoa ausente, "nesta conversa · visto por último …" (PRE-03, FC-226) — `subtituloPresenca` com `VistoPorUltimo`; no emulador, com o C pelo WebSocket: "nesta conversa · visto por último hoje às 04:21" e "ausente · visto por último hoje às 04:21" ✔ 7726b40
- [x] 🆕 `17c49a4`/`331083b` (opcional) Parado em 30 s: com o app na frente e sem toque por 30 s, mandar `{ativo:false, conversa_id:<aberta>}` (ausente e ainda "nesta conversa", como o web); o primeiro toque volta a ativo (PRE-02, FC-226) — `UsoDoApp`: toque nas Activities (`onUserInteraction`) e o texto digitado no chat; no emulador, o C recebeu o A "ausente" ainda na conversa e "ativo" depois do toque ✔ 7726b40

## Etapa 3 — Mensagens (núcleo)

> Executada em 2026-10-07 na branch `reescrita` (`docs/historico/2026-10-07-06` e `-07`), testada no emulador contra o servidor de dev. Os itens abertos dependem das etapas 4 (anexos, microfone), 6 (chamadas), 7 (menu, salto para mensagem) e 8 (perfil, pesquisa).

- [x] Criar o módulo `:feature:chat` (adiado da 1.2) — `feature/chat` (`ChatViewModel`, `ChatTela`, `Bolhas`)
### 3.1 Tela de chat (FC-300, CON-09)
- [x] Cabeçalho: voltar, avatar (toque → perfil do outro), título, bolinha online — 🔄 voltar, avatar com bolinha, título; o toque no avatar abre o perfil na etapa 8 (AUT-10) — concluído depois (conferido em 2026-10-09): o toque no avatar abre o perfil (8.4) ✔ 4d53ba8
- [x] Subtítulo: direta → "online"/nada; grupo → nomes dos membros; digitando/gravando substitui — digitando/gravando com os textos do web; direta "online"; grupo com os nomes dos membros
- [x] Ações do topo: chamada de voz, chamada de vídeo, pesquisa, membros (grupo) — 🔄 voz e vídeo (avisam "As chamadas chegam na etapa 6") e membros no grupo; a pesquisa entra na etapa 8 — concluído depois (conferido em 2026-10-09): voz e vídeo ligam de verdade (6.4, ✔ cf43b1f); a pesquisa fica no "⋮" (8.2, ✔ 28cef66)
- [x] Lista: `LazyColumn` com `reverseLayout` — itens ao contrário, a mais nova é o item 0
- [x] Campo de mensagem + botão Enviar/Microfone + botão de anexo — 🔄 campo + Enviar; microfone e anexo entram na etapa 4 — concluído depois (conferido em 2026-10-09): anexo (4.2, ✔ c5cefbb) e microfone (4.6, ✔ 399bae5)

### 3.2 Carregar e paginar (FC-301, MSG-01)
- [x] Abrir: `GET /mensagens?conversa=X&mensagemreferencia=0&mensagensprevias=80&mensagensseguintes=0` (máximo de 100 por chamada) — `MensagensRepositorio.carregarRecentes` (+ `MensagensTest`)
- [x] Mostrar o que está no Room antes da rede — o Room aparece na hora; a rede só acrescenta
- [x] Rolar para cima: `mensagemreferencia=<mais antiga>&mensagensprevias=60`; parar quando vier vazio — `carregarAnteriores`: descarta a de referência (o servidor a inclui); 0 = começo (+ teste)
- [x] Rolar para baixo (depois de um salto): `mensagemreferencia=<mais nova>&mensagensseguintes=60` — `carregarSeguintes` (mesma regra)
- [x] Ordem: `coalesce(visivel_em, inserida)`, depois `id`; ids negativos (enviando) no fim — `ordenarMensagens` em `core/model/Chat.kt` (+ `ChatTest`)
- [x] Indicadores "Carregando mensagens anteriores/seguintes" — 🔄 "Carregando mensagens anteriores…" no topo; o de "seguintes" entra com o salto para uma mensagem (etapa 7) — concluído depois (conferido em 2026-10-09): o de "seguintes" não se aplica: o salto (7.5) traz o caminho todo até a mensagem, sem buraco, com a barra de progresso enquanto busca ✔ 2a4cc59
- [x] **Teste:** rolar até o início de uma conversa com 1000+ mensagens sem travar — no emulador: conversa com 1050 mensagens, 70 gestos até a "Mensagem número 1" (≈17 páginas de 60), sem fechar

### 3.3 Classificação e bolhas (FC-302, FC-303, MSG-07)
- [x] Portar `classificarMensagem.ts` com a prioridade: oculta > chamada > imagem > enquete (tipo 8, mesmo com referência) > figurinha > código > emoji > com referência > texto curto > padrão — `classificarMensagem` em `core/model/Chat.kt`; "só emojis" por faixas de código (o regex de propriedades Unicode difere entre Android/ICU e JVM)
- [x] Testes unitários copiando os casos do web — `ChatTest` (14 casos, inclusive todos os do `classificarMensagem.test.ts`)
- [x] Bolha padrão (texto multi-linha) e bolha curta (≤ 60 caracteres, uma linha, hora ao lado) — `TextoCurto` (hora ao lado) e `CorpoPadrao` (hora embaixo)
- [x] Bolha só de emojis (fonte grande, sem fundo) (MSG-14) — `BolhaEmoji` (40 sp, sem fundo)
- [x] Placeholders para imagem, figurinha, código e citação (preenchidos nas etapas seguintes) — `Marcador` para imagem/arquivo/áudio/figurinha; código em bloco monoespaçado com a linguagem; citação com o resumo do web
- [x] Placeholder da votação (tipo 8): "📊 Votação" + "Abra no computador para votar" (a bolha nunca fica vazia; a bolha real vem na 7.12) — "📊 Votação" + "Abra no computador para votar"

### 3.4 Mensagem oculta (FC-304, MSG-16)
- [x] `excluida_em != null` → bolha "Mensagem oculta" + hora/status — `BolhaOculta`
- [x] Toque alterna revelar/ocultar o conteúdo original
- [x] Sem menu e sem reações; fora da galeria de imagens — 🔄 ainda não há menu nem reações (etapa 7 respeita); galeria na etapa 4 — concluído depois (conferido em 2026-10-09): o menu só abre para mensagem que não está oculta (7.1) e a galeria pula as ocultas ✔ 52d6d03
- [x] Citação de mensagem oculta → "Mensagem oculta" sem conteúdo — `resumoCitacao` → "Mensagem oculta"

### 3.5 Bolha de chamada (FC-305, MSG-13)
- [x] Ler o JSON do conteúdo tipo 6: `{chamada_id, tipo, status, iniciada, finalizada, duracao, participantes[]}` — `ChamadaConteudoDto` + `lerChamadaDaMensagem` (datas sem fuso; JSON inválido → nulo) + teste com a fixture
- [x] Título: "Chamada de áudio"/"Chamada de vídeo" (+ " em grupo" se > 2) — `BolhaChamada`
- [x] Direta: "<remetente> · mm:ss" ou o status ("Recusada", "Perdida", "Cancelada")
- [x] Grupo: lista de participantes com a duração ou o status
- [x] Cores: verde (encerrada), vermelho (recusada/perdida); sem status de entrega — ícone verde (`chamadaRecebida`) / vermelho (`chamadaPerdida`), cores do FMX; sem status de entrega
- [x] Toque → ligar de novo (mesmo tipo) — 🔄 toque chama `aoLigar` (hoje só o aviso; liga de verdade na etapa 6) — concluído depois (conferido em 2026-10-09): liga de verdade (6.4) ✔ cf43b1f
- [x] 🆕 `964ed72` "Ver chat da chamada" / "Esconder o chat da chamada" na bolha da ligação com `chat_chamada_id`: o chat só leitura ("Ninguém escreveu no chat da chamada.", "Abrir o chat completo") (CHA-26, FC-727) — 🆕 `e33ecba`: os conteúdos como no chat (imagem com visualizador, áudio, arquivo, figurinha) — `ChatDaChamada` (`core:ui`); no emulador, a ligação 1179 mostrou o chat 15 e abriu o grupo ✔ e773a8e

### 3.6 Separadores e hora (FC-306, MSG-02)
- [x] Separador de dia ("seg., 05/10/2026" ou "Hoje"/"Ontem") — "Hoje"/"Ontem"/"qua., 07/10/2026"; dia pela data efetiva
- [x] Grupo: nome do remetente acima das bolhas recebidas quando muda o remetente — `ItemChat.Bolha.mostrarRemetente` (só o primeiro nome, como o servidor manda)
- [x] Hora `HH:mm` formatada direto do `Instant` (nada de `toString()`, ver #29) — `horaDa` com `DateTimeFormatter` no fuso do aparelho

### 3.7 Enviar texto (FC-307, ENV-01)
- [x] Ao enviar: criar a mensagem otimista com id negativo e `enviando=true` no Room — `EnvioMensagens.enviarTexto` (+ teste)
- [x] Guardar em `EnvioPendente` e disparar o `EnvioWorker` (WorkManager, com rede) — `envio_pendente` + `EnvioWorker` (`@HiltWorker`, rede obrigatória, `APPEND_OR_REPLACE`); WorkManager iniciado pelo app com o Hilt
- [x] 🆕 Rede sem internet confirmada (Wi-Fi do trabalho, 2026-11-10): o `NetworkType.CONNECTED` pede a internet validada e a mensagem ficava presa na fila. Pedido de rede próprio sem `VALIDATED` (trabalho renomeado, o antigo é cancelado) e a fila sai na hora com o tempo real conectado (`enviarAoConectar`, a cada reconexão e mensagem nova); no emulador com `-dns-server` que não responde (rede sem `IS_VALIDATED`): a mensagem presa saiu ao atualizar por cima, e a nova em 40 ms ✔ 4f091a2
- [x] **Teste:** no celular, no Wi-Fi do trabalho, com a `v2.0.0-teste.2` — registro de 2026-11-10 (Galaxy A25, Android 16): com o Wi-Fi "sem internet" de volta, as 2 mensagens presas desde a `teste.1` saíram assim que o tempo real conectou (52 e 36 ms), e as novas em 18–80 ms; o worker não duplicou (histórico `2026-11-10-02`)
- [ ] 🆕 Servidor de endereço interno nos dados móveis (registro de 2026-11-10): das 13:32 às 14:33 o celular ficou nos dados móveis, e o `10.0.5.78` não responde pela operadora (15 s e `SocketTimeoutException` em tudo). Registrar todas as redes (não só a padrão); com o Wi-Fi ligado por trás e o servidor interno, usar o Wi-Fi nas conexões do app; aviso claro na faixa "fora do ar" ⛔ decidir com a pessoa
- [x] Worker: `PUT /mensagem {conversa_id, conteudos:[{ordem:1, tipo:1, conteudo}]}` → trocar o id negativo pelo real — `processarPendentes`: em ordem; troca pela real (`mensagemreferencia=id`) ou, se não vier, grava a otimista com o id real (+ teste)
- [x] Erro definitivo → marcar a mensagem como "falhou" com o botão "Reenviar"/"Apagar" — regra (4xx ou 5 erros do servidor → `falhou`; sem rede não conta) + botões "Reenviar"/"Apagar" embaixo da bolha
- [x] O texto do campo só é limpo depois de salvo no Room (nunca se perde) — o campo só limpa no retorno do `enviar` (depois de gravar no Room), e só se o texto não mudou nesse meio-tempo
- [x] Após enviar: rolar ao fim e atualizar a lista de conversas — `EventoChat.RolarAoFim`; a lista de conversas atualiza ao terminar o envio (`processarPendentes`)
- [x] 🆕 Placeholder do campo como o web (desde o campo rico, ENV-21): "Digite uma mensagem" — era "Mensagem"; achado ao testar o chat da chamada (o mesmo nome de recurso em `feature:chamada` com outro texto) ✔ fffcc10
- [x] **Teste:** enviar em modo avião → religar → a mensagem sai sozinha — no emulador, derrubando a API (`docker stop api`): ficou "Enviando" (relógio), saiu sozinha quando a API voltou, virou "Enviada", sem duplicar

### 3.8 Lida e status (FC-308, FC-309, MSG-04, MSG-08, MSG-10)
- [x] Detectar as mensagens visíveis na tela (de outros, não visualizadas, app em primeiro plano) — `snapshotFlow` dos itens visíveis, só com a tela `RESUMED`; o ViewModel filtra (de outros, não lidas, id > 0) (+ teste)
- [x] Para cada uma: `POST /mensagem/visualizar {conversa, mensagem}` (fila serial; trocar por lote quando S9 existir) — `MensagensRepositorio.marcarLida`: fila serial, uma vez por mensagem, tenta de novo se falhar (+ teste)
- [x] Descontar o contador da conversa (otimista); ao chegar a 0, cancelar a notificação da conversa — 🔄 desconta o contador e marca lida no Room na hora (+ teste); cancelar a notificação entra na etapa 5 — concluído depois (conferido em 2026-10-09): a notificação some com o contador zerado (NOT-03, 5.6) ✔ 199ce1b
- [x] Ícone de status nas minhas mensagens: relógio → ✓ → ✓✓ cinza → ✓✓ cor primária — relógio → ✓ → ✓✓ cinza → ✓✓ azul (`statusLida`); ⚠ vermelho se falhou
- [x] WS 3 `{grupo:conversaId, mensagens:"12,13"}` → `GET /mensagem/status?conversa=&mensagem=12,13` → atualizar `recebida`/`visualizada`/`reproduzida`/`excluida_em` — `SyncManager`; **corrigido**: o status dessa rota é o agregado de todos os destinatários, então só é aplicado nas minhas mensagens (`atualizarStatusDaMinha`); ocultar vale para todas (+ teste no `SyncManagerTest` e no `BancoTest`)
- [x] Se algum id do WS 3 não está carregado e a conversa está aberta → recarregar — `SyncManager`: id do WS 3 fora do cache → busca as seguintes da conversa (sempre, não só com a conversa aberta). Necessário para o resumo de chamada, que só chega por WS 3 (+ teste)
- [x] **Teste:** ler no web → o ✓✓ do celular fica azul sem recarregar — no emulador com um 2º cliente (Node, conta B) lendo as mensagens: ✓✓ ficou azul sozinho
- [x] 🆕 `769bd7d` Confirmação de leitura na bolha: quem recebe marca "Confirmar leitura" → "Leitura confirmada" (`POST /mensagem/confirmar`); quem enviou vê "Aguardando confirmação" / "Confirmada por N de T" / "Confirmada por N" e a lista de quem confirmou; WS 8 (MSG-21, FC-521) — 🆕 `6d20ff7`/`e33ecba`: a caixa só para quem está na lista (`pode_confirmar`); a dica com "Falta confirmar" (`destinatarios`); WS 65 — chip antes das reações (caixa ou "Aguardando"/"Confirmada por N de T"); o toque abre quem confirmou e "Falta confirmar" (folha, em vez do passar o mouse); confirmar relê a mensagem. No emulador: o B confirmou e o chip mudou sozinho (WS 8); o A confirmou a do B ✔ 32de350
- [x] 🆕 `769bd7d` Pedir confirmação: "+" › "Confirmar leitura", faixa "A mensagem vai pedir confirmação de leitura" com X "Não pedir confirmação"; vale só para a próxima mensagem (`pede_confirmacao:true`) (ENV-24, FC-521) — 🆕 `e33ecba`: em grupo, o modal "Quem precisa confirmar" ("Filtrar por nome", "Todos (N)", "Pronto") e a faixa com " de todos"/" de N pessoas" e "Escolher" (`confirmacao_usuarios`) — direta na hora; grupo com o "Quem precisa confirmar" (todos marcados = sem lista); vale para texto, figurinha, código e gravação; a otimista já aguarda ✔ 32de350

### 3.9 Linha "Últimas", FABs e links (FC-310, FC-311, MSG-03, MSG-05, MSG-11)
- [x] Linha "Últimas" antes da primeira não lida (posição fixada ao abrir; fica até sair da conversa) — decidida uma vez só depois da 1ª carga; não pula enquanto lê (+ teste). **Corrigido no emulador**: a tela se posicionava antes da decisão quando o Room já tinha mensagens
- [x] Ao abrir com não lidas: posicionar a primeira não lida no topo; sem não lidas: ir ao fim — primeira não lida no topo; sem não lidas, o fim
- [x] FAB "ir para o final" quando estiver longe do fim — `SmallFloatingActionButton` quando o 1º visível passa do 6º item
- [x] FAB "Há novas mensagens" quando chegar mensagem com o usuário longe do fim — aparece quando chega mensagem de outra pessoa com a lista longe do fim
- [x] 🆕 Perto do fim, a lista acompanha a mensagem que chega — o `LazyColumn` mantinha na tela o item visível (pela chave) e a nova ficava escondida embaixo, sem aviso; agora rola até ela (achado no emulador com uma mensagem de imagem do B) ✔ 389e66d
- [x] Links clicáveis (`https?://` e `www.`) com as regras de pontuação do web; abrir no navegador — `separarTexto` + `LinkAnnotation.Url` (abre no navegador); menção abre a conversa direta (`LinkAnnotation.Clickable`); testado no emulador (o "." final fica fora do link)

### 3.10 Digitando (FC-312, ENV-15)
- [x] Ao digitar texto não vazio: `POST /conversa/digitando {id: conversaId}`, no máximo 1 a cada 2,5 s (o último é adiado, não descartado) — `ChatViewModel.aoDigitar` (+ teste com tempo virtual)
- [x] Resetar o throttle ao enviar — (+ teste)
- [x] Receber o WS 4 `{conversa_id, usuario_id}`; ignorar o meu; expirar em 4 s; sumir quando chegar mensagem — `PresencaRepositorio` (etapa 2) + `atividadeDaConversa` ignora o meu
- [x] Textos: "Digitando…", "Ana está digitando…", "Ana e Beto estão digitando…", "Ana, Beto e Caio…", "… e outras N pessoas…" — `textoAtividade` com os textos do web (+ plural "outra/outras")
- [x] Quem não é contato: "Usuário #id" — `atividadeDaConversa`

### 3.11 Deep link (FC-314, CON-12)
- [x] Abrir `chat/{id}` pela notificação → **recarregar as mensagens** antes de mostrar — o chat sempre recarrega as recentes ao abrir (`carregarRecentes`), venha de onde vier
- [x] Com `mensagem={id}` → ir para a mensagem (usa a 6.3) — com o "ir para a mensagem" do 7.5. Achado junto: com um chat aberto, o link (ou a notificação) de outra conversa não trocava a tela (o `launchSingleTop` reaproveitava a entrada do topo); agora o chat do topo é trocado. No emulador: com o "Grupo de teste 2" aberto, `conversa://chat/3?mensagem=104` abriu o outro grupo já na mensagem, e o voltar levou à lista ✔ 2a4cc59

---

## Etapa 4 — Anexos e mídia

- [x] Criar o módulo `:core:media` (adiado da 1.2) — Media3 1.11.1 (`media3-exoplayer`); por enquanto só o player de áudio ✔ 1ceaad0
### 4.1 Upload (FC-400, ANX-02)
- [x] Calcular o SHA-256 em streaming (`DigestInputStream`, sem carregar o arquivo inteiro) — `calcularSha256` (blocos de 64 KB) em `core/data/anexos/AnexosRepositorio.kt` (+ teste)
- [x] `PUT /anexo {identificador, tipo, nome, extensao (≤ 10), tamanho}` — nome ≤ 255, extensão minúscula ≤ 10; acima de 1 GiB nem começa (+ teste)
- [x] Resposta "não existe" → URL assinada de upload (vale 300 s)
- [x] Resposta "já existe" → `id` (string) + URL de download → pular o upload — não sobe nada e guarda a URL devolvida como a de leitura (+ teste) — 🆕 2026-11-15: o servidor diz "já existe" também ao anexo pendente, cujo envio parou no meio (pegadinha 38, S43); agora o app confere (linha abaixo)
- [x] 🆕 `d9b2646` "Já existe" também passa pelo `POST /anexo/confirmar`, que olha o armazenamento: com o arquivo lá, segue (e marca o pendente que já tinha subido); sem o arquivo, 400 "Arquivo não encontrado no armazenamento" e a mensagem falha em vez de ir com o anexo quebrado (achado no emulador com o Garage; + 2 testes) ✔ 23238bf
- [x] `PUT` do arquivo na URL assinada (streaming, `RequestBody` a partir do `ContentResolver`) com progresso — `RequestBody` em fluxo com progresso, sem token (+ teste com MockWebServer conferindo os bytes); no emulador, 2 imagens da galeria subiram pelo proxy com o tamanho exato no MinIO ✔ 389e66d
- [x] `POST /anexo/confirmar?identificador=` (na **query**) — (+ teste)
- [x] URL vencida no meio → pedir de novo — 403 do MinIO → pede outra URL uma vez (+ teste) — 🆕 2026-11-15: nunca chegou a subir de novo, nem com o MinIO; o segundo `PUT /anexo` responde "já existe" ao pendente (S43 no doc 08)
- [x] 🆕 `d9b2646` Anexos no Garage: a URL vencida dá **400** (`InvalidRequest`, "Date is too old"), não 403; a assinatura errada, 403 — `urlAssinadaRecusada` (400 ou 403) no envio, no `FetcherAnexo` e no `ArquivosLocais`; `proxy-dev` com `URL_VENCIDA=1` responde como o Garage (400) e `URL_VENCIDA=403` como o MinIO (+ testes) ✔ 23238bf
- [x] 🆕 **Teste:** no emulador, com o Garage e `URL_VENCIDA=1` (primeiro `PUT` recusado): `PUT /anexo` "já existe" → `confirmar` 400 → a bolha fica "Não enviada" (Reenviar/Apagar); sem as recusas, a imagem nova sobe (`confirmar` 200) e a mesma de novo vai só com `PUT /anexo` + `confirmar` 200 ✔ 23238bf
- [x] Tudo dentro de um `UploadWorker` (sobrevive a fechar o app) — o mesmo `EnvioWorker` da 3.7 sobe os anexos antes de mandar a mensagem; o identificador de cada anexo é gravado na fila assim que sobe (nova tentativa não sobe de novo) (+ teste)
- [x] **Teste:** um vídeo de 200 MB sobe sem estourar a memória; o mesmo arquivo de novo não sobe — no emulador, 200 MB (`dd`) pelo seletor de documento: subiu inteiro (209.715.200 bytes no servidor) com a memória do app estável (PSS ~116–125 MB durante todo o envio); de novo: só `PUT /anexo` (já existe) e `PUT /mensagem`, nada para o `/storage` ✔ 389e66d

### 4.2 Fila e envio de anexos (FC-401, FC-402, ANX-01, ANX-03)
- [x] Botão de anexo → Galeria (Photo Picker múltiplo), Câmera, Documento (`OpenMultipleDocuments`) — `BotaoAnexar` no campo; `takePersistableUriPermission` (o envio pode ser depois, pelo WorkManager); câmera grava em `cache/camera` pelo `FileProvider` (sem permissão de câmera). No emulador: 2 fotos da galeria, PDF por documento e foto da câmera enviados ✔ 389e66d
- [x] 🆕 `77c7821` Câmera com foto **ou vídeo** e prévia com legenda ("Adicione uma legenda...", "Refazer", "Enviar" na hora, o arquivo antes da legenda); o item aparece com a permissão `imagem` ou `video` (ANX-20, FC-426) — escolhe "Tirar foto"/"Gravar vídeo"; a permissão de câmera do aparelho é pedida no toque; no emulador, foto com legenda e vídeo de 4 s ✔ 0128e8a
- [x] Fila acima do campo: miniaturas (imagem), ícone + nome + tamanho (outros), "Remover" — `FilaAnexos`; Enviar habilitado só com anexos (testado no emulador) ✔ 389e66d
- [x] 🆕 Devolver o acesso aos arquivos ao sair da fila (enviada, descartada ou removida do campo) e apagar a foto da câmera; o Android limita as permissões guardadas por app — `FontesArquivo.liberar` + `EnvioMensagens.desistirDoArquivo`; arquivo ainda usado por outra mensagem da fila não é liberado (+ teste; no emulador a foto some de `cache/camera` ao enviar e ao remover) ✔ 389e66d
- [x] Tipo: `image/*` → 2; `audio/*` → 4; gravação do microfone → **5**; resto → 3 (vídeo = 3 com extensão) — `tipoPorMime` + `ehVideo` (extensão, como o web) em `core/model/Chat.kt` (+ teste); a gravação é sempre 5
- [x] Mensagem: [encaminhados] → texto → figurinha → arquivos, com `ordem` 1..n — 🔄 texto (ordem 1) → arquivos na ordem escolhida (+ teste; no emulador o banco gravou texto=1, imagens=2 e 3); encaminhados e figurinha entram nas etapas 7 — concluído depois (conferido em 2026-10-09): encaminhados (7.6) e figurinha (7.8) entraram na ordem ✔ 61d6a2c
- [x] Erro em qualquer upload cancela a mensagem inteira (como no web) — arquivo inacessível, grande demais ou recusado → a mensagem inteira vira "falhou"; sem rede espera (+ teste)
- [x] Indicador de upload (nome, barra, %) na bolha otimista — `EnvioMensagens.progresso` (fração por mensagem) → barra na bolha (`LinhaMensagem(progresso)`), com o nome do arquivo e o relógio de "enviando"; visto no emulador com o arquivo de 200 MB (sem o número em %, a barra basta) ✔ 389e66d

### 4.3 URLs assinadas (FC-403, ANX-14)
- [x] `GET /anexo?identificador=` → `{url}` — `AnexosRepositorio.url`
- [x] Cache identificador → (url, expira_em) — vale até 1 min antes dos 600 s (+ teste)
- [x] Coil 3 com o OkHttp compartilhado e chave de cache = identificador (não a URL) — modelo `AnexoRemoto(identificador)` + `FetcherAnexo` no `:app`: cache de memória (`Keyer`) e de disco pelo identificador; já no disco, nem pede URL ao servidor (no emulador: reabrir a conversa = 0 pedidos); o OkHttp do app já não manda o token para o MinIO ✔ 389e66d
- [x] Imagem falhou (403/expirada) → renovar a URL e tentar uma vez — dentro do `FetcherAnexo` (a primeira versão, na tela, trocava o modelo do `AsyncImage` e o Coil não refazia o pedido). Testado com `URL_VENCIDA=1 node ferramentas/proxy-dev.mjs` (403 na primeira leitura de cada arquivo): as 3 imagens renovaram a URL e apareceram ✔ 389e66d
- [x] 🆕 Download de anexo (abrir arquivo, áudio) com URL vencida → pedir outra e tentar uma vez — `ArquivosLocais.baixar` só esquecia a URL e falhava ("Falha ao baixar (403)") (+ teste) ✔ 1ceaad0
- [x] 🆕 `d9b2646` Leitura no Garage: a URL vencida dá 400 — imagem (`FetcherAnexo`), áudio e arquivo (`ArquivosLocais`) renovam com 400 ou 403; o quadro do vídeo já tentava de novo com qualquer falha. No emulador com `URL_VENCIDA=1`: imagens, áudio (tocou) e quadro do vídeo renovaram a URL (+ teste do 400) ✔ 23238bf

### 4.4 Imagens e vídeos (FC-404, FC-408, ANX-04, ANX-05)
- [x] Bolha de imagem (proporção preservada, hora sobre a imagem) — `BolhaImagem` (até 260×320 dp, hora e status por cima, barra de envio); imagem com texto vai na bolha padrão. Testado no emulador (galeria e câmera; a imagem enviada volta pelo servidor) ✔ 389e66d
- [x] Visualizador em tela cheia: pager com todas as imagens e vídeos da conversa (exceto ocultas) — `VisualizadorImagens` aberto pelo toque na imagem ou no vídeo; `imagensDaConversa` inclui vídeos (tipo 3 com extensão de vídeo) (+ teste); legenda e "Abrir com…" embaixo, fora da área da mídia. Testado no emulador ✔ 0168bd6
- [x] Zoom com pinça e duplo toque; legenda = textos da mesma mensagem; tira de miniaturas — pinça e duplo toque (sem zoom o arrasto troca de imagem); legenda = remetente, hora e textos; `TiraMiniaturas` (a atual em destaque, toque vai até ela; vídeo com o play). Testado no emulador ✔ 0168bd6
- [x] Vídeo na bolha: primeiro quadro + ícone de play — `VideoNaBolha` + `QuadroVideo`/`FetcherQuadroVideo` (`MediaMetadataRetriever` pela URL assinada, lê por partes; o quadro fica no cache de disco do Coil; URL vencida tenta de novo; arquivo local enquanto envia). No emulador: vídeo gravado da tela, enviado pela galeria e recebido do B ✔ 0168bd6
- [x] Vídeo no visualizador: Media3 com controles — `ReprodutorVideo` (`:core:media`, `PlayerView` do `media3-ui`): toca só na página visível, solta o player ao sair, pega o foco de áudio (o áudio da conversa pausa). No emulador: o vídeo de 6 s do B tocou pela URL assinada ✔ 0168bd6
- [x] Ações do visualizador: compartilhar, baixar — "Abrir com…", "Compartilhar" (baixa para o cache e abre o compartilhar do Android) e "Baixar" (Downloads/Conversa). Testado no emulador ✔ 45f269f
- [x] 🆕 `e33ecba` Zoom no ponto da pinça (hoje amplia em torno do centro) (ANX-04, FC-420) — `ZoomImagem.aplicar` (+ 4 testes) com o centro da pinça do `rememberTransformableState`; o duplo toque amplia no ponto tocado; o arrasto fica na área da imagem. No emulador: duplo toque na porta da foto, que ficou no lugar com 2,5x (a pinça de dois dedos não dá pelo `adb`) ✔ b3bcb0c

### 4.5 Áudio (FC-405, ANX-10)
- [x] `PlayerUnico` (Media3): só um áudio toca por vez — `PlayerAudio`/`PlayerMedia3` (singleton, foco de áudio, pausa ao desconectar o fone, posição a cada 200 ms); a chave é conversa:mensagem:ordem. No emulador: tocar o segundo para o primeiro ✔ 1ceaad0
- [x] Bolha de áudio: play/pause, barra com seek, `mm:ss`; nome do arquivo (tipo 4) ou só o player (tipo 5) — `PlayerNaBolha` (barra fina própria: tocar ou arrastar; o `Slider` do M3 é grande demais para a bolha); o estado chega por `LocalAudio` (fluxo) para a posição não recompor a lista. No emulador: WAV de 7 s e 4 s do B, pausa, pular para 75% (00:05), fim volta ao início ✔ 1ceaad0
- [x] Download sob demanda para o cache: arquivo `.part` → rename ao terminar — `ArquivosLocais.baixar` (o mesmo do "Abrir"), só no primeiro play; agora com URL vencida → pede outra e tenta de novo (+ teste `ArquivosLocaisTest`; achado no emulador com `URL_VENCIDA=1`) ✔ 1ceaad0
- [x] Áudio de outro não ouvido: botão verde; o primeiro play chama `POST /mensagem/reproduzir {conversa, mensagem}` — verde = `waveform` do FMX (o FMX não tem cor de "não ouvido"); `MensagensRepositorio.marcarReproduzida` (Room otimista + uma chamada; não marca lida) (+ testes). No emulador: `mensagem_status.reproduzida` gravado só no áudio tocado ✔ 1ceaad0
- [x] Parar o áudio ao sair da conversa ou ao começar uma chamada — 🔄 sair da conversa: `ChatViewModel.onCleared` para o áudio dela (+ teste; no emulador, 0 players ativos depois de voltar); a chamada (etapa 6) deve chamar `PlayerAudio.parar()` — concluído depois (conferido em 2026-10-09): a chamada para o áudio ao começar (`SistemaChamada`) ✔ 5837aec
- [x] 🆕 `f351190` Velocidade do áudio: botão 1x → 1,5x → 2x → 3x no player, a mesma para todos os áudios, guardada no aparelho (ANX-18, FC-422) — `PlayerAudio.velocidade` (`SharedPreferences`), botão "1x" ao lado da barra; no emulador, 1x → 1,5x → 2x → 3x → 1x ✔ 08e2e77
- [x] 🆕 `d244fc8` Áudios em sequência: o áudio que termina toca o próximo, o seguinte na mesma mensagem ou o primeiro da mensagem de baixo; para se essa não tiver áudio (ANX-19, FC-425) — `PlayerAudio.terminados` + `proximoAudio`; no emulador, dois áudios seguidos tocaram em sequência e pararam no fim ✔ 8935111

### 4.6 Gravação de áudio (FC-406, ANX-11, ENV-16)
- [x] Transplantar o `AudioRecorderHelper` (pegar `Exception` em `start()`, #48) — `GravadorMediaRecorder` (`:core:media`): AAC/M4A mono 64 kbps (toca no web, no Windows e no Android), qualquer `Exception` ao abrir o microfone vira "Não foi possível iniciar a gravação"; pausa = fecha o trecho e `juntarTrechos` (MediaMuxer, sem recodificar) monta o arquivo. No emulador: 2 trechos juntados = 42,42 s contínuos (1827 quadros AAC) ✔ 399bae5
- [x] Segurar o microfone ≥ 300 ms e soltar → envia direto — o microfone aparece com o campo vazio (como o web); menos de 1 s é descartado com aviso. No emulador: segurar 3,5 s enviou ✔ 399bae5
- [x] Toque curto (ou arrastar para cima) → modo travado com barra: Descartar, tempo, Pausar/Continuar, Ouvir, Enviar — `BarraGravacao` (textos do web, nível do microfone, ponto piscando); pausada: ouvir com barra de progresso; app em segundo plano pausa a gravação. Testado no emulador ✔ 399bae5
- [x] Arrastar para o lado → cancelar — nada enviado e os arquivos apagados (testado no emulador) ✔ 399bae5
- [x] Enviar como conteúdo **tipo 5** — `audio-<hora>.m4a`, `audio/mp4`, pela mesma fila de envio (o arquivo e a pasta somem do cache depois de enviado) (+ testes `GravacaoTest`) ✔ 399bae5
- [x] Durante a gravação: `POST /conversa/gravando {id}` a cada 2,5 s — também pausada (a gravação continua aberta, como no web) (+ teste); no emulador o B recebeu o WS 5 a cada 2,5 s ✔ 399bae5
- [x] Receber o WS 5 → "Gravando áudio…" em vermelho (prioridade sobre o "digitando") — no cabeçalho (texto e pontos em `gravandoAudio`); a lista de conversas não mostra, igual ao web ✔ 399bae5
- [x] Permissão de microfone pedida na hora, com um launcher só para isso (#32) — `RECORD_AUDIO` no manifesto, pedida ao apertar o microfone; negada: "Sem permissão para usar o microfone…" ✔ 399bae5
- [x] 🆕 `ef13c22` Duração e onda do áudio: mandar `duracao` (s) e `intensidade` (até 200 picos de 0 a 100; o web usa 48) no `PUT /anexo` da gravação e do áudio escolhido; ler os dois nos conteúdos e mostrar a duração antes de tocar e a onda no player, sem baixar o áudio (ANX-10, ANX-11, FC-421) — `MedidorAudio` (MediaExtractor + MediaCodec, pico de cada janela de 10 ms, 48 barras com o `picos` do web, até 30 MB) mede uma vez antes do upload e grava na otimista; Room v10 (`duracao`, `intensidade`); player com a onda (barras de pelo menos 12%, as tocadas na cor cheia) e "atual / total". No emulador: WAV de 6 s → "00:06" e a onda antes de tocar; no servidor, 6,00 s e 48 picos ✔ 2f0b29d

### 4.7 Arquivos e download (FC-407, ANX-09)
- [x] Bolha de arquivo: ícone pela extensão, nome, tamanho, "Baixar"/"Abrir" — `LinhaArquivo`: ícone, nome, "Abrir" e o botão "Baixar"; vídeo com "Baixar vídeo" embaixo (como o web). O tamanho não vem na mensagem (só no anexo): fica sem, para não fazer uma chamada por arquivo ✔ 45f269f
- [x] Baixar: URL assinada → `MediaStore.Downloads` (sanitizar o nome: nada de `../`) — `DownloadsRepositorio`: baixa para o cache (URL renovada, `.part`) e copia para Downloads/Conversa pelo MediaStore (pendente até terminar; erro apaga); roda no escopo do app (sair da conversa não interrompe); Android 9 usa "Salvar como" (sem permissão de armazenamento — não testado, o emulador é Android 16); aviso "salvo em Downloads/Conversa" com "Abrir" (+ testes). No emulador: PDF e foto salvos com o tamanho exato e o PDF abriu pelo aviso ✔ 45f269f
- [x] 🆕 `nomeSeguro` nunca devolve `.` nem `..` (antes `..` passava e o arquivo baixado ou apagado podia sair da pasta) (+ teste) ✔ 399bae5
- [x] Abrir: `ACTION_VIEW` com `FileProvider` — `ArquivosLocais.baixar` (cache, `.part` → renomeia) + `FileProvider` (`caminhos_arquivos.xml`) + `ACTION_VIEW`; no emulador o PDF enviado baixou pelo proxy e abriu no leitor de PDF do sistema ✔ 389e66d
- [x] Notificação de download concluído — agora no canal "Sistema"; no emulador, com a permissão concedida, apareceu ao baixar o PDF. Antes: 🔄 `AvisoDownloadNotificacao` (canal "Downloads", toque abre o arquivo) só publica se notificações estiverem permitidas; a permissão `POST_NOTIFICATIONS` é pedida na etapa 5 — testar lá ✔ 199ce1b

### 4.8 Transcrição (FC-409, ANX-12)
- [x] Abaixo dos áudios (tipos 4 e 5): estado inicial a partir de `transcricao_status`/`transcricao` — `TranscricaoNaBolha` lê da própria mensagem (Room); o resultado vale para todas as mensagens com o mesmo anexo (`MensagemDao.atualizarTranscricao`) ✔ f5d1501
- [x] Botão "Transcrever" → `PUT /anexo/transcricao {identificador}` — `TranscricoesRepositorio.transcrever` (desliga o botão enquanto pede) ✔ f5d1501
- [x] "Transcrevendo…" → `GET /anexo/transcricao?identificador=` a cada 3 s — também quando a mensagem já chega "processando" (pedida por outra pessoa); no escopo do app, até 1 h (+ testes `TranscricoesRepositorioTest`). ⚠ No emulador só deu para testar o servidor sem transcritor (o de dev está com `transcritor_url` vazio); pedir, acompanhar e mostrar o texto ficaram testados por unidade ✔ f5d1501
- [x] Concluída → texto (ou "(nenhuma fala reconhecida)"); erro → "Não foi possível transcrever. Tentar de novo" — e o motivo do transcritor embaixo, como o web ✔ f5d1501
- [x] Esconder o botão se o servidor não tem transcritor (por enquanto: esconder após o primeiro erro de configuração; depois, via S10) — 400 → `desligada` até o fim da sessão; o motivo do servidor aparece no aviso. Testado no emulador ("Transcrição não configurada: defina o parâmetro transcritor_url." e os 4 botões sumiram) ✔ f5d1501
- [x] 🆕 `769bd7d` "Transcrever" só quando o servidor tem transcritor (`GET /recursos` → `transcricao`, 8.8); a transcrição já feita ou em andamento continua aparecendo (ANX-12, FC-419) — `RecursosRepositorio` + `TranscricoesRepositorio.desligada`; no emulador, sem o botão contra o servidor de dev (sem transcritor) ✔ db8bc35

### 4.9 Receber compartilhamento (FC-410, AND-10)
- [x] `intent-filter` `ACTION_SEND`/`ACTION_SEND_MULTIPLE` para `text/*`, `image/*`, `video/*`, `*/*` — na `MainActivity` (`*/*` cobre todos); `lerCompartilhamento` (+ teste); sem sessão, o "Enviar para…" abre depois do login ✔ 1fbfc38
- [x] Tela "Enviar para…" com conversas e contatos — `EnviarParaRotaTela` (`feature/conversas`): conversas na ordem da lista e contatos sem conversa direta (cria ao escolher), busca, resumo do que vai ("1 arquivo", o texto, os ignorados); voltar descarta. No emulador: compartilhado pelo app Arquivos do Android ("Conversa" aparece no compartilhar) ✔ 1fbfc38
- [x] Abrir o chat escolhido com os itens já na fila — `RotaChat(comCompartilhamento = true)`: os arquivos entram na fila e o texto no campo (para revisar antes de enviar). No emulador: texto (via `am start`) e PDF (via app Arquivos) chegaram; o PDF foi enviado e a cópia saiu do cache ✔ 1fbfc38
- [x] 🆕 Segurança do compartilhamento: só `content://` de outro app; `file://` e URIs do próprio app são recusados (senão outro app poderia fazer o Conversa mandar os próprios arquivos privados, como a sessão, para uma conversa); os arquivos são copiados para `cache/compartilhados` na hora (a permissão do compartilhar é temporária e o envio pode ser depois); acima de 1 GiB não entra (+ testes `CompartilhamentosTest`) ✔ 1fbfc38

### 4.10 Extras de mídia (FC-411…414)
- [x] PDF: visualizador com `PdfRenderer` (páginas sob demanda, zoom, "página X de Y") — `VisualizadorPdf` (como o `VisualizadorPdf.vue` do web): "Abrir" num PDF baixa para o cache e abre no app; páginas desenhadas ao rolar (uma por vez no `PdfRenderer`, cache de 48 MB), pinça até 4× e duplo toque 1×↔2×, "Página X de Y", Baixar, Abrir com… e Fechar; PDF protegido/inválido: "Não foi possível abrir o PDF. Tente baixar o arquivo." + Abrir com…. No emulador: PDF de 5 páginas do B, rolagem até a 4 e zoom ✔ 9724037
- [x] Colar imagem do teclado/área de transferência (`contentReceiver`) — o campo passou para `TextFieldState` (o `contentReceiver` só funciona nele; o estado continua local e síncrono); imagem colada é copiada para o cache (mesmas regras do compartilhar) e entra na fila (+ teste). No emulador: digitar, apagar, enviar e o "digitando" continuaram funcionando. ⚠ Colar de verdade não foi testado: o teclado do emulador não tem imagens sem internet, e copiar imagem pelo Chrome pediria aceitar os termos dele ✔ d9d03f1
- [x] HTML anexado: abrir externamente (ou WebView sem acesso a arquivos/cookies) — "Abrir" abre com outro app pelo `FileProvider` (sem WebView no Conversa). No emulador: o Android ofereceu Chrome e HTML Viewer, e a página abriu ✔ d9d03f1
- [x] Economia de dados: com rede limitada, "Toque para carregar" em imagens e vídeos — `EconomiaDados` (`core/data/rede`): conexão lenta (< 150 kbps, como o web bloqueia em 2g) ou Economia de dados do Android numa rede medida; `CarregarSobToque` nas bolhas de imagem e vídeo (o visualizador não bloqueia) (+ testes da regra). ⚠ Não testado no emulador: exigiria mudar a rede ou a Economia de dados do aparelho ✔ d9d03f1

### 4.11 Campo de mensagem rico (FC-415, FC-416, ENV-21)
- [ ] Escrever o ADR com a decisão: campo **simplificado** (faixa de anexos + texto, enviado como [anexos…, texto]) agora × **completo** (blocos intercalados, igual ao web) — ⛔ aguardando a decisão FC-416 (é do usuário). Hoje o campo já está no formato "simplificado" (faixa de anexos + texto), mas manda o texto **primeiro** (ordem do web antes do campo rico), e o FC-416 descreve o simplificado como [anexos…, texto]
- [ ] Simplificado: faixa horizontal de peças acima do campo (miniatura, nome, "×"), na ordem de inserção
- [ ] Simplificado: envio = peças na ordem + o texto por último
- [ ] Completo: modelo `List<BlocoComposicao>` (`Texto(String)` / `Peca(anexo ou figurinha)`) no ViewModel
- [ ] Completo: UI com um `TextField` por bloco de texto e um chip/miniatura por peça, numa coluna rolável (máx. ~40% da tela)
- [ ] Completo: inserir peça no ponto do cursor (divide o bloco de texto em dois)
- [ ] Completo: Backspace no início de um bloco de texto remove a peça anterior e junta os textos
- [ ] Completo: envio na ordem; cada texto vira tipo 1; linhas vazias entre peças descartadas; menção `@[Nome](id)` dentro do texto
- [ ] Figurinha e gravação com o campo vazio vão na hora; com algo escrito, entram como peça
- [ ] **Teste:** enviar [texto, imagem, texto, figurinha] e conferir a mesma ordem no web
- [ ] 🆕 `e33ecba` Código como peça no campo ("Inserir na mensagem"; colar mais de 10 linhas abre a janela) — ⛔ depende da decisão FC-416 (ENV-28, FC-526)

### 4.12 🆕 Localização e trajeto (MSG-25, ENV-30; FC-319, FC-528) — servidor `ac710eb`, web `f351190`
- [x] Modelo e formatação (`PontoMapa`, `Localizacao`; distância, tempo, coordenadas, resumo, "Abrir no Google Maps", polyline do OSRM) e o JSON do tipo 9 (lido e escrito sem `null`, como o servidor confere) ✔ eaa4f42
- [x] `TipoConteudo.LOCALIZACAO` (9) e o rótulo "Localização" nas prévias, na citação, nas atividades e no chat da chamada ✔ eaa4f42
- [x] Bolha: mapa de tiles do OSM (User-Agent do app, "© OpenStreetMap"), o nome do local ou A → B com a descrição do trajeto, e "Abrir no Google Maps" — 🔄 mapa próprio em Compose (tiles pelo Coil, rota e marcadores num Canvas), sem biblioteca de mapa ✔ eaa4f42
- [x] Visualizador: o mapa grande com arrastar e pinça, ruas ou satélite (Esri), o nome e as coordenadas ou a descrição do trajeto — a pinça e o toque duplo ficam para conferir em aparelho ✔ eaa4f42
- [x] Enviar: "+" › "Localização" (permissão de uso `localizacao`), Local ou Trajeto, busca de endereço (Nominatim) e coordenadas digitadas, toque no mapa para marcar, minha posição (permissão de localização do aparelho), rota de carro (OSRM) com debounce; "Enviar" ("Inserir na mensagem" depende da FC-416) — a permissão do aparelho é pedida no toque em "Usar minha posição"; os marcadores não se arrastam (tocar remarca) ✔ e0d3300
- [x] **Teste:** local e trajeto nos dois sentidos com o web (bolha, visualizador, link) — no emulador, o app mandou e mostrou os dois (o JSON conferido pela API é o do web); aberto no web em 2026-10-23: bolha, visualizador e o link do trajeto e do local mandados pelo app ✔ 0cae929

---

## Etapa 5 — Notificações e push

### 5.1 Firebase (FC-600)
> 🆕 2026-10-15: o app precisa funcionar **também sem FCM** (FCM opcional). As linhas desta etapa que dependem do Firebase esperam a decisão do `docs/adr/0002-push-opcional-sem-fcm.md` (5.9).
- [ ] Criar o app Android no projeto Firebase (o mesmo do servidor) — ⛔ precisa do projeto Firebase do usuário (criar o app Android e baixar o `google-services.json` é feito no console dele); o servidor de dev também está sem FCM (`fcm_project_id` vazio)
- [ ] Baixar o `google-services.json` para `app/` (fora do Git ou por variante) — ⛔ idem
- [ ] Aplicar o plugin `com.google.gms.google-services` — ⛔ depende do `google-services.json`
- [ ] Dependência `firebase-messaging` (BOM 34+, sem `-ktx`) — ⛔ idem
- [ ] `ConversaFcmService` com `onNewToken` e `onMessageReceived` — ⛔ idem; quando houver, o `onMessageReceived` chama `SyncManager.ressincronizar()` e o `NotificadorMensagens` faz o resto
- [ ] **Teste:** `onNewToken` dispara na primeira abertura — ⛔ idem

### 5.2 Token (FC-601)
- [ ] No login e no `onNewToken`: `PATCH /dispositivo {id, token_fcm}` — ⛔ depende do FCM (5.1)
- [ ] No logout: `PATCH /dispositivo {id, token_fcm:null}` — ⛔ depende do FCM (5.1)

### 5.3 Canais e permissões (FC-606, FC-607)
- [x] Criar os canais uma vez no `Application`: `mensagens_v1`, `chamadas_recebidas_v1`, `chamada_ativa_v1`, `sistema_v1` — `CanaisNotificacao` (`core/data`); o canal "downloads" da 4.7 virou o "Sistema" (é apagado). No emulador: os 4 canais criados (mensagens e chamadas com importância alta) ✔ 199ce1b
- [x] Pedir `POST_NOTIFICATIONS` depois do login, com explicação — diálogo "Notificações" na tela principal, uma vez ("Agora não" também conta; guardado no `PreferenciasStore`). No emulador: explicação → diálogo do Android → concedida ✔ 199ce1b
- [x] Android 14+: verificar `canUseFullScreenIntent()`; se negado, explicar e levar às configurações — diálogo "Chamadas em tela cheia" na tela principal, uma vez, depois do pedido de notificações (`PreferenciasStore.pediuTelaCheia`); "Abrir configurações" leva à tela do Android, onde a pessoa decide. No emulador: a permissão já vem concedida, então o diálogo não aparece (o caminho "permitida" foi o testado) ✔ 5837aec
- [x] Explicar e pedir a isenção de otimização de bateria (opcional, para chamadas) — 🆕 2026-10-17: sem FCM é necessária (ADR 0002, opção A). Diálogo "Receber com o app fechado" na tela principal, uma vez, depois dos de notificações e tela cheia (`PreferenciasStore.pediuBateria`); abre o pedido do Android. Em Configurações › Notificações, "Uso de bateria" mostra o estado e leva ao ajuste. No emulador: pedido → "Allow" → app na lista de isentos ✔ f4a9be3

### 5.4 Notificação de mensagem (FC-602, FC-603, NOT-01, NOT-02)
- [ ] Push `data {titulo, mensagem, conversa}` → sincronizar (`SyncManager`) → montar a notificação — 🔄 sincronizar → montar já funciona: o `SyncManager.novasDeOutros` avisa as conversas com mensagem nova de outra pessoa e o `NotificadorMensagens` monta a notificação (testado no emulador com o app em segundo plano, dentro dos 10 s em que o WebSocket ainda fica ligado); falta o push (⛔ 5.1)
- [x] MessagingStyle por conversa, com id de notificação = id da conversa (sem colisão) — tag "conversa" + id; montada das não lidas do Room (até 7); grupo com título; categoria mensagem; aparece como "conversa" no Android (atalho) ✔ 199ce1b
- [x] Título = nome do remetente/grupo; avatar como ícone grande; corpo resumido ("Imagem", "Gravação de áudio", "Figurinha", "Arquivo"…) — título e corpo (`resumoDaMensagem`, a mesma regra da citação/web); avatar: `IconesDeAvatar` põe no atalho da conversa a foto, o emoji ou a inicial, e no `Person` a foto de quem mandou. No emulador: o 🎂 do "Aniversario" e a foto de um grupo na notificação ✔ ef281e4
- [x] Com o app aberto (via WS): não notificar se a conversa está aberta na tela — `decidirAviso` (regra do web): na frente com a conversa na tela, nada; na frente em outra tela, só o som; em segundo plano, a notificação (+ teste). `ConversaEmTela` marcada pelo `ON_RESUME`/`ON_PAUSE` do chat. No emulador: com o app na lista, nenhuma notificação ✔ 199ce1b
- [x] Nunca notificar conversas arquivadas — `decidirAviso` (+ teste) ✔ 199ce1b
- [x] Toque → deep link para a conversa — `conversa://chat/{id}` na `MainActivity`. No emulador: o toque abriu a conversa na mensagem ✔ 199ce1b
- [x] 🆕 `d202c06` Notificação de resposta a postagem: "<nome> respondeu a uma postagem" (WS 64), exceto com a conversa aberta, arquivada ou resposta minha (NOT-02, FC-610) — `SyncManager.respostasDePostagem` → `NotificadorMensagens.avisarResposta` (regra `decidirAviso`, nome do contato), na notificação da conversa; "Marcar como lida"/"Responder" marcam as respostas (`marcarPostagensVistas`). No emulador: chegou, o toque abriu o grupo e o "Marcar como lida" zerou o contador no servidor ✔ 6f9a298

### 5.5 Ações da notificação (FC-604, AND-08)
- [x] Resposta direta (RemoteInput) → `PUT /mensagem` no `conversa_id` real → atualizar a notificação — a resposta entra na fila de envio (WorkManager) e a conversa fica lida; a notificação é atualizada com "Você: …" e sai em 2 s (no Android 15+ só cancelar não basta: o sistema segura a notificação respondida até uma atualização). No emulador: a resposta chegou ao servidor e a notificação saiu ✔ 199ce1b
- [x] "Marcar como lida" → `POST /mensagem/visualizar` das mensagens da conversa — `MensagensRepositorio.marcarConversaLida` (espera cada chamada) (+ teste). No emulador: lida no servidor e a notificação saiu ✔ 199ce1b
- [x] Receivers com `goAsync()` ou WorkManager expedited (#42) — `AcoesNotificacaoReceiver` com `goAsync()`; o envio da resposta vai pela fila do WorkManager ✔ 199ce1b

### 5.6 Fechar notificações (FC-605, NOT-03)
- [x] Cancelar ao ler tudo, ao arquivar e ao abrir a conversa — o `NotificadorMensagens` observa as conversas (contador zerado ou arquivada) e a `ConversaEmTela`. No emulador: ler pela notificação e abrir a conversa tiraram a notificação ✔ 199ce1b

### 5.7 Sem serviço permanente (FC-609, AND-07)
- [x] Confirmar que não existe nenhum foreground service fora de chamada — o manifesto não declara nenhum serviço ✔ 199ce1b
- [ ] Em segundo plano, depender só do FCM (as chamadas precisam de S1) — 🆕 2026-10-15: ⏸ revisto pela exigência de funcionar sem FCM (5.9, ADR 0002) — ⛔ depende do FCM (5.1); o WebSocket já desliga 10 s depois de ir para o segundo plano
- [x] **Teste:** app fechado + mensagem pelo web → notificação chega (com o aparelho em Doze: `adb shell dumpsys deviceidle force-idle`) — 🆕 2026-10-17: sem FCM, pela conexão em segundo plano (5.9 A). No emulador: app removido dos recentes, tela apagada, Doze forçado, mensagem do B pela API → notificação na hora. Pelo FCM continua ⛔ (5.1) ✔ f4a9be3

### 5.8 Atalhos de conversa (FC-608)
- [x] Publicar `ShortcutInfo` de longa duração para as conversas recentes (aparecem na seção "Conversas" do Android) — as 4 conversas recentes não arquivadas e cada conversa notificada; somem no logout ✔ 199ce1b


### 5.9 🆕 Funcionar sem FCM (ADR 0002) — 🆕 2026-10-17: opção A decidida e feita (apresentação); D, C e B em aberto
> Hoje, sem FCM, com o app em segundo plano ou fechado **nada chega** (nem mensagem nem chamada): o WebSocket desliga 10 s depois de sair da frente. Opções e perguntas no ADR 0002; recomendação: FCM ligado pelo servidor em tempo de execução (D) + conexão própria em segundo plano quando não houver FCM (A) + sincronização periódica de reserva (C).
- [ ] Decidir: chamadas com o app fechado sem FCM são requisito? Notificação fixa aceitável? Distribuição (Play/APK)? Firebase por servidor ou fixo no APK? Mudanças no servidor (S1, S2, S18, S23)? UnifiedPush (S24)? — 🔄 2026-10-17: chamadas com o app fechado **sim**, notificação fixa **aceita**, APK direto por enquanto (ADR 0002, "Decisão de 2026-10-17"); o resto ⏸
- [ ] CI: compilar e rodar **sem** `google-services.json` e sem Google Play (já é verdade hoje; proteger com um teste)
- [ ] `CanalDePush` no `core:data`: `SemPush` (hoje), `FcmPush` (D), `ConexaoEmSegundoPlano` (A); o resto do app só vê "chegou algo, sincronize" — ⏸ depois da decisão
- [ ] Configurações › Notificações: mostrar **como** este aparelho recebe avisos ("Push do Google", "Conexão própria", "Só com o app aberto") e o que fazer em cada caso — ⏸ textos depois da decisão
- [x] (A) Serviço em primeiro plano `specialUse` com notificação fixa "Conectado ao Conversa", só sem FCM e com a chave ligada; pedir a isenção de otimização de bateria com explicação; WS 63 `ativo:false` em segundo plano — `ServicoConexao` + `ConexaoEmSegundoPlano` (`app/.../conexao/`), canal `conexao_v1`; chave "Receber com o app fechado" em Configurações › Notificações (ligada por padrão; ainda não há FCM, então vale sempre); religa no boot e ao atualizar (`InicioDoAparelhoReceiver`); o WS 63 `ativo:false` fora da frente já era enviado pelo `PresencaRepositorio`. No emulador: app fora dos recentes com o processo vivo; mensagem e chamada chegaram com a tela apagada; a chave desliga e religa o serviço ✔ f4a9be3
- [ ] (C) Sincronização periódica (WorkManager, 15 min) como rede de segurança: `SyncManager` + notificador — ⏸
- [ ] (D) Firebase inicializado em tempo de execução com as opções vindas do servidor (S23); `PATCH /dispositivo {token_fcm}` no login e no `onNewToken`, `null` no logout — ⏸ depende do servidor
- [ ] **Teste:** no Galaxy A25, com a tela apagada e Doze forçado (`adb shell dumpsys deviceidle force-idle`): mensagem e chamada chegam sem FCM; medir o atraso e a bateria em 8 h — ⏸

---

## Etapa 6 — Chamadas

- [x] Criar os módulos `:core:webrtc` e `:feature:chamada` (adiados da 1.2) — `:core:webrtc` com a interface `MidiaChamada` (a implementação WebRTC é a 6.1); `:feature:chamada` com o `GerenciadorChamadas` ✔ ceeec72
### 6.1 Infra de mídia (FC-703, FC-704)
- [x] 🆕 `383eaaa` Medir o tempo da publicação e da assinatura com o TURN por UDP: o `GET /ice` manda o UDP primeiro e o TCP de reserva; onde o UDP não passa (emulador, Tailscale Funnel), a coleta sem trickle pode esperar os 5 s inteiros a cada WHIP/WHEP (FC-702, S41) ✔ 19ae919 — medido no emulador: 5,3 s com o UDP primeiro, 0,1 s só com o TCP; a oferta agora sai 1 s depois do primeiro candidato do TURN (1,3 s, `EsperaColeta`)
- [x] Transplantar o `WhipWhepClient` para `:core:webrtc`, usando o OkHttp compartilhado — reescrito como `ClienteWhipWhep` (o legado aceitava qualquer certificado): OkHttp do app (o token só vai para `/api`), sem trickle ICE (+ testes com MockWebServer) ✔ cf43b1f
- [x] WHIP/WHEP: ler o header `Location` e fazer `DELETE` ao encerrar — o MediaMTX responde o caminho a partir da raiz dele; atrás do nginx vira `<base>/webrtc/...` (+ teste). No emulador, contra o web (Chrome com câmera falsa): depois de sair, o stream some do MediaMTX (404) ✔ cf43b1f
- [x] `PeerConnectionFactory` e `EglBase` únicos por processo — `FabricaWebRtc` (`io.github.webrtc-sdk:android` 144.7559.15) ✔ cf43b1f
- [x] `PublicadorWhip`: PC `SEND_ONLY`, áudio Opus (32/64/128 kbps conforme a configuração), vídeo opcional — 🔄 publicação só de envio com Opus a 32 kbps (o "normal" do web) e vídeo opcional; 64/128 kbps entram com a configuração de chamadas (etapa 8). No emulador, contra o web (Chrome com câmera falsa): publicado e assistido pelo web — concluído depois (conferido em 2026-10-09): 64/128 kbps e estéreo vieram com a qualidade das chamadas (8.5) ✔ 705ee2e
- [x] Câmera desligada manda quadros pretos — o MediaMTX só registra a trilha que já chega com pacote ao publicar; sem isso, "Apenas assistir" publicava só o áudio e depois não dava para ligar a câmera. A câmera fecha (some o indicador do Android). No emulador, contra o web (Chrome com câmera falsa): "Apenas assistir" → 2 trilhas (Opus, VP9); ligar a câmera → o web passou a ver o vídeo ✔ cf43b1f
- [x] `setCodecPreferences`: H264 → VP9 → VP8 — `ordenarGravaveis` (+ teste). No emulador, contra o web (Chrome com câmera falsa): sem H264 por hardware no emulador, saiu VP9, e o MediaMTX gravou (`vp09` + Opus) ✔ cf43b1f
- [x] Câmera: padrão 360p a 15 fps (como no web para celular); trocar frontal/traseira — `Camera2Enumerator`, frontal primeiro; "Trocar câmera" na tela. No emulador, contra o web (Chrome com câmera falsa): trocou da câmera 1 para a 10 ✔ cf43b1f
- [x] `AssinanteWhep` por participante: PC `RECV_ONLY`; registrar o peer **antes** de `setRemoteDescription` (#10). No emulador, contra o web (Chrome com câmera falsa): o vídeo e o áudio do web chegaram ✔ cf43b1f
- [x] ICE: `GET /api/ice` a cada PC; `GATHER_ONCE`; esperar até 5 s; "forçar relay" → `iceTransportPolicy = RELAY` — a mídia passou pelo coturn (TCP 3478, `adb reverse`) ✔ cf43b1f
- [x] Retentativas WHEP 404: vídeo 40×1 s; áudio 12×0,8 s — e o vídeo esperado (pela resposta do MediaMTX) que não chega em 5 s refaz a assinatura, como o web ✔ cf43b1f
- [x] ICE `FAILED` → recriar só o PC daquele peer — também "desconectada" por mais de 2 s (como o web); a publicação que cai é refeita. Não forcei uma queda de rede no emulador ✔ cf43b1f
- [x] 🆕 Conexão presa em "conectando" (celular, 2026-11-10: o outro só ouviu ~20 s depois de atender) → refazer se não conectar em 3 s depois da resposta do WHIP/WHEP (depois 6 s e 10 s), sem esperar o WebRTC dar por perdida (~18 s); no registro, em que passo a conexão estava ao refazer (ICE, DTLS, pares de candidatos, sem endereços) e a qualidade a cada 15 s (RTT, perda, jitter, buffer). No emulador, com o coturn pausado: a publicação e a assinatura refeitas aos 3 s, e as novas conectaram em ~250 ms (histórico `2026-11-10-03`) ✔ 66a2497
- [ ] **Teste:** no celular, no servidor do trabalho, com a `v2.0.0-teste.3`: ligar algumas vezes e conferir no registro os tempos "desde a resposta" e se o vigia agiu
- [x] Lock só para mudar o estado, nunca durante a rede (#18) — os objetos do WebRTC só são mexidos numa vez única (`limitedParallelism(1)`); a rede suspende sem segurar a vez ✔ cf43b1f
- [x] `dispose()` em tracks e PCs ao encerrar (#37) — `encerrar()` troca a sessão (o que está em andamento para sem mexer em nada) e desmonta: conexões, trilhas, fontes, câmera; os `DELETE` saem fora da sessão ✔ cf43b1f
- [x] **Teste:** o arquivo gravado aparece no MediaMTX — chamada do app para o web: `call-1-u-1` (Android, VP9 + Opus) e `call-1-u-2` (web), crescendo durante a chamada ✔ cf43b1f

### 6.2 `CallManager` (FC-700)
- [x] `ChamadasRemotas`/`ChamadasRepositorio` (`core/data/chamadas`): as ações do §9.2 para o gerenciador (interface, para o teste usar um falso) ✔ ceeec72
- [x] Estados: `Inativo`, `Chamando`, `Recebendo`, `Conectando`, `Ativa`, `Encerrando` — `FaseChamada`; roda num despachante de uma coisa por vez (como o JavaScript do web) e confere a "geração" na volta de cada chamada de rede; sem trava durante a rede (#18) ✔ ceeec72
- [x] `StateFlow<EstadoChamada>`: chamada, participantes, tracks, mute, câmera, rota de áudio, duração, modo de exibição — o `EstadoChamada` tem fase, chamada/participantes, tipo, quem ligou, mídia local, microfone, câmera, `ativaDesde`, pedido de vídeo, chat e o modo de exibição; as trilhas e a rota têm o `StateFlow` delas (`MidiaWebRtc.trilhas`, `TelecomChamadas.rotaAtual`), porque são de quem as produz ✔ 482037d
- [x] Assinar o `SharedFlow` do WS para os eventos 51–57 (único consumidor de chamada) — e as `chamadasPendentes` do `SyncManager`; liga o `ConexaoTempoReal.chamadaAtiva` (WebSocket fica ligado em segundo plano durante a chamada); o logout encerra. O `iniciar()` no `Application` entra com a mídia (6.1) ✔ ceeec72
- [x] `encerrar()` idempotente: DELETE WHIP/WHEP → `dispose` → liberar o áudio → cancelar as notificações → Telecom disconnect → parar o serviço — a mídia é cortada antes de o estado mudar; a `IntegracaoChamada` (observando o estado) para o toque, cancela as notificações, desconecta no Telecom e o serviço se encerra. No emulador: depois de cada chamada, nenhuma chamada no Telecom, serviço parado e áudio de volta ao `MODE_NORMAL` ✔ 5837aec
- [x] Testes unitários de **todas** as transições (incluindo eventos fora de ordem e duplicados) — `GerenciadorChamadasTest`, 51 testes (51 duplicado, 51 depois do 52, o meu 54 durante o atender, 52 durante o `entrar`, desligar durante o `iniciar`, 54/55 perdidos, pendente repetida…); um teste de mutação confirmou que pegam regressões ✔ ceeec72

### 6.3 Core-Telecom (FC-701, AND-03)
- [x] Adicionar `androidx.core:core-telecom` — 1.0.1 (estável). Só registra a chamada do app no sistema; a chamada continua pela internet (sem chip, operadora ou número) ✔ 5837aec
- [x] Registrar o `CallsManager` com as capacidades (vídeo) — `TelecomChamadas.iniciar()` no `Application` ✔ 5837aec
- [x] Recebida e efetuada via `addCall(...)` com os callbacks answer/disconnect/setActive/setInactive — `TelecomChamadas`; o atender/desligar do sistema chama o gerenciador. No emulador: recebida `RINGING` → `ACTIVE`; efetuada `DIALING` → `ACTIVE`; ao encerrar, some do Telecom. Achado: os coletores das rotas seguravam o escopo da chamada e a segunda chamada não era registrada — corrigido (duas chamadas seguidas ok) ✔ 5837aec
- [x] Usar os endpoints de áudio do Telecom para rotear (fone, alto-falante, Bluetooth, fone com fio) — `TelecomChamadas.rotas`/`rotaAtual`/`mudarRota` e o botão "Áudio saída" da tela (6.8); vídeo começa no alto-falante e passar para vídeo sai do fone do aparelho. O Telecom põe o áudio em `MODE_IN_COMMUNICATION` durante a chamada (conferido no emulador) ✔ cc52aa4
- [x] Manifest: `FOREGROUND_SERVICE_PHONE_CALL`, `FOREGROUND_SERVICE_MICROPHONE`, `FOREGROUND_SERVICE_CAMERA`, `MANAGE_OWN_CALLS` — o `MANAGE_OWN_CALLS` vem do Core-Telecom; `ServicoChamada` com `phoneCall|microphone|camera`. No emulador: o serviço rodou como `phoneCall|microphone` (0x84) ✔ 5837aec
- [ ] **Teste:** atender pelo botão do fone Bluetooth; receber uma ligação GSM durante a chamada → coloca em espera — 🔄 GSM ok (ligação de celular **simulada pelo emulador**, atendida pelo discador): a do app ficou `ON_HOLD`, com o microfone desligado; depois "Retomar" voltou a `ACTIVE`. Bluetooth: ⛔ o emulador não tem fone Bluetooth; testar num aparelho
- [x] Em espera pelo sistema: faixa "Chamada em espera" com "Retomar" — o Telecom não retoma sozinho a chamada do app quando a de celular acaba; sem isso a pessoa ficaria muda sem saber ✔ 5837aec

### 6.4 Iniciar chamada (FC-705, CHA-01)
- [x] Botões de voz e vídeo no cabeçalho do chat — `rememberLigar` (`feature/chamada`); também o "ligar" da bolha de chamada. No emulador, contra o web (Chrome com câmera falsa): ligou para o web ✔ cf43b1f
- [x] Participantes: direta = [eu, outro]; grupo = `GET /conversa/usuarios?conversa=` (todos, inclusive eu) — `LigarViewModel`; em grupo ainda não testei no emulador ✔ cf43b1f
- [x] Pedir as permissões (microfone; câmera se vídeo) na hora — sem câmera liga só com áudio; sem microfone avisa "Não foi possível acessar o microfone". No emulador, contra o web (Chrome com câmera falsa): o diálogo do Android apareceu no primeiro vídeo ✔ cf43b1f
- [x] `PUT /chamada/iniciar {tipo, usuarios:[{id}], conversa_id}` → já publicar via WHIP. No emulador, contra o web (Chrome com câmera falsa): o MediaMTX recebeu o stream do app antes de o web atender ✔ cf43b1f
- [x] Tela "Chamando…" + som de chamando em loop — `TomDeChamada.tocarChamando` (tom de chamando do Android, para quando alguém atende ou ao desligar). O som em si não dá para ouvir no emulador por aqui ✔ 5837aec
- [x] Bloquear se já existe chamada ("Já existe uma chamada em andamento") — o gerenciador recusa e a tela da conversa mostra o aviso (texto testado) ✔ cf43b1f
- [x] Cancelar enquanto chama: `POST /chamada/cancelar {id}` (FC-711) — `desligar()` em `Chamando` (`GerenciadorChamadas`, com teste); desligar enquanto o servidor ainda cria a chamada cancela a que nasceu ✔ ceeec72
- [x] Timeout local (ex.: 45 s sem ninguém atender) → cancelar (`GerenciadorChamadas`, com teste) ✔ ceeec72

### 6.5 Chamada recebida (FC-706, FC-707, CHA-03, CHA-04, CHA-05)
- [x] WS 51 (ou push S1) → `GET /chamada/dados?id=` → `CallManager` em `Recebendo` — pelo WebSocket. No emulador, contra o web (Chrome com câmera falsa): o web ligou e o app tocou. Pelo push: ⛔ depende do FCM (5.1) e do S1 ✔ cf43b1f
- [x] Telecom `addCall` (entrada) + notificação CallStyle `forIncomingCall` + full-screen intent — só com o app fora da frente (na frente a tela já abre sozinha). No emulador: app em segundo plano → notificação "Teste Android B · Somente Áudio" com Recusar/Atender; tela apagada → a tela acendeu já na "Chamada recebida" ✔ 5837aec
- [x] Tela de chamada recebida (`showWhenLocked`, `turnScreenOn`): nome, avatar, "Vídeo + Áudio"/"Somente áudio" — `ChamadaActivity` com os textos do web ("Chamada recebida", "… está ligando…"); com o app na frente ela abre sozinha (`ApresentadorChamada`); em segundo plano depende da notificação de tela cheia (abaixo) ✔ cf43b1f
- [x] Botões **tocáveis**: Recusar, Atender e, em vídeo, "Atender só assistindo" — botões redondos de 72 dp. No emulador, contra o web (Chrome com câmera falsa): Atender e Recusar funcionaram (o web parou ao recusar) ✔ cf43b1f
- [x] Atender e recusar **arrastando** (pedido em 2026-10-09, como o discador da Samsung): o botão cresce ao tocar, aparece o anel de até onde arrastar e o círculo cresce com o dedo, para qualquer lado; ao encher o anel vibra e age. Só tocar não faz nada (não atende no bolso); o TalkBack continua com o toque duplo (#25). "Atender só assistindo" segue de toque — `BotaoDeArrastar` (+ 5 testes Robolectric do gesto). No aparelho (Galaxy A25, Android 16), contra o web: o B atendeu arrastando; limiar ajustado para 140 dp, com o anel a 115 dp ✔ 34e1c8d
- [x] O toque **só para** ao atender, recusar, encerrar remoto ou no timeout (#7) — toque próprio em loop (`Ringtone` + vibração, conforme o modo da campainha) e canal `chamadas_recebidas_v2` sem som; tudo para quando a fase sai de "tocando". No emulador: o tocador de toque aparece a cada chamada; no tempo de 30 s a notificação some e o áudio volta ao normal ✔ 5837aec
- [x] 30 s sem resposta → `POST /chamada/recusar {id, nao_atendeu:true}` (`GerenciadorChamadas`, com teste) ✔ ceeec72
- [x] Atender: mídia vídeo+áudio → só áudio → só recepção (fallback) → `POST /chamada/entrar {id}` → publicar → assinar os outros — No emulador, contra o web (Chrome com câmera falsa): atendeu e falou nos dois sentidos ✔ cf43b1f
- [x] "Atender" pela notificação usa `PendingIntent.getActivity` ou Telecom (nunca broadcast → activity, #3) — abre a `ChamadaActivity` com `ACAO_ATENDER`; "Recusar" e "Desligar" vão por um receiver (sem abrir tela). No emulador: "Answer" na notificação abriu a tela já atendendo; o web ficou "ativa" ✔ 5837aec
- [x] Recusar: **um** `POST /chamada/recusar {id}` (`GerenciadorChamadas`, com teste): recusar duas vezes, ou recusar e desligar, manda um só ✔ ceeec72
- [x] 🆕 `d244fc8` (opcional) Publicar antes do `POST /chamada/entrar` ao atender: o web que ligou toca um som de espera do 54 até o primeiro áudio do outro lado (até 10 s). Não abrir câmera e microfone enquanto toca, como o web faz (serviço em primeiro plano do Android 14+) (CHA-27, FC-729) — o `entrar` espera a publicação até 2 s; no emulador: WHIP em 90,782 s e `entrar` em 90,807 s ✔ f2e2b10
- [ ] 🆕 `d244fc8` **Teste:** a mesma conta no web e no celular, atendendo no celular no primeiro toque: a aba prepara a chamada durante o toque e publica no mesmo caminho; o app precisa se recuperar se a publicação dele cair (CHA-27, FC-729)
- [ ] 🆕 `30035bb` Se o app passar a assinar durante o toque (FC-729): consumir o áudio assinado mudo enquanto toca; no web, sem isso, a voz chegava ~1 s atrasada ao atender (CHA-27)
- [x] 🆕 `6117545`/`c5487a9` **Teste:** repetir o atender com o web ligando: quem liga agora toca a pré-assinatura sem mudo e espera a que está conectando; a voz do celular deve sair sem o som de espera (CHA-27, FC-729) — o som de espera caiu de ~5,3 s para 1,24 s (o web já lia a publicação do app antes do 54; sobra o primeiro áudio do emulador chegar) ✔ 5b4032f

### 6.6 Regras automáticas (FC-708, FC-709, FC-710, ATV-03)
- [x] 51 durante outra chamada ou toque → `recusar {nao_atendeu:true}` sem tocar (`GerenciadorChamadas`, com teste) ✔ ceeec72
- [x] 51 da minha própria chamada → ignorar (`GerenciadorChamadas`, com teste); também o 51 duplicado e o que chega depois do 52 da mesma chamada ✔ ceeec72
- [x] 53/54 com o **meu** `usuario_id` enquanto toca (atendi/recusei em outro aparelho) → parar o toque, voltar a `Inativo` (`GerenciadorChamadas`, com teste); o toque em si para quando observar a fase (6.5) ✔ ceeec72
- [x] Ao conectar o WS / abrir pelo push: `GET /chamadas/pendentes` (**sem `usuarios`**) — o `SyncManager` busca ao (re)conectar e a cada 8 s sem WebSocket; o gerenciador avalia. Pelo push: ⛔ depende do FCM (5.1) ✔ ceeec72
- [x] Pendente criada há mais de 25 s → `recusar {nao_atendeu:true}`; senão, tocar (`GerenciadorChamadas`, com teste); a pendente que chega depois de recusar não toca de novo ✔ ceeec72

### 6.7 Durante a chamada (FC-712, CHA-10)
- [x] 54 de outro: se eu estava `Chamando` → `Ativa` + cronômetro; assinar quem entrou (`GerenciadorChamadas`, com teste); o monitor também pega um 54 perdido ✔ ceeec72
- [x] 55: remover o peer → `GET /chamada/dados` → se ninguém mais com status "Entrou", sair (`POST /chamada/sair`) — o servidor **não manda o 52** nesse caso (`GerenciadorChamadas`, com teste); o monitor também pega um 55 perdido ✔ ceeec72
- [x] 53 de outro em chamada de 2 pessoas → encerrar (`GerenciadorChamadas`, com teste); em grupo, encerra quando ninguém mais está tocando nem dentro ✔ ceeec72
- [x] 52 → encerrar (`GerenciadorChamadas`, com teste) ✔ ceeec72
- [x] A cada 4 s em `Ativa`: `GET /chamada/dados` e reconectar quem caiu ou está sem trilha — o monitor busca os dados e a mídia refaz a assinatura que falhou ✔ cf43b1f
- [x] Botão sair: `POST /chamada/sair {id}` — "Sair da chamada" (um `POST` só). No emulador, contra o web (Chrome com câmera falsa): sair no app encerrou no web; sair no web encerrou no app (55, sem 52) ✔ cf43b1f

### 6.8 Áudio (FC-713, AND-04, AND-05)
- [x] Foco de áudio durante a chamada (pausa a música) — pelo Telecom (no emulador, o foco "AudioFocus_For_Phone_Ring_And_Calls" apareceu no toque) ✔ 5837aec
- [x] Seletor de rota: Fone do aparelho / Alto-falante / Bluetooth / Fone com fio (via Telecom) — botão "Áudio saída" (título do web): com duas rotas alterna direto; com mais, abre a lista (Bluetooth com o nome do aparelho); `stateDescription` com a rota atual. No emulador só existe o alto-falante: trocar de rota fica para o teste num aparelho ✔ cc52aa4
- [x] Sensor de proximidade só quando a rota é o fone do aparelho — `PROXIMITY_SCREEN_OFF_WAKE_LOCK` enquanto a chamada está em curso com o áudio no fone do aparelho; solta ao mudar de rota ou encerrar. Sem fone do aparelho no emulador; testar num aparelho ✔ cc52aa4
- [x] Ao encerrar: devolver o modo normal e limpar o dispositivo de comunicação — pelo Telecom. No emulador: `MODE_NORMAL` depois de cada chamada ✔ 5837aec
- [x] Parar qualquer áudio de mensagem ao entrar em chamada — `PlayerAudio.parar()` quando a chamada começa (não testado no emulador) ✔ 5837aec

### 6.9 Tela da chamada ativa (FC-714, CHA-11)
- [x] Cabeçalho: "Chamando…"/"Em chamada"/"Encerrando…", duração, tipo, nº de pessoas — textos do web; duração `mm:ss`/`hh:mm:ss` (+ teste) ✔ cf43b1f
- [x] Controles: microfone, câmera (vídeo), trocar câmera, rota de áudio, adicionar pessoa, chat, sair — todos; a barra rola na horizontal quando não cabem (tela estreita, vídeo) ✔ 0cf178b
- [x] Estado de mute e câmera reativo (StateFlow), ícones corretos, `contentDescription` em tudo — e `stateDescription` "Ligado"/"Desligado" para o TalkBack ✔ cf43b1f
- [x] Cores: microfone, câmera e som **vermelhos quando desligados**; tela, chat e ponteiro **azuis quando ligados**; demais neutros — microfone e câmera vermelhos quando desligados (cores do FMX); no Android não há "som desligado" (no lugar, o seletor de rota "Áudio saída"); tela e ponteiro chegam com o compartilhamento de tela (etapa 9); o chat abre a conversa, sem estado ligado/desligado ✔ cf43b1f
- [x] `BackHandler`: voltar = minimizar (não encerra) — em vídeo vira picture-in-picture; em áudio a tela fecha e a faixa "Toque para voltar à chamada" leva de volta (6.12) ✔ add5196
- [x] Tiles: nome ("Você"), iniciais sem vídeo, faixa vermelha de erro de conexão — grade de participantes, miniatura local com "Você"; sem vídeo do outro, avatar (não um quadro preto) ✔ cf43b1f
- [x] 🆕 `edb1785` Tile com vídeo: "Conectando o vídeo..." até o primeiro quadro, no lugar da tela preta (CHA-11, FC-731) — `onFirstFrameRendered` no `VideoDaTrilha`; no emulador, antes do primeiro quadro do C ✔ 5b4032f
- [ ] **Teste:** atender e desligar só com o TalkBack

### 6.10 Histórico de chamadas (FC-715, CHA-22)
- [x] `GET /chamadas?participante=0&de=YYYY-MM-DD&ate=YYYY-MM-DD` → `ChamadaHistoricoItem` — `ChamadasRepositorio.historico(de, ate)` → `ChamadaHistorico` (`core:model`); sem filtro vêm 25, com período até 250 (como o web). Recarrega ao abrir a aba e quando uma chamada termina ✔ b952923
- [x] Abas Todas / Perdidas (status 5); busca por contato; filtro de período — "Todas"/"Perdidas", "Buscar contato" (qualquer outro participante) e "Período" (seletor de datas). **Perdida** aqui é a recebida em que eu não entrei: o web filtra pelo status 5, que o servidor nunca grava (contrato §9.1), e a aba dele fica sempre vazia (+ teste). No emulador: "Perdidas" mostrou 5; "xyz" deu "Nenhuma chamada" ✔ b952923
- [x] Agrupar: Hoje / Ontem / `dd/MM/aaaa` (portar a lógica do adapter antigo) — `agruparHistorico` pelo dia local, como o web (+ teste, inclusive a virada de dia pelo fuso) ✔ b952923
- [x] Item: avatar (grupo: "Grupo (N)"), seta efetuada/recebida (`criado_por == eu`), hora, "Vídeo"/"Áudio" · duração ou status, cor — seta e nome em vermelho na perdida; cores do FMX (`chamadaRealizada`, `chamadaRecebida`, `chamadaPerdida`) ✔ b952923
- [x] Toque → abrir a conversa; botão "Ligar novamente" (mesmo tipo e participantes) — a linha sem conversa (chamada que não veio de uma conversa) não abre nada, como no web. No emulador: a linha abriu a conversa com o B; "Ligar novamente" ligou e o web tocou ✔ b952923
- [x] 🆕 `964ed72` "Ver chat da chamada" no item do histórico com `conversa_chat_id` (o mesmo chat só leitura do 3.5) (CHA-26, FC-727) — com o resumo de cada mensagem; no emulador, na aba Chamadas ✔ e773a8e

### 6.11 Vídeo (FC-716, CHA-12, CHA-16)
- [x] Renderers com `key(track)` e `onRelease` (#39); PiP local com `setZOrderMediaOverlay(true)` — o `removeSink` é protegido (a trilha pode já ter sido descartada no fim da chamada) ✔ cf43b1f
- [x] Modos: Grade (1/2/3/4 colunas conforme o número), Destaque, Tela única com setas — `Exibicao`/`ModoExibicao` no estado (+ testes); seletor "Grade / Destaque / Tela única" (rótulos do web) com 2 ou mais participantes; no celular a grade vai até 2 colunas, como o web em tela estreita. "Apenas assistir" e "Atender só assistindo" abrem em tela única em quem transmite (como o web). No emulador, numa chamada de vídeo em grupo (app + B e C no web): os três modos e as setas funcionaram ✔ 482037d
- [x] Toque no tile → destacar; toque no destaque → voltar à grade — e, no destaque, tocar num pequeno troca quem fica grande. A camada de toque leva o nome do participante para o TalkBack. No emulador, numa chamada de vídeo em grupo (app + B e C no web): toque no C → destaque no C; toque no grande → grade ✔ 482037d
- [x] Upgrade áudio→vídeo: abrir a câmera → republicar → `POST /chamada/video {id}` (proteger contra toque duplo) — "Ativar vídeo". No emulador, contra o web (Chrome com câmera falsa): o web recebeu o 56 ("Teste Android A ativou o vídeo") e o vídeo do app ✔ cf43b1f
- [x] Receber o WS 56: já em vídeo → reassinar quem republicou; senão, modal "<nome> ativou o vídeo" com "Apenas assistir" / "Transmitir também" (15 s → "Apenas assistir") — No emulador, contra o web (Chrome com câmera falsa): o modal apareceu; "Apenas assistir" mostrou o vídeo do web com a câmera do app desligada ✔ cf43b1f
- [x] FGS com o tipo `camera` adicionado quando o vídeo liga — o `ServicoChamada` refaz o `startForeground` quando a câmera liga ou desliga. No emulador, numa chamada de vídeo em grupo (app + B e C no web): `phoneCall|microphone|camera` (0xC4) ✔ 482037d
- [x] 🆕 `769bd7d` Ao ligar o vídeo, mostrar as etapas "Abrindo a câmera...", "Enviando o vídeo...", "Recebendo o vídeo dos participantes..." e republicar sem derrubar o áudio (CHA-16, FC-728) — `EtapaVideo` da mídia ao `EstadoChamada.etapaVideo` (+ 2 testes), pílula no topo do vídeo; `trocarPublicacao` (a nova entra antes de a antiga sair) e `assinar(trocar)` (a antiga toca até a nova conectar). Achados: o `comVideo` desfeito pelo `sincronizar` no meio e o quadro preto de quem publica só áudio (`sdpEnviaVideo` agora exige a trilha, + teste). No emulador contra o web: as três etapas; no MediaMTX, publicação e assinatura novas antes de as antigas saírem ✔ af5d9e1
- [ ] 🆕 `d244fc8` Avaliar o vídeo da câmera inteiro, sem corte, como o web passou a mostrar (`SCALE_ASPECT_FIT` nos tiles; hoje só a tela compartilhada) (CHA-11, FC-730)

### 6.12 Minimizar (FC-717, CHA-13, AND-06)
- [x] Picture-in-Picture em chamada de vídeo (`setAutoEnterEnabled` no Android 12+) — só o vídeo principal na janela; antes do 12, pelo `onUserLeaveHint`; com `setSourceRectHint` (a área do vídeo). A `ChamadaActivity` tem tarefa própria: o PiP leva só a chamada e o app continua usável. No emulador: "início" e "voltar" numa chamada de vídeo → janela flutuante (`pinned`) com o vídeo do B; a chamada seguiu; ao encerrar, o PiP fechou ✔ add5196
- [x] Banner "Toque para voltar à chamada" no topo das outras telas — `ComBannerDaChamada` envolve todas as telas do app: faixa verde (cor do FMX) com a duração; ocupa a barra de status e as telas embaixo não a descontam de novo. No emulador: "voltar" numa chamada de áudio → a lista de conversas com a faixa; o toque voltou à chamada ✔ add5196
- [x] 🆕 Botão "Voltar ao app sem encerrar" no cabeçalho da chamada; ele e o Voltar trazem o app para a frente (antes, com o app fechado, caía na tela inicial do Android). No emulador: chamada atendida com o app fechado → minimizar → lista de conversas com a faixa; outro chat aberto; a chamada seguiu ✔ f4a9be3
- [x] Notificação em andamento CallStyle `forOngoingCall` com cronômetro nativo e "Desligar" — do `ServicoChamada`. No emulador: "Conversa · 00:07 / Teste Android B / Em chamada" com "Hang Up" ✔ 5837aec

### 6.13 Recursos extras de chamada (FC-718…722)
- [x] Adicionar participante: contatos fora da chamada → `PUT /chamada/usuario {chamada_id, usuario_id}` (um por vez) → `GET /chamada/dados` — botão "Adicionar usuário" e diálogo "Adicionar à chamada" com caixas de seleção (textos do web) (+ teste). No emulador: numa chamada com o B, o app adicionou o C; o C recebeu, atendeu e o app passou a "3 pessoas" ✔ 0cf178b
- [x] Chat da chamada: `PUT /chamada/chat {id}` → `{conversa_id}` na primeira mensagem; WS 57 `{acao:"chat", conversa_id}`; painel com só texto — botão "Chat da chamada": sem chat, o painel com o campo "Mensagem"; a primeira mensagem cria o chat (`GerenciadorChamadas.garantirChat`, + teste), entra na fila de envio e abre a conversa. O WS 57 de quem criou guarda a conversa. No emulador: a primeira mensagem criou o grupo "Chamada: Teste Android A, Teste Android B"; o web recebeu o mesmo chat ✔ 0cf178b
- [x] Chat **completo** da chamada: quando o grupo existe, abrir a própria tela de chat (lista + campo completos) num painel/bottom sheet com a conversa do grupo; antes da primeira mensagem, o painel simples — no celular, a própria tela de chat do app (em vez de um painel por cima): a chamada vai para o picture-in-picture (vídeo) e a faixa "Toque para voltar à chamada" leva de volta. No emulador: o chat abriu com a mensagem, a chamada ficou em PiP; a faixa voltou à chamada; o segundo toque em "Chat da chamada" abriu a conversa direto ✔ 0cf178b
- [x] 🆕 `eaa8bac` O grupo do chat da chamada é criado no **primeiro toque no campo** (não mais na primeira mensagem) e já abre o chat completo com o cursor no campo; enquanto cria, "Abrindo o chat..."; erro numa faixa — folha `ChatAindaSemGrupo` com o aviso e o campo-botão "Digite uma mensagem"; abre `conversa://chat/{id}?focar=1` (o campo pega o foco uma vez). Achado junto: o chat de uma conversa que ainda não estava no aparelho abria sem nome; agora relê a lista (como o web). No emulador: o toque criou o grupo, o chat abriu com o nome e o teclado, e a mensagem chegou ao grupo ✔ fffcc10
- [x] Indicador de fala: nível de áudio local e remoto (> 0,02, segura 400 ms) → anel verde no avatar — `DetectorDeFala` (+ teste) com o `audioLevel` das estatísticas do WebRTC a cada 150 ms (recebido de cada participante; o meu, do microfone); contorno verde (`chamadaEmAndamento`) no participante e na miniatura "Você". No emulador: com o microfone do B ligado, o anel verde; com ele desligado no web, o anel sumiu e voltou ao religar ✔ 068e10b
- [x] Somente recepção: entrar sem microfone/câmera; botões "Ativar microfone"/"Ativar câmera" — `GerenciadorChamadas.ativarTransmissao(video)` abre a mídia e publica (+ 3 testes); os botões aparecem com a chamada ativa e sem mídia ("Ativar câmera" só em vídeo), pedindo a permissão na hora. Não testado no emulador: as permissões já estão concedidas lá (não revogo pelo adb) ✔ 068e10b
- [x] Tela remota compartilhada: WS 57 `{acao:"tela", ativa}` → destacar a tela — `EstadoChamada.telas` (+ teste); a tela entra em destaque e aparece inteira (sem cortar); ao parar, volta à grade e somem os ponteiros sobre ela. No emulador: o B compartilhou a tela pelo web e o app passou sozinho ao destaque com ela ✔ 3a9f39d
- [x] Ponteiro remoto: WS 57 `{acao:"ponteiro", alvo, x, y}` → desenhar com nome e cor (`id % 5`); some em 5 s — `EstadoChamada.ponteiros` (+ teste: x/y nulos tiram; 5 s sem atualizar some); bolinha e nome sobre a área real da imagem (o renderizador informa a resolução; `areaDaImagem`, + teste); 5 cores do tema no lugar das do web. No emulador: o C apontou no meio da tela do B e o ponteiro "Teste Android C" apareceu no meio; sumiu em 5 s ✔ 3a9f39d
- [x] 🆕 `edb1785` Sinal WS 57 `{acao:"escolhendo", ativa}`: "Fulano está escolhendo a tela..." ("… estão …" com mais de um) até a tela aparecer, a escolha fechar ou a pessoa sair (CHA-17, FC-731) — `EstadoChamada.escolhendoTela` (+ teste); no emulador, com o C no web ✔ 5b4032f
- [x] 🆕 `edb1785` Ao ver a tela compartilhada de alguém, mandar uma vez por compartilhamento `{acao:"vendo", alvo}`; o web de quem compartilha mostra "Vendo sua tela:" com ✓ ou "(conectando...)" (CHA-17, FC-731) — `avisarTelaVista` (+ teste); com o C compartilhando pelo web, o A apareceu com ✓ ✔ 5b4032f
- [x] 🆕 `769bd7d` Convidados fora da chamada na grade: "Chamando..." e "Não atendeu" com "Chamar de novo" (`POST /chamada/chamar-novamente {chamada_id, usuario_id}`); WS 57 `{acao:"participantes"}` → reler `GET /chamada/dados` (CHA-25, FC-726) — `GerenciadorChamadas.chamarNovamente` e `convidadosAguardando` (+ 5 testes); quadro `ConvidadoAguardando` na grade; o seletor de modos conta os convidados (quem atende "só assistindo" abre em tela única). No emulador: o C recusou, "Chamar de novo" o fez tocar ("Chamando…"); a recusa (WS 53) e o "chamar de novo" do B (WS 57) atualizaram o quadro ✔ 15844e4

### 6.14 Matriz de testes manuais (FC-955)
- [x] Criar `docs/testes/chamadas.md` com a matriz — rede, estado do app, áudio/sistema e tipos de chamada, com o que já passou no emulador e o que falta em aparelho ✔ 610bbe1
- [ ] Wi-Fi ↔ 4G; 4G ↔ 4G — ⏳ precisa de aparelhos e do servidor acessível pela internet (no emulador, Wi-Fi ↔ Wi-Fi passou)
- [ ] App aberto / em segundo plano / fechado (precisa de S1) / tela bloqueada — 🔄 aberto, segundo plano (até 10 s) e tela apagada passaram no emulador; fechado ⛔ FCM (5.1) e S1; bloqueada com PIN só em aparelho
- [ ] Bluetooth; fone com fio; chamada GSM concorrente — 🔄 GSM concorrente passou (simulada pelo emulador); Bluetooth e fone com fio só em aparelho
- [ ] 1:1 áudio; 1:1 vídeo; grupo de 4; upgrade para vídeo; adicionar participante — 🔄 1:1 áudio e vídeo, grupo de 3, upgrade e adicionar passaram no emulador; grupo de 4 precisa de mais uma conta de teste
- [x] Atender no web com o celular tocando (o celular para de tocar) — no emulador, com o A também logado num Chrome de teste: o A atendeu no web e o celular parou de tocar (a tela fechou e a chamada saiu do Telecom) ✔ 610bbe1
- [x] Gravação conferida no servidor — no volume `conversa-gravacoes` do MediaMTX: `call-1-u-1` (app, VP9 + Opus) e `call-1-u-2` (web), crescendo durante a chamada (2026-10-08 · 09); e cada chamada de teste seguinte gravou os dois lados ✔ cf43b1f

---

## Etapa 7 — Ações sobre mensagens

### 7.1 Menu de ações (FC-500, ENV-20)
- [x] Toque longo na bolha → barra de reações 👍 ❤️ 😂 😮 😢 👏 🔥 + "mais" ✔ 52d6d03
- [x] Itens: Responder; Responder no privado (grupo e mensagem de outro); Encaminhar; Copiar; Ocultar (minha e não oculta) — Copiar e Ocultar prontos ✔ 52d6d03; Responder pronto ✔ cdfb8cf; Encaminhar e Responder no privado entram com 7.6 — Responder no privado e Encaminhar no bloco do 7.6 ✔ 19add2b
- [x] Não abrir para chamada, oculta ou mensagem ainda sem id real ✔ 52d6d03
- [x] 🆕 `6d20ff7`/`e33ecba` "Pedir confirmação de leitura" no toque longo (minha mensagem salva, não oculta, que ainda não pede, até 24 h); em grupo, o modal "Quem precisa confirmar" com "Pedir confirmação"; `POST /mensagem/pedir-confirmacao`; erro "Não foi possível pedir a confirmação" (ENV-27, FC-525) — `podePedirConfirmacao` (+ teste do prazo); no emulador, na postagem do A, com o B na lista ✔ 32de350

### 7.2 Reações (FC-501, ENV-17)
- [x] `PUT /mensagem/reacao {mensagem_id, emoji}` → `{mensagem_id, emoji, acao:"add"|"remove"}` (toggle), otimista ✔ 52d6d03
- [x] Chips abaixo da bolha: emoji + contagem; destacado se eu reagi; toque alterna ✔ 52d6d03
- [x] Toque longo no chip → quem reagiu (foto, nome, hora) ✔ 52d6d03
- [x] Receber o WS 7 `{conversa_id, mensagem_id, emoji, acao, usuario_id}` (o evento não traz o nome: relê a mensagem, se ela está no aparelho) ✔ 52d6d03
- [x] "Mais" → seletor de emoji do sistema (emoji com no máximo 10 code points) (`androidx.emoji2:emoji2-emojipicker`) ✔ 52d6d03
- [x] 🆕 `d4435db` No máximo 5 emojis diferentes por pessoa na mesma mensagem: conferir antes da reação otimista e avisar "Você já reagiu com 5 emojis nesta mensagem."; erro do servidor → "Não foi possível reagir" com o motivo — `podeReagir` (+ testes); no emulador, o 6º emoji mostrou o aviso sem ir ao servidor ✔ fffcc10
- [x] 🆕 `eaa8bac` Na bolha, 5 chips à mostra e o resto num "+N" (destacado se eu reagi em algum); toque no "+N" → lista dos demais (emoji, contagem, nomes), e tocar num deles alterna — `MaisReacoes`; os chips seguem a ordem do servidor (a primeira reação de cada emoji), guardada na coluna nova `ordem` (banco versão 2, AutoMigration 1→2, testada instalando por cima no emulador); "Mais 1 reação"/"Mais N reações" para o TalkBack ✔ fffcc10
- [x] 🆕 `d202c06` Seletor de emojis como o do web ("Pesquisar emoji", categorias, "Recentes"): sem tons de pele, bandeiras nem FE0F sobrando — senão a mesma reação se divide entre web e Android (ENV-03, ENV-17, FC-418) — o catálogo do web nos assets do `core:ui` (`SeletorEmojis`); no emulador, "abacaxi" achou o 🍍 e ele foi para os recentes ✔ 5d17a71

### 7.3 Responder (FC-502, ENV-06)
- [x] Deslizar a bolha para a direita → responder — `DeslizarParaResponder`: a bolha acompanha o dedo, o ícone aparece atrás e vibra ao passar de 64 dp; também no menu ("Responder") e como ação de acessibilidade (o toque longo vira "Ações da mensagem" para o TalkBack) ✔ cdfb8cf
- [x] Barra acima do campo: nome + resumo + × — `BarraResposta` (borda azul, primeiro nome como o web, "Cancelar resposta"); o campo pega o foco ✔ cdfb8cf
- [x] Envio: `mensagem_referencia:{tipo:1, origem_mensagem_id:<id respondida>}` — `ReferenciaPendente` no `EnvioMensagens` (fica no pacote: reenviar mantém); a gravação de áudio também vai como resposta, como no web (+ testes) ✔ cdfb8cf
- [x] A mensagem otimista já mostra a citação — a respondida vira `MensagemResumidaDto` (com a cadeia que ela tinha) no `referenciaJson`. No emulador: deslizar a 1049 → barra → enviar: a citação apareceu na hora e o servidor gravou a referência; "Responder" do menu e "×" funcionam; uma gravação respondendo à 1048 saiu com a referência ✔ cdfb8cf

### 7.4 Ocultar (FC-503, ENV-18, ENV-14)
- [x] Confirmação: "Ocultar mensagem" / "Ela continua na conversa, marcada como oculta." / "Ocultar" (perigo) / "Cancelar" ✔ 52d6d03
- [x] `DELETE /mensagem?id=` → com `excluida_em`: marcar como oculta; sem: remover (era agendada) ✔ 52d6d03
- [x] Atualizar a prévia da lista ("Mensagem oculta") ✔ 52d6d03
- [x] Agendada futura: o texto vira "Cancelar mensagem agendada" / "Ela não será enviada." / "Cancelar envio" / "Voltar" (testado no unitário; agendar pelo app chega no 7.10) ✔ 52d6d03
- [x] Erro → "Não foi possível ocultar" ✔ 52d6d03

### 7.5 Citação e ir para a mensagem (FC-504, FC-505, MSG-19, MSG-06)
- [x] Bloco de citação na bolha: remetente (resposta) ou "Encaminhado de <remetente>"; conteúdos da original — `BlocoCitacao`: "Remetente · HH:mm" (ou "Encaminhado"/"Resposta" sem nome, como o web) e os conteúdos com as mesmas bolhas (imagem, áudio, arquivo); imagem de citada que não está na lista abre sozinha no visualizador ✔ 2a4cc59
- [x] Citação aninhada recursiva até 5 níveis — `MAXIMO_NIVEIS_CITACAO` ✔ 2a4cc59
- [x] Encaminhada: não repetir os conteúdos iguais aos da referência — `separarConteudosDaCitacao` (citada sem conteúdo usa os próprios na citação) (+ testes) ✔ 2a4cc59
- [x] Toque na citação → ir para a original — o bloco todo é tocável ("Ir para a mensagem" para o TalkBack) ✔ 2a4cc59
- [x] Ir para a mensagem: se não carregada, `GET /mensagens?…&mensagemreferencia=<id>&mensagensprevias=30&mensagensseguintes=30` (se não vier, 120/120) → substituir a lista → centralizar + destacar por 1,2 s — no Android a lista é o Room, então em vez de substituir: `trazerAte` volta de 99 em 99 a partir da mais antiga salva até a mensagem aparecer (até 20 páginas), sem deixar buraco; barra de progresso enquanto busca; centraliza (longe: salta sem animar) e destaca 1,2 s. O link `?mensagem=` também usa isso ✔ 2a4cc59
- [x] Original em outra conversa → abrir aquela conversa (se participo) — `RotaChat(conversa, mensagem)`; de quem não participo a citação não é tocável ✔ 2a4cc59
- [x] Erro → "Não foi possível localizar esta mensagem no contexto da conversa." — não achou, falhou a rede ou a conversa de origem não é minha (+ testes) ✔ 2a4cc59
- [x] 🆕 `7322e83` Encaminhada de encaminhada (FC-520): dentro da citação, não repetir os conteúdos que a citação de baixo já mostra (`semCopiasDaReferencia`: uma cópia por `tipo:conteudo` igual) ✔ b7d6ef2
- [x] 🆕 `d202c06` Destaque ao ir para uma mensagem: faixa da largura toda, que aparece na hora, fica 1,5 s e some em 0,7 s (MSG-06, FC-524) — aparece na hora, 1,5 s, some em 0,7 s; cinza (`onSurface` 15%) ✔ 923297f

### 7.6 Encaminhar, copiar e responder no privado (FC-506, FC-507, FC-512)
- [x] Encaminhar: tela de destino (conversas exceto a de origem + contatos sem direta), com busca — folha "Encaminhar mensagem" (`EncaminharMensagem`, `destinosParaEncaminhar`, textos do web) (+ testes) ✔ 19add2b
- [x] `PUT /mensagem` no destino com os conteúdos copiados (ordem 1..n) e `mensagem_referencia:{tipo:2, origem_mensagem_id}` — pela fila de envio (`ReferenciaPendente` encaminhada: os conteúdos da original vão antes, com os identificadores, sem subir de novo; votação nunca); a otimista aparece no destino, que abre. No emulador: encaminhada para o "Grupo de teste 2" saiu com o conteúdo e a referência tipo 2 ✔ 19add2b
- [x] Contato sem conversa → criar a direta antes; depois abrir o destino — `obterOuCriarDireta`; se falhar, "Erro ao encaminhar mensagem" (+ teste) ✔ 19add2b
- [x] Copiar: texto → área de transferência; imagem → `ClipData` com URI ✔ 52d6d03
- [x] Responder no privado: abrir/criar a direta com o remetente e deixar a mensagem pendente como encaminhada (`tipo:2`, conteúdos antes do texto) — só em grupo e em mensagem de outra pessoa; abre `RotaChat(direta, encaminharDe)`, com a barra "Encaminhando de …" e o "Enviar" mesmo sem texto. No emulador: saiu na direta com o B com o conteúdo da original antes do comentário e a referência tipo 2 ✔ 19add2b

### 7.7 Menções (FC-508, ENV-05, MSG-12)
- [x] Ao digitar `@` + texto → popup com até 6 contatos/membros (nome/login) — `SugestoesDeMencao` acima do campo, com os contatos (como o web); `mencaoDigitada` faz o papel do regex do web (`@` + letras, números, "_" e espaços até o cursor) sem regex ✔ 76a7357
- [x] Escolher → inserir `@Nome` destacado no campo; guardar o id — o "@termo" vira "@Nome "; destaque por `OutputTransformation` (azul, seminegrito); texto compartilhado com "@[Nome](id)" volta a "@Nome" com o id ✔ 76a7357
- [x] Correção (2026-10-22): o destaque era um `OutputTransformation` novo a cada recomposição, e o campo religava o teclado a cada letra (letras perdidas; no celular, o teclado abria e fechava a cada toque) — guardado com `remember` ✔ dfd7923
- [x] No envio: converter para `@[Nome](id)`; "@Ana" não casa com "@Anabela" — `textoParaEnvio`. No emulador: "O @[Teste Android B](2) td" no servidor ✔ 76a7357
- [x] Renderizar `@[Nome](id)` como `@Nome` clicável → abrir a conversa direta — já existia desde a etapa 3 (`SegmentoTexto.Mencao`); no emulador o toque abriu a direta com o B ✔ 76a7357
- [x] Testes do parser (portar `mencoesTexto.ts`) — `Mencoes.kt` + `MencoesTest` (7 testes) ✔ 76a7357

### 7.8 Figurinhas (FC-509, ENV-04)
- [x] Copiar `conversa-web/public/figurinhas/**` (basico 8, rostos 7, coisas 9) para `app/src/main/assets/figurinhas/` — em `feature/chat/src/main/assets/figurinhas/` (só o chat usa; entra no app do mesmo jeito); catálogo em `core:model` (`Figurinhas.kt`), com teste que confere que toda figurinha tem a animação ✔ 61d6a2c
- [x] Adicionar `lottie-compose` — 6.7.1 ✔ 61d6a2c
- [x] Aba "Figurinhas" no seletor do campo, por pacote — "Figurinha" no "+" abre `SeletorDeFigurinhas` (uma aba por pacote, grade animada) ✔ 61d6a2c
- [x] Toque → enviar na hora como tipo 7 `pacote/nome` (como resposta, se houver uma pendente) — pela fila (`EnvioMensagens.enviar(figurinha =)`, depois do texto como no web) (+ testes). No emulador: `7:basico/coracao` no servidor ✔ 61d6a2c
- [x] Bolha de 160 dp; toca só quando visível; com "remover animações" fica parada; falha → "Figurinha" — `BolhaFigurinha`/`FigurinhaAnimada` (Lottie dos assets; só identificador do catálogo, nada de caminho vindo de fora); dentro de outra bolha, 120 dp. No emulador: a do B ("Legal") animou e a desconhecida mostrou "Figurinha". "Remover animações" não foi ligado no emulador (configuração do sistema) ✔ 61d6a2c

### 7.9 Código e Markdown (FC-510, FC-511, MSG-15)
- [x] Portar `codeBlocks.ts` (abertura/fechamento, aninhamento, markdown) com testes — já feito na etapa 3 (`Texto.kt`, `separarBlocosDeCodigo`, ✔ d3f51e6); a última mudança do web nesse arquivo só mexeu nas sugestões ao colar; entrou o caso "cerca maior permite crases triplas dentro" que faltava ✔ 74ce225
- [x] Bloco de código: cabeçalho com a linguagem, "Copiar" → "Copiado!" — `BlocoCodigo.kt`; "code" sem linguagem; "Copiado!" por 2 s, como o web ✔ 74ce225
- [x] Destaque de sintaxe (lib leve) para as linguagens do web — tokenizador próprio, sem biblioteca e sem regex (`DestaqueCodigo.kt`, + 7 testes): js/ts, python, sql, json, xml/html, css, bash/sh, csharp/cs, pascal/delphi (a lib leve disponível não cobria sql, json, xml, css nem pascal); cores reaproveitam tokens da paleta (`docs/design/cores.md` §6.4, pergunta 12) ✔ 74ce225
- [x] Recolher acima de ~240 dp: "Expandir código"/"Recolher código" — com o degradê no fim, como o web ✔ 74ce225
- [x] ` ```md `/` ```markdown ` → Markdown renderizado (Markwon ou compose-markdown), alternância "Visualizar"/"Código" — `multiplatform-markdown-renderer-m3` 0.45.0 (Compose, Apache 2.0); recolhe acima de 240 dp; cores e tamanhos de bolha (cores.md §6.4) ✔ 26f4ea2
- [x] ` ```mermaid ` → WebView offline com mermaid.js embutido (P2) — mermaid 12.0.0 (o do web, conferido pelo sha512) nos assets, 1,87 MB no APK; também os diagramas dentro de ```md; inválido fica como código ✔ cba9d66
- [x] Rótulos das setas legíveis (achado no uso: "Sim"/"Não" em caixas pretas) — as cores translúcidas (`divisorLista`) iam ao mermaid sem a transparência; `corHex` as compõe sobre o fundo (+ teste). No emulador, tema claro: os rótulos em cinza claro ✔ 3dc8674
- [x] Esqueleto de carregamento ("shimmer") enquanto o Markdown e o diagrama não aparecem (pedido em 2026-10-09: a demora deixava um vazio) — `EsqueletoCarregando` no `core:ui`: formas cinza que pulsam de leve com um brilho passando na diagonal; linhas de texto no slot `loading` do Markdown e um bloco de 120 dp no lugar do diagrama até o mermaid avisar a altura. No emulador: o diagrama dentro de um ```md levou ~4 s, com o esqueleto no lugar ✔ ec69ba8
- [x] 🆕 `3689155` Tabelas CSV e TSV: ```csv/```tsv como tabela no `BlocoCodigo` ("Visualizar" por padrão, "Código", "Copiar" com os dados originais), com o leitor do `tabelaCsv.ts` portado e testado (MSG-26, FC-529) — 🔄 grade em Compose (`TabelaNaBolha`), sem passar por Markdown; no emulador, ```csv com `;`, "R$" e aspas ✔ 9db5551

### 7.10 Detalhe de status e agendamento (FC-513, FC-514)
- [x] Toque no ✓ → bottom sheet: `GET /mensagem/status/detalhe?id=` (aqui os campos são **datas**) ✔ f3cab38
- [x] Direta: Enviada / Recebida / Visualizada / Ouvida (áudio) / Oculta; sem data → "Aguardando" ✔ f3cab38
- [x] Grupo: "Visualizada por (N)", "Recebida por (N)", "Aguardando (N)" ✔ f3cab38
- [x] Toque longo no Enviar → "Agendar": data e hora (padrão amanhã 08:00) ✔ f3cab38
- [x] Validações: ≥ 5 min no futuro; ≤ 1 ano ✔ f3cab38
- [x] `visivel_em` em ISO UTC; selo "Agendada para hoje HH:MM / amanhã / dd/MM HH:MM"; some na hora exata ✔ f3cab38
- [x] 🆕 `7322e83` Agendadas fora do chat: a agendada não aparece na lista do chat até a hora (substitui o selo acima); com o campo vazio, relógio com o número ao lado do microfone ("1 mensagem agendada" / "N mensagens agendadas"); folha "Mensagens agendadas" com o horário ("hoje 18:00", "amanhã 08:30", "12/10 18:00", com o ano se for outro), o resumo e "Cancelar" ("Cancelando...", mesma confirmação; erro "Não foi possível cancelar"); fecha quando esvazia; na hora, sai da lista e entra no chat ✔ b7d6ef2

### 7.11 Pequenos extras (FC-515)
- [x] Atalhos `:)` → 🙂 etc. (tabela do `emojiAtalhos.ts`), só como palavra solta e fora de código ✔ c2a31d6
- [x] Colar texto com mais de 10 linhas → sugerir "Enviar como código" ✔ c2a31d6
- [x] Tela "Inserir código" simples (linguagem + texto monoespaçado) ✔ c2a31d6
- [x] 🆕 `3689155` Tabela colada (do Excel, do Sheets ou em CSV) abre o "Inserir código" já com `tsv`/`csv`, antes do teste de texto longo; `csv` e `tsv` na lista de linguagens (ENV-09, ENV-10, FC-529) — com o `pareceCodigo` do web; no emulador, o texto com tabs colado abriu com `tsv` e foi como tabela ✔ 9db5551
- [x] 🆕 `7322e83` Rascunho por conversa (FC-519, ENV-23): texto com menções, fila de anexos e resposta/encaminhamento pendente guardados no aparelho; restaurar ao abrir a conversa; apagar ao enviar ✔ 217be62
- [x] 🆕 (pedido de 2026-11-02, diferença do web) A lista de conversas mostra o rascunho: "Rascunho:" na cor principal e o texto em uma linha (ou "2 anexos"); "digitando" e "gravando" por cima; a ordem não muda; testado no emulador ✔ d615b0b

### 7.12 Votação em grupo (FC-516, FC-517, FC-518, MSG-20, ENV-22)
- [x] Store/repositório de enquetes: cache por id; leituras simultâneas deduplicadas ✔ c182ddc
- [x] Bolha: `GET /enquete?id=<conteudo>`; "Carregando votação..." / erro ✔ b6d8631
- [x] Bolha: nome do remetente (grupo, mensagem de outro), "📊 <pergunta>", "Escolha uma opção" / "Escolha uma ou mais opções" ✔ b6d8631
- [x] Bolha: cada opção com círculo (única) ou quadrado (múltipla) + ✓, texto, contagem, barra `round(votos / total_votantes × 100)%`, nomes dos votantes ✔ b6d8631
- [x] Bolha: rodapé "1 pessoa votou" / "N pessoas votaram" + hora/status ✔ b6d8631
- [x] Votar: única → troca o voto (tocar na marcada tira); múltipla → marca/desmarca ✔ b6d8631
- [x] `POST /enquete/votar {enquete_id, opcoes:[lista completa]}` → substituir o cache; desabilitar durante o voto; erro → "Não foi possível votar" ✔ b6d8631
- [x] WS 62 → reler `GET /enquete` só se estiver em cache/na tela ✔ c182ddc
- [x] Resumo "Votação" em prévia, notificação, citação, atividade e chat da chamada — prévia da lista ("📊 Votação"), notificação, citação e chat da chamada (é o chat completo); a tela de atividades ainda não existe (etapa 8) e usa o mesmo resumo quando vier ✔ b6d8631
- [x] Criar: "+" → "Votação" (só em grupo) → bottom sheet "Nova votação" ✔ b6d8631
- [x] Criar: "Pergunta" (≤ 300, placeholder "Ex.: Onde vamos almoçar?"), "Opções" 2–12 (≤ 200), "+ Adicionar opção", remover acima de 2 ✔ b6d8631
- [x] Criar: "Permitir várias escolhas" / "Cada pessoa pode marcar mais de uma opção." ✔ b6d8631
- [x] Criar: "Cancelar" / "Criar votação" ("Criando..."), habilitado com pergunta e ≥ 2 opções ✔ b6d8631
- [x] `PUT /enquete {conversa_id, pergunta, opcoes (preenchidas, trim), multipla}` → atualizar a conversa; mostrar os erros do servidor ✔ b6d8631
- [x] Esconder "Encaminhar" no menu de uma mensagem de votação (o servidor recusa com 400) — feito com o 7.6 ✔ 19add2b
- [x] 🆕 `5cad911` DTO `Enquete` com `encerra_em`, `encerrada_em`, `encerrada`, `pode_encerrar`, `pode_alterar_prazo`; rotas `POST /enquete/encerrar {enquete_id}` e `PATCH /enquete {enquete_id, encerra_em|null}` (as duas devolvem a enquete e mandam o WS 62) ✔ c182ddc
- [x] 🆕 `785bdef` Criar: "Definir data final" / "Depois dela ninguém vota mais. Dá para mudar ou encerrar antes pela votação." + data e hora (sugestão: amanhã, na próxima hora cheia); erros "Informe a data e a hora", "A data final precisa estar no futuro", "A data final não pode passar de 1 ano" (com erro, "Criar votação" desabilitado); vai como `encerra_em` ✔ b6d8631
- [x] 🆕 `785bdef` Bolha aberta com data final: "Escolha uma opção · encerra hoje 18:00" ("amanhã 08:30", "12/10 18:00"; com o ano se for outro) ✔ b6d8631
- [x] 🆕 `785bdef` Quem criou (`pode_alterar_prazo`): "Definir data final" / "Alterar data final" → "Data final" com "Tirar data" (se tem), "Cancelar" e "Salvar"; erro "Não foi possível mudar a data final" ✔ b6d8631
- [x] 🆕 `785bdef` Quem criou a votação ou o grupo (`pode_encerrar`): "Encerrar votação" → confirmação de perigo "Encerrar votação" / "Depois de encerrada, ninguém vota mais e o resultado fica como está." / "Encerrar"; erro "Não foi possível encerrar a votação" ✔ b6d8631
- [x] 🆕 `785bdef` Encerrada (`encerrada`, ou `encerra_em` vencido com a bolha na tela, na hora exata): "🔒 Votação encerrada <quando>", opções desabilitadas, botões somem, a mais votada (empates com votos) em negrito com 🏆 ✔ b6d8631
- [x] 🆕 `eaa8bac` Votação oculta revelada (3.4): resumo só de leitura "📊 <pergunta>" + contagem por opção ("Votação encerrada" se for o caso); "Carregando votação..." / erro ✔ b6d8631
- [x] **Teste:** criar no celular, votar no web → a barra atualiza no celular sem recarregar — criada no emulador como A; o voto do B foi pela API (mesma rota e WS 62 que o web usa) e a barra mudou na hora ✔ b6d8631

### 7.13 🆕 Postagens em grupo (FC-317, FC-522, MSG-22, ENV-26) — servidor `12cf0cf`, web `d202c06`
- [x] DTO e rotas: `postagem {titulo, respostas, nao_lidas, ultimas}` na mensagem; `GET /postagem/respostas?id=`, `POST /postagem/visualizar {postagem_id}`; WS 64 (o mínimo, para o contador, vem antes, no 8.7) — `PostagemDto`/`Postagem`, Room v4 (`postagemJson`), `visualizarPostagem`, `respostasPostagem`, evento 64 ✔ 4ba2643
- [x] Bolha de postagem: "Postagem · <remetente>" (ou "Você"), título, conteúdos, "Nenhuma resposta ainda" / "1 resposta" / "N respostas", selo "N novas", as 2 últimas respostas, "Ver todas as N" / "Mostrar menos"; resposta apagada = "Mensagem apagada"; classificação depois de Excluída e Chamada, antes de Imagem — 🆕 `e33ecba`: na largura toda do chat, com o "⋯" dentro do cartão e o avatar em cada resposta — `BolhaPostagem` (cartão na largura toda; no Android o menu é o toque longo no cartão) ✔ 2033b39
- [x] Responder embaixo: campo "Responder à postagem" (só texto), `PUT /mensagem {…, postagem_id}`, recarregar as respostas e a lista — 🆕 `e33ecba`: **mudou**: o botão "Responder à postagem" leva ao campo do chat (faixa "Respondendo à postagem de <remetente>" com × "Não responder à postagem"); vai qualquer conteúdo com `postagem_id` — texto, anexos, figurinha, código e gravação; a resposta na fila fica embaixo da postagem (Room v5, `postagemId`) e, ao sair, a postagem é relida; sem "Agendar" ✔ 2033b39
- [x] Criar: "+" › "Postagem" (só grupo), faixa "Postagem: as respostas ficam embaixo dela" com "Título (opcional)" (até 150) e X "Não postar"; a próxima mensagem vira a postagem (`postagem:{titulo}`) ✔ 2033b39
- [x] **Teste:** postar e responder dos dois lados (web e Android); o contador zera; a notificação de resposta chega (5.4) — no emulador, com o B pela API (as rotas do web): postar, responder, "Ver todas", resposta do B ao vivo (WS 64) e o contador zerado ✔ 2033b39; a notificação de resposta chegou com o app em segundo plano ✔ 6f9a298

### 7.14 🆕 Pastas de mensagens (CON-17, MSG-23, MSG-24, ENV-29; FC-223, FC-318, FC-527) — servidor `ac710eb`, web `f351190`
- [x] DTOs e rotas (`/pastas`, `/pasta`, `/pasta/mensagens` com o DELETE com corpo JSON, `@HTTP(hasBody = true)`); `pastas` (opcional) nas mensagens, guardado no Room; WS 67 — Room v13; as pastas ficam na memória e são relidas na reconexão ✔ 2a58133
- [x] Folha "Pastas de mensagens" no "⋮" da direta: lista (nome, cor, compartilhada, contador), criar (até 60), renomear, cor (paleta do web), compartilhar, excluir com a confirmação do web (só o dono) — paleta registrada como proposta (`cores.md` §6.5) ✔ 2a58133
- [x] Selecionar: toque longo › "Selecionar"; barra "N selecionadas" com "Pôr na pasta" e "×"; só mensagens salvas ✔ 2a58133
- [x] Marcas na bolha: até 3 bolinhas na cor da pasta (atrás do ✓ na enviada; ao lado e tocáveis na recebida) ✔ 2a58133
- [x] Pasta aberta: as mensagens dela (50 por página, `antes`), sem campo; "Ver na conversa", "Tirar da pasta" (uma ou várias), voltar — com "Responder" e "Selecionar" no toque longo ✔ 2a58133
- [x] 🆕 `b104db8`/`57bd9f0` Sugestões de pasta pela IA, com a IA ligada e alguma pasta: "Sugerir pastas" na folha; `POST /pastas/sugerir` (com `ignorar`) e `GET /pastas/sugestao` a cada 2 s até sair de "processando"; cada sugestão com quem escreveu, a prévia e a pasta, ✓ põe na pasta e ✕ ignora (guardado no aparelho por pessoa e conversa); "Aceitar todas" com uma chamada por pasta (CON-18, FC-225) ✔ b8695b5 (falta conferir com um servidor de IA; no emulador, com a resposta simulada)
- [x] **Teste:** criar, compartilhar e pôr mensagens com o web do outro lado (WS 67 nos dois sentidos) — no emulador, com o C pela API (WS 67 nos dois sentidos); com o web em 2026-10-23: pasta compartilhada criada no web apareceu no app; compartilhada e mensagem posta no app apareceram no web na hora ✔ 0cae929

---

## Etapa 8 — Atividades, pesquisa, perfil e configurações

- [x] Criar os módulos `:feature:atividades`, `:feature:pesquisa` e `:feature:config` (adiados da 1.2) — `:feature:atividades` (8.1), `:feature:pesquisa` (8.2) e `:feature:config` (8.3, com o perfil; as configurações entram no 8.5) ✔ 143d8d6
### 8.1 Atividades (FC-800, ATV-01, ATV-02)
- [x] Aba Atividades: `GET /atividades?antes=0&limite=30` ✔ 84a6ec3
- [x] Paginação: perto do fim → `antes=<id da última>`; fim quando vierem < 30 ✔ 84a6ec3
- [x] Agrupar Hoje / Ontem / `dd/MM/aaaa` ✔ 84a6ec3
- [x] Item: avatar com selo (emoji, "↩", "@", "✆"), "**autor** descrição", "em <grupo>", prévia, hora, "Nova" ✔ 84a6ec3
- [x] Descrições: "reagiu <emoji> à sua mensagem", "respondeu sua mensagem", "mencionou você", "ligou (chamada perdida)" / "ligou (chamada de vídeo perdida)" ✔ 84a6ec3
- [x] Toque: com `mensagem_id` → ir para a mensagem; sem → abrir a conversa ✔ 84a6ec3
- [x] Badge: `GET /atividades/novas` → `{quantidade}` ao conectar e a cada WS 61 (`99+`) ✔ 84a6ec3
- [x] Abrir a aba → `POST /atividades/vistas` → zerar o badge (itens seguem marcados como "Nova" enquanto aberta) ✔ 84a6ec3
- [x] Vazio: "Nenhuma atividade ainda." / "Reações, respostas, menções e chamadas perdidas aparecem aqui." ✔ 84a6ec3
- [x] 🆕 `e25c4db` Resposta ou menção já lida no chat deixa de contar como nova (o servidor manda o WS 61 ao ler): conferir que o contador cai e reler a lista guardada (ATV-01) — com a aba fechada, o WS 61 relê a primeira página se há lista guardada (+ teste). No emulador: resposta do B → contador 2; o A leu no chat → 1, e a resposta ficou sem "Nova" ✔ a2af7f6
- [x] 🆕 `ef13c22` Atividade **pendente até concluir** (no lugar de "nova"): o contador é o de pendentes (abrir a aba não zera); "Marcar como concluída" (`POST /atividade/concluir`); a chamada perdida conclui ao tocar; minhas mensagens com reação à vista → `POST /atividades/reacoes-vistas`; tipo 5 "pediu que você confirme a leitura" (selo ✓) (ATV-01) — `pendente` no modelo e no Room (v8, `@RenameColumn`), `AtividadesRepositorio.concluir`, `MensagensRepositorio.reacoesVistas` (+ testes). No emulador: pendentes destacadas, contador 2 → 1 ao concluir o pedido → 0 ao ver a reação no chat ✔ 2219208

### 8.2 Pesquisa (FC-801, PES-01, PES-02)
- [x] Na conversa: ícone de busca → campo (no Android, "⋮" → "Pesquisar na conversa", para não apertar os ícones de ligar) → `GET /pesquisar?texto=&conversa=<id>` → resultados (mais recentes primeiro) → ir para a mensagem ✔ 28cef66
- [x] Global: "Pesquisar em todos os chats" → `GET /pesquisar?texto=&conversa=0` ✔ 28cef66
- [x] Resultados agrupados por conversa: remetente, data `dd/MM/aa HH:mm`, trecho com o termo destacado ✔ 28cef66
- [x] Estados "Pesquisando…" / "Nenhum resultado encontrado." ✔ 28cef66
- [x] 🆕 `d202c06` Painel de resultados novo: "N resultados para “termo”" / "Nenhuma mensagem com “termo”"; cada resultado com autor ("Você"), quando e o trecho com o termo destacado; do mais antigo ao mais novo (PES-01, FC-524) — contagem (plural), "Nenhuma mensagem com “termo”", "Você", do mais antigo ao mais novo; a data segue `dd/MM/aa HH:mm` ✔ 923297f
- [x] 🆕 `6d20ff7`/`e33ecba` Resultados também dos chats das ligações feitas na conversa: tirar o filtro por `conversaId` do `MensagensRepositorio.pesquisar`, mostrar o selo "no chat da ligação" e abrir a conversa do resultado (`abrirResultado` passa a conversa aberta) (PES-01, FC-524) — sem o filtro; selo "no chat da ligação"; `abrirResultado` abre a conversa da mensagem. No emulador: "abacaxi" na direta achou a mensagem do chat da ligação e abriu o grupo nela ✔ 923297f

### 8.3 Perfil (FC-802, AUT-06, AUT-07, AUT-08)
- [x] Editar nome e e-mail → `PATCH /usuario {id, nome, email}` → "Dados atualizados com sucesso." ✔ 143d8d6
- [x] Alterar senha: atual, nova (≥ 6), confirmação → `POST /alterar-senha {senha_atual, senha}` ✔ 143d8d6
- [x] Mensagens: "Preencha todos os campos de senha.", "A nova senha deve ter pelo menos 6 caracteres.", "A confirmação da senha não confere.", "Senha alterada com sucesso." ✔ 143d8d6
- [x] Avatar: Photo Picker → recorte quadrado central 256×256 → JPEG 85% → upload (4.1) → `PATCH /usuario {id, avatar_anexo_id}` ✔ 143d8d6
- [x] Remover avatar: `PATCH /usuario {id, avatar_anexo_id:null}` ✔ 143d8d6
- [x] Avatar com URL expirada → renovar (no máximo a cada 30 s) ✔ 143d8d6
- [x] 🆕 `ac710eb` "Armazenamento" (espaço usado, `GET /usuario/espaco`) entre a foto e os dados, e "Usuário desde dd/mm/aaaa" debaixo de "Nome e e-mail visíveis na sua conta.", como o web (ANX-17, AUT-11, FC-423) — `ArmazenamentoViewModel`; no emulador, "200.9 MB usados…" e "Usuário desde 07/10/2026" ✔ 08e2e77

### 8.4 Perfil de outro usuário (FC-803, AUT-10)
- [x] Toque no avatar da direta (lista ou cabeçalho) → bottom sheet: foto, nome, e-mail, telefone ("Não informado"), "Ligar"; o "Ver anexos" entra com a tela do 8.6 ✔ 4d53ba8 (o "Ver anexos" veio com o 8.6) ✔ 95b9bb5
- [x] 🆕 `ac710eb` "Usuário desde" na folha do perfil, só com a data (AUT-11) — `FichaUsuario.criadoEm`; no emulador, a folha do C mostrou "Usuário desde 08/10/2026" ✔ 08e2e77

### 8.5 Configurações (FC-804…808)
- [x] Tela com seções: Perfil, Aparência, Notificações, Chamadas, Permissões, Servidor, Sistema*, Acessos*, Ramal SIP, Sobre — todas, mais "Sair"; o Ramal SIP fica com o SIP (etapa 9) ✔ afd3269
- [x] Aparência: Sistema / Claro / Escuro (+ Material You opcional) — padrão **Claro** enquanto o esquema escuro for proposta (`cores.md` pergunta 9); sem Material You (só as cores do `cores.md`) ✔ 5214cce
- [x] Notificações: atalhos para as configurações de cada canal (e as do app), com o estado de cada um ✔ ee1237c
- [x] Permissões: estado de notificações, microfone, câmera, full-screen intent e bateria, com botão para o sistema ("Permitir" pede pelo diálogo; negada de vez abre o sistema) ✔ ee1237c
- [x] Chamadas: redução de ruído, cancelamento de eco, ganho automático, qualidade de áudio (32/64/128), resolução (360/720/1080), fps (15/24/30), banda; "Restaurar padrão" — valem a partir da próxima chamada; a prioridade da tela vem com o compartilhamento (etapa 9) ✔ 705ee2e
- [x] Sobre: versão do app, servidor conectado, licenças ✔ 5214cce
- [x] `GET /usuario/permissoes` → mostrar Sistema (`parametros`) e Acessos (`permissoes`) só para quem tem (relido a cada abertura da aba e depois de mexer em Acessos) ✔ afd3269
- [x] Sistema: `GET /parametros`; editar Firebase (ID do projeto, e-mail, chave — nunca exibida), forçar relay TURN, dias de gravação (0–36500), transcritor (URL, idioma); `PATCH /parametros` só com o que mudou ✔ afd3269
- [x] Acessos: `GET /permissoes` → tabela usuário × permissão com busca; `PUT /permissao/usuario {usuario_id, codigo}`; `DELETE /permissao/usuario?usuario_id=&codigo=`; aviso de "modo aberto" (no celular, uma linha por usuário com uma caixa por permissão) ✔ afd3269
- [x] 🆕 `769bd7d` Configurações › Privacidade: "Aparecer offline", "Mostrar o visto por último", "Mostrar quando estou na conversa" (textos do web; `GET /usuario/privacidade`, `PATCH /usuario`; com "Aparecer offline", as outras duas desabilitadas) (CFG-09, FC-810) — `PrivacidadeTela`; muda na hora e volta se o servidor recusar. No emulador, o C viu o A ficar offline e voltar ✔ ab62486
- [x] 🆕 `17c49a4` Texto do Status na Privacidade: "…ausente quando ele está escondido ou parado há 30 segundos…" (CFG-09, FC-226) ✔ 7726b40
- [ ] 🆕 `769bd7d` Sistema › "Inteligência artificial" (endereço, modelo, token, "Testar conexão") — 🆕 `ac710eb`: e o servidor de embeddings próprio (endereço, token, "Testar embeddings") — uso de administrador; avaliar se fica só no web (CFG-07, FC-812)
- [x] 🆕 `ef13c22`/`9c6e8a6` Acessos com as permissões de uso: são 32 (6 de administração + 26 de uso, `uso` no `GET /permissoes`); a linha de caixas por pessoa passa da tela. Como o web: lista de pessoas que se abre ("Administração", "N de M"), com os grupos Administração, Enviar, Mensagens, Grupos, Chamadas, Configurações e Outras e os nomes curtos; as próprias permissões marcadas ficam travadas ("Você não pode retirar as próprias permissões") (CFG-08, FC-813) — `gruposDePermissoes`, `quantasDe`, `temAdministracao`, `propriaMarcada` (+ 2 testes); `PermissaoDto.uso`. No emulador: "26 de 32" por pessoa e, aberta, os grupos com as próprias marcadas travadas ✔ 91d5681
- [ ] 🆕 `9c6e8a6` Usuários, Bots, Ferramentas e Conhecimento (administração): avaliar se ficam só no web, junto da FC-812 (CFG-11…14, FC-815)
- [x] 🆕 `ac710eb` Acessos depois da junção: sem `usuarios`, `permissoes` como "Pessoas" (textos do modo aberto), `localizacao` no grupo Enviar ("Localização e trajeto"); espaço, "Usuário desde" e selo "Bot" em cada pessoa (CFG-08, GER-09, AUT-11, FC-816) — no emulador, "Ninguém tem a permissão Pessoas ainda", "200.9 MB · Usuário desde 07/10/2026", "Localização e trajeto" no fim do Enviar e a administração sem "Usuários" ✔ 08e2e77
- [ ] 🆕 `be17b8e`/`8385b22` Telefonia (SIP) de cada pessoa: com a permissão de administração `sip` (migração 057), a aba "Telefonia (SIP)" no painel da pessoa (ramal, senha, domínio, WebSocket, usuário de autenticação, nome de exibição, TURN do PABX, ativo; `GET`/`PUT`/`DELETE /sip/usuario`) e o rótulo próprio de `sip` (feito: "Configurar o SIP", como o web, ✔ 6e93ca1) — a aba depende da decisão sobre a administração no app (SIP-06, FC-817, FC-812, FC-815)

### 8.6 Anexos da conversa (FC-809, ANX-13)
- [x] A partir do perfil ou do grupo: "Ver anexos" (🆕 `eaa8bac`: no web, os anexos ficam dentro do painel do grupo) — folha do perfil (lista e cabeçalho) e item nos dados do grupo ✔ 95b9bb5
- [x] `GET /anexos?conversa=&direcao=(enviados|recebidos|)&tipos=2,3,4,5&antes=<anexo_id>&limite=60` ✔ 95b9bb5
- [x] Filtros: Todos / Enviados / Recebidos e Todos / Imagens / Arquivos / Áudios / Gravações ✔ 95b9bb5
- [x] Imagens em grade; demais em lista (nome, tamanho, data, autor); ações "Abrir mensagem" e "Baixar" — o toque abre: imagem e vídeo no visualizador do chat, PDF no do app, o resto com outro app ✔ 95b9bb5
- [x] Paginação infinita ✔ 95b9bb5
- [ ] 🆕 `f351190` Anexos de todas as conversas (`GET /anexos?conversa=0`, com o nome da conversa em cada item): avaliar onde entra no app (ANX-13, FC-424)

### 8.7 🆕 O que o update de 2026-10-13 quebrou (servidor `12cf0cf`, web `d202c06`) — fazer primeiro
- [x] Postagens: as respostas ficam fora do fluxo, mas contam nas não lidas e viram a prévia da lista — no emulador, depois de abrir o grupo, ficou "1 não lida" para sempre. Ler `postagem` no DTO, `POST /postagem/visualizar {postagem_id}` quando a postagem aparece, tratar o WS 64 e não reconsultar em laço os ids do WS 3 que são respostas (FC-316) — `MensagensRepositorio.visualizarPostagem` (desconta, marca e relê; chave = resposta mais recente), WS 64/8/65 releem, ids do WS 3 fora do fluxo procurados uma vez (+ testes). No emulador: a resposta presa desde 13/10 zerou; resposta nova com a lista ou com o grupo aberto também ✔ 4ba2643
- [x] Figurinhas: o web passou a usar só o pacote "Noto" (55, `noto/<nome>`) e apagou básico/rostos/coisas — hoje as do web aparecem no Android como "Figurinha", e as do Android no web. Embutir o pacote Noto nos assets (3,7 MB), seletor só com ele e o crédito "Animated Noto Emoji © Google, CC BY 4.0"; manter os assets antigos para desenhar mensagens antigas (FC-417, ENV-04) — `PACOTE_NOTO` gerado do web; seletor só com ele e o crédito; os antigos ficam em `PACOTES_ANTIGOS` (mensagens antigas continuam animadas). No emulador: `noto/festejando` do B apareceu animada; o seletor mandou `noto/legal` ✔ a7a6c8a
- [x] "Chamar de novo" do web não toca no Android: o WS 51 de uma chamada que o aparelho já recusou ou perdeu é ignorado (`encerradas` no `GerenciadorChamadas`) — conferir `GET /chamada/dados` e tocar se o meu status voltou a 1 com a chamada em andamento (+ teste) (FC-724) — `chamadoDeNovo`: toca só com o meu status pendente, `recusou_em` preenchido e a chamada em andamento; as encerradas pelo 52 nem consultam (+ 3 testes) ✔ 936c3ee
- [x] Chat da chamada reaproveitado: `PUT /chamada/chat` pode devolver a conversa de origem (até a direta); quem não é membro dela recebe o WS 57 `chat` e 403 ao abrir — conferir que o Android abre a conversa de origem e avisa no 403 em vez de falhar calado (FC-725, CHA-18, CHA-24) — 🆕 2026-10-15: o servidor `6d20ff7` voltou a criar um grupo novo por ligação (sem "Chamada: "), e só reaproveita dentro do chat de outra ligação; sobra conferir que o app abre o `conversa_id` que vier (e ajustar a fixture "Chamada: Ana, Bruno" do `ChatViewModelTest`) — conferido: o app só abre o `conversa_id` que vier (nada supõe nome ou tipo); fixture atualizada. No emulador: ligação 1:1, "Chat da chamada" → grupo novo "Teste Android A, Teste Android B" aberto ✔ 18495c2
- [x] **Teste:** no emulador contra o web: a postagem com resposta zera o contador; figurinha Noto nos dois sentidos; o "Chamar de novo" do web toca no Android; o chat de uma chamada 1:1 abre a própria conversa — no emulador, com o B pela API (as mesmas rotas do web): contador da postagem zerou; Noto nos dois sentidos; "chamar de novo" numa chamada de vídeo com A, B e C fez o A tocar de novo (o A recusou arrastando); chat da ligação 1:1 criou o grupo novo ✔ 18495c2

### 8.8 🆕 Recursos de IA (FC-419, FC-811, FC-523, CON-14, ENV-25, GER-08) — `769bd7d`, `05507a0`, `f798e9c`
- [x] `GET /recursos` uma vez por sessão → `{transcricao, ia}`; esconder Transcrever, Resumir e Sugestão quando o servidor não tem (GER-08) — `RecursosRepositorio` lê os dois e o Transcrever já some ✔ db8bc35; "Resumir conversa" ✔ 110f742 e a sugestão (e a chave dela na Privacidade) só aparecem com `ia` ✔ f392ce4
- [x] "Resumir conversa" no "⋮" do chat (só com IA): períodos "Últimas 24 horas", "7 dias", "30 dias", "Últimas 400 mensagens"; `POST /conversa/resumo` e `GET /conversa/resumo?id=` a cada 2 s; assuntos com pendências e "Ver na conversa (N mensagens)" (CON-14) — `ResumoViewModel` e a folha `FolhaResumo` (textos do web; a consulta só roda com a folha aberta; "Ver na conversa" fecha e vai à primeira mensagem do assunto). No emulador, sem IA no servidor de dev, o item não aparece ✔ 110f742
- [x] Guardar o último resumo de cada conversa no aparelho (Room) e retomar a consulta se estava processando; linha "Resumo de dd/MM às HH:MM · período · N mensagens" (CON-14) — `ResumosRepositorio` e a tabela `resumo` (Room v11, por usuário e conversa, o JSON do servidor e a hora do pedido); consulta sem rede continua, o pedido perdido (404) vira erro com o motivo ✔ 110f742
- [x] Sugestão de texto (`POST /ia/sugestao`, 600 ms parado, ≥ 3 caracteres, cursor no fim): no celular, chip de sugestão acima do teclado em vez do Tab; chave "Sugerir a continuação ao digitar" na Privacidade, preferência do aparelho (ENV-25) — baixa prioridade — `SugestaoDaIa` (pede com o campo em foco, sem seleção, sem menção aberta; cada mudança cancela o pedido; tocar insere, "×" descarta), `SugestoesRepositorio` (falha vira vazio) e a seção "Inteligência artificial" na Privacidade (DataStore, padrão ligada). No emulador, sem IA no servidor de dev, a chave e o chip não aparecem ✔ f392ce4
- [ ] **Teste:** com um servidor de IA configurado no Sistema do servidor de dev — ⛔ mexe nos parâmetros do servidor: pedir antes

### 8.9 🆕 Permissões de uso (GER-09, FC-814) — servidor `ef13c22`, web `9c6e8a6`
- [x] Ler as próprias permissões (`GET /usuario/permissoes`, 32 códigos) ao entrar e cada vez que o app volta à frente (o servidor não avisa mudança pelo WS; o web lê só ao abrir) — `SistemaRepositorio.permissoesDeUso` (presas ao usuário; antes de carregar, tudo pode, como o `auth.pode` do web) e `iniciar()` no `Application`; `LocalPermissoesDeUso` na raiz da `MainActivity` e da `ChamadaActivity` ✔ 946c410
- [x] Esconder ou travar o que a pessoa não pode, como o web (`utils/permissoesUso.ts`): enviar emoji, figurinha, imagem, vídeo, áudio e arquivo; responder, encaminhar, reagir, agendar, pedir confirmação, ocultar; criar grupo, postagem, votação; chamada de áudio, de vídeo (e ligar o vídeo); nome, e-mail, avatar, senha e privacidade — "+" (Galeria, Câmera, Documento, Figurinha, Votação, Postagem, Confirmar leitura), microfone, agendar; menu da mensagem (reações, Responder, Responder no privado, Encaminhar, Pedir confirmação, Ocultar), chips de reação e deslizar para responder; ligar no cabeçalho, no perfil, no histórico e o vídeo na chamada; Novo grupo; Aparência e Chamadas nas Configurações; perfil (foto, nome, e-mail, senha) e Privacidade com os textos do web; anexos escolhidos ou colados sem a permissão ficam de fora ("Você não tem permissão para enviar arquivos.") ✔ 946c410
- [x] Mostrar a mensagem do 403 ("Você não tem permissão para: …"): hoje o envio só marca "falhou" e ligar o vídeo abre a câmera e o aviso aos outros falha em silêncio — `EnvioMensagens.recusas`: a bolha fica "falhou" e a conversa mostra o motivo do servidor (vale para o emoji, que vem do teclado, e para o "Enviar para…"); o "ativar vídeo" some sem a permissão ✔ 946c410
- [x] Perfil: mandar só as chaves que mudaram (hoje "Salvar" manda nome e e-mail juntos e exigiria as duas permissões) — o campo travado não vai (`alterarDados(nome?, email?)`) ✔ 946c410
- [x] **Teste:** retirar pelo web uma permissão de uso da conta B e conferir no app que o botão some e o 403 aparece com o motivo — no emulador (A), com a tabela `permissao_usuario` copiada antes e restaurada depois (o servidor voltou ao modo aberto): o B ganhou "permissoes" e tirou 12 do A; sumiram vídeo no cabeçalho, Confirmar leitura, reações, Encaminhar, Novo grupo e Aparência; perfil e Privacidade travados; PDF barrado; resposta recusada com "Você não tem permissão para: responder mensagens." e, de volta à frente, o Responder sumiu ✔ 946c410

---

## Etapa 9 — Extras (avaliar antes de fazer)

- [ ] Ramal SIP — configuração: `GET /sip`; ~~`PUT /sip` (se não existe) ou `PATCH /sip {id, …}` (se existe)~~ — 🆕 `be17b8e`/`8385b22`: só leitura (o ramal, o estado do registro e "Reconectar"); quem configura é o administrador (8.5, SIP-06).
- [x] 🆕 `be17b8e` Tirar `incluirSip`/`alterarSip` do `ConversaApi` (as rotas dão 404) e pôr `turn_server`/`turn_user`/`turn_password` no `SipDto` (com teste) ✔ 6e93ca1
- [ ] Ramal SIP — spike: Linphone SDK (licença GPL/comercial) vs PJSIP; transporte WSS + ~~ICE via `/ice`~~ 🆕 `be17b8e`/`8385b22` STUN e o TURN do PABX (do `GET /sip`); o destino aceita o número ou o endereço SIP completo
- [ ] Ramal SIP — registro, discador com DTMF, chamada recebida, integração com o Telecom
- [ ] Compartilhar a tela do celular (`MediaProjection` + FGS `mediaProjection` + captura de áudio)
- [ ] Bubbles para conversas
- [ ] Cor de destaque personalizada

---

## Qualidade (fazer junto, ao longo de tudo)

- [ ] Testes unitários: parsers (WS, datas, código, menções, classificação), `CallManager`, repositórios (MockWebServer)
- [ ] Testes instrumentados: login, abrir conversa e enviar, chamada (smoke)
- [ ] Meta de cobertura: ≥ 70% no `:core` e no `CallManager`
- [ ] Acessibilidade: TalkBack nas telas críticas, alvos de 48 dp, `contentDescription`, contraste
- [ ] R8 ligado no release + regras para kotlinx.serialization e WebRTC
- [ ] `signingConfig` de release com a keystore fora do Git (variáveis de ambiente/secrets do CI)
- [x] 🆕 Versão de teste no GitHub, como no Tabernáculo (pedido de 2026-11-02): `publicar.ps1` — cópia limpa da `reescrita` do GitHub, testes, APK de debug de 64 bits (`arm64-v8a`) e de 32 (`armeabi-v7a`), Pre-release `v2.0.0-teste.N` (`docs/desenvolvimento/versoes-e-release.md`); a primeira, `v2.0.0-teste.1`, saiu do `1687fe9` ✔ d385e07
- [ ] **Teste:** instalar a `v2.0.0-teste.1` no celular baixando pelo GitHub (por cima do debug de antes, com o servidor e o login)
- [x] Timber: árvore de debug; nada de log em release — 🔄 decisão de 2026-10-31: o logcat continua só no debug, e o **registro do app** em arquivo vale também no release (sem token, senha nem conteúdo; o problema #4 era o logcat) ✔ edadc75
- [x] 🆕 Registro do app (pedido de 2026-10-31): `:core:registro` grava tudo o que passa pelo Timber em `files/registro/AAAA-MM-DD.log`, por 7 dias (teto de 60 MB), com o `Sigilo` e a pilha da falha fatal ✔ edadc75
- [x] 🆕 O que entra: cada requisição HTTP (tempos, conexão, erro), o tempo real (eventos sem conteúdo), sessão, sincronização, fila de envio e WorkManager, notificações, chamadas e mídia (ICE, WHIP/WHEP), conexão em segundo plano, aparelho, rede, energia, permissões, telas, por que o processo anterior terminou (ANR com pilhas) e a thread principal travada ✔ edadc75
- [x] 🆕 Tela "Registro do app" (Configurações e barra da tela Servidor): ver as últimas entradas, só avisos e erros, compartilhar o zip e apagar ✔ edadc75
- [x] 🆕 O tamanho do registro em bytes abaixo de 1 kB ("121 B", não "0 kB" logo depois do Apagar) ✔ 88a2327
- [x] **Teste:** no celular, o arquivo, o Compartilhar, o filtro "Só avisos e erros" (com avisos provocados parando o proxy de dev) e o Apagar (com o Cancelar) ✔ edadc75
- [x] **Teste:** `RegexNoAndroidTest` no emulador (o `Sigilo`) ✔ 2aa5387
- [ ] **Teste:** no servidor do trabalho, mandar o zip no próximo problema
- [ ] (Opcional) Crashlytics sem dados de mensagem — o registro do app já guarda as falhas fatais e os ANRs no aparelho
- [ ] Manifest com as permissões mínimas: nada de `READ_MEDIA_*`, `SYSTEM_ALERT_WINDOW` ou `DISABLE_KEYGUARD`
- [ ] Play Console: declarações de FGS (`phoneCall`, `microphone`, `camera`) e de full-screen intent
- [ ] Ícone adaptativo, splash screen API, nome do app, prints para a loja
  - [x] 🆕 Ícone da cabeça do papagaio (pedido de 2026-11-28): adaptativo com fundo, frente e monocromático (ícone temático do Android 13) em PNG por densidade, mais os legados `ic_launcher`/`ic_launcher_round`; splash do sistema só com o fundo do tema e o ícone parado, e a `TelaDeAbertura` (Compose) com a entrada do Lottie do ícone completo (2 s, uma vez); versão 3 / `2.0.1-teste` ✔ ace4fdd
  - [ ] **Teste:** no celular, o ícone na tela inicial (redondo, quadrado e o temático), a abertura no tema claro e no escuro, e que link, notificação e "Compartilhar" vão direto ao app

---

## Opcional — Hotfixes no app ANTIGO (só se alguém depende dele até o novo ficar pronto)

- [ ] Logs: `BODY` só em debug + `redactHeader("Authorization")` (`RetrofitClient.kt:23-29`)
- [ ] Remover os logs de frame/token (`SocketManager.kt:176,417`; `ChatActivity.kt:1151`; `ConversaFcmService.kt:32,48`)
- [ ] Parar de salvar a senha (`UserPreferences.kt`) + `allowBackup="false"`
- [ ] Porta de dev 4430 → 443 (`app/build.gradle.kts:26-27`)
- [ ] Não parar o toque no `onCreate` da `ChamadaActivity` (`:150-151`)
- [ ] Atender pela notificação com `PendingIntent.getActivity`
- [ ] `@POST("mensagem/visualizar")` com corpo `{conversa, mensagem}`
- [ ] `excluida_em` em `Mensagem` → mostrar "Mensagem oculta"
- [ ] `GET /anexo` → ler `{url}` e usar a URL assinada (Glide, áudio, download)
- [ ] Upload pelo fluxo novo (JSON → PUT na URL → confirmar)
- [ ] `GET /api/ice` antes de cada PeerConnection (TURN)
- [ ] Trocar `GET /conversa/dados` por `GET /conversa/usuarios`
- [ ] **Teste:** login, texto, imagem e áudio nos dois sentidos, chamada 1:1 em 4G, atender pela notificação com a tela bloqueada

---

## Revisão periódica
- [ ] Marcar o que foi feito neste TODO (com o commit) — última vez: 2026-10-15 (fechadas as linhas do `:core:webrtc`, dos módulos de feature e do teste de migração; antes, 2026-10-09)
- [ ] Atualizar `docs/auditoria-2026-10/05-matriz-paridade.md` — última vez: 2026-10-15 (coluna "Nova base" e placar: 132 de 153 prontas)
- [ ] Ver se o servidor mudou: `git -C ../conversa log --since="1 week ago" --oneline`; se mudou o contrato → atualizar o doc 01 e as fixtures — última vez: 2026-10-15 (nada depois de `e25c4db`)
- [ ] Ver se o web ganhou funcionalidade nova: `git -C ../conversa-web log --since="1 week ago" --oneline` → acrescentar aqui — última vez: 2026-10-15 (nada depois de `8b43965`)
