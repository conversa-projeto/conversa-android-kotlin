# 2026-11-28 · 01 · Ícone da cabeça do papagaio, abertura com o Lottie e versão 2.0.1-teste

- **Fluxo:** Qualidade, segurança e publicação
- **Tipo:** código | configuração | build
- **Itens:** `TODO.md` › Qualidade › "Ícone adaptativo, splash screen API, nome do app, prints para a loja"
- **Commits:** (preencher depois do commit)

## Contexto
Pedido do responsável em 2026-11-28: trocar o ícone do app (ainda o robô verde do modelo do Android Studio) pelo
ícone da cabeça do papagaio, pronto em `conversa/icone/alternativa-cabeca/android/` (ver o `conversa/icone/README.md`);
abrir o app com a animação do ícone completo (`conversa/icone/animacao/conversa-splash.json`); subir a versão.

## O que foi feito
- **Ícone** (`app/src/main/res/`):
  - saem os `mipmap-*/ic_launcher*.webp` e os vetores do modelo (`drawable/ic_launcher_background.xml` e `_foreground.xml`);
  - entram, em cada `mipmap-{m,h,xh,xxh,xxxh}dpi/`, os PNG de `alternativa-cabeca/android/`: `ic_launcher.png` e
    `ic_launcher_round.png` (legados) e as três camadas de 108 dp `ic_launcher_background.png`, `_foreground.png` e `_monochrome.png`;
  - `mipmap-anydpi/ic_launcher.xml` e `ic_launcher_round.xml`: o `adaptive-icon` do `mipmap-anydpi-v26/ic_launcher.xml`
    de origem (fundo, frente e **monocromático**, o ícone temático do Android 13), apontando para os `@mipmap/` das camadas.
    Fica em `mipmap-anydpi` (sem o `-v26`): o `minSdk` é 28, então o qualificador não mudaria nada.
  - Os SVG `ic_launcher_*.svg` não entram: o Android não lê SVG em `res/`, e os PNG por densidade já são as mesmas camadas.
- **Splash do sistema** (`values/themes.xml`, `values/colors.xml`, `values-night/colors.xml`): o `Theme.Conversa.Inicial`
  continua com o `@mipmap/ic_launcher` (agora a cabeça), parado; o fundo passa a ser a cor nova `fundo_splash`:
  `#F5F5F5` no claro e `#323232` no escuro (o `background` dos dois esquemas, `docs/design/cores.md`).
- **Abertura animada** (`app/src/main/kotlin/com/conversa/app/abertura/TelaDeAbertura.kt`, `res/raw/conversa_splash.json`):
  - Compose, sobre o `MaterialTheme.colorScheme.background` (segue o tema escolhido nas Configurações);
  - toca **uma vez** o marcador `entrada` do Lottie (quadros 0–120, 2 s), que termina no ícone parado, e avisa que acabou;
    o `loop` do arquivo não é usado;
  - com as animações do sistema desligadas, o Lottie vai direto ao último quadro e termina na hora; se o arquivo não
    carregar, segue sem a animação (registra `Ciclo`); teto de 3 s em qualquer caso; registra quanto durou.
- **`MainActivity`:**
  - a abertura só toca quando o app é aberto pelo ícone (`ACTION_MAIN`, sem `savedInstanceState`); link, notificação,
    "Compartilhar" e a Activity recriada vão direto ao app, como antes;
  - a splash do sistema agora espera só o tema quando a abertura toca (o servidor e a sessão carregam enquanto ela toca);
    sem a abertura, espera o tema e o destino, como antes;
  - a primeira tela (servidor, login ou conversas) entra quando a abertura acaba e não por baixo dela (os diálogos da
    primeira tela, como o de notificações, não aparecem por cima da animação); a abertura sai num esmaecer de 250 ms.
    Se o destino ainda não saiu quando a animação acaba, ela fica no último quadro até sair.
- `app/build.gradle.kts`: `lottie-compose` (já no catálogo e no `:feature:chat`) também no `:app`; `versionCode` 2 → **3**
  e `versionName` `2.0.0-dev` → **`2.0.1-teste`**.
- `publicar.ps1` e `docs/desenvolvimento/versoes-e-release.md`: o script aceita o `versionName` com `-teste` (além do `-dev`)
  e tira o sufixo do mesmo jeito; sem isso, a próxima versão de teste pararia em "o versionName diz 2.0.1-teste" (sairia `v2.0.1-teste.N`).

## Como foi verificado
- **Não compilado nesta sessão** (o Gradle não roda no ambiente do agente): a sessão principal compila e instala pelo ADB.
- Conferido à mão: as referências ao `@drawable/ic_launcher_*` (só os dois `adaptive-icon`, trocados); os tamanhos dos PNG
  (48/72/96/144/192 os legados, 108/162/216/324/432 as camadas); o marcador `entrada` no JSON (`tm` 0, `dr` 120).

## Decisões
- PNG em vez de vetor para as camadas: vieram prontos do gerador do ícone (`conversa/icone/fonte/gerar.mjs`), com gradientes
  e brilho que o `VectorDrawable` não faz igual.
- Abertura sem esperar o carregamento terminar além dos 2 s: o carregamento corre em paralelo; a animação não é repetida.
- A splash do sistema segue o modo do aparelho (`values-night`); a abertura segue o tema do app. Se a pessoa escolheu um
  tema diferente do aparelho, a troca de fundo da splash para a abertura aparece.

## Pendências / próximos passos
- Compilar, instalar e conferir no celular (linha **Teste:** no `TODO.md`): o ícone redondo, quadrado e o temático; a
  abertura no claro e no escuro; link, notificação e "Compartilhar" direto ao app.
- A sombra do papagaio no Lottie é o efeito Drop Shadow (`conversa/icone/README.md`): conferir se o lottie-android desenha;
  se não, ela só some.
- Se a animação ficar longa no uso diário, dá para tocar só uma parte da entrada (o `LottieClipSpec` da `TelaDeAbertura`).
