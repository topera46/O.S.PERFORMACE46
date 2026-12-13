# O.S.PERFORMACE46 — versão 0.5 (perfis de inicialização)

Projeto Android nativo com Jetpack Compose, compatível com Android 9 (API 28) ou superior.

## Incluído
- Biblioteca de aplicativos/jogos iniciáveis.
- Seleção de um dos quatro perfis antes de abrir o jogo: Econômico, Equilibrado, Alto Desempenho e PERFORMANCE46.
- Perfil escolhido salvo localmente por aplicativo.
- Verificação da memória disponível e do estado térmico do sistema antes da abertura; aviso quando o estado térmico está moderado ou superior.
- Modo visitante, telas preparatórias de conta, dicas e diagnóstico do dispositivo.

## Limitações importantes
- Os perfis organizam recomendações e verificações; não alteram clocks de CPU/GPU nem configurações gráficas internas de outros jogos.
- Nenhum ganho de FPS é garantido. A melhoria possível depende do aparelho, do jogo, da temperatura e das opções oferecidas pelo próprio jogo.
- O Android pode não expor temperatura física da CPU/bateria nem todos os detalhes do processador.
- Login Google/e-mail e sincronização ainda dependem de configurar Firebase Authentication e regras seguras. As telas atuais não autenticam nem armazenam senhas.

## Gerar APK no Android Studio
1. Extraia o ZIP e abra a pasta `OS_PERFORMACE46` no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Use **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Este ZIP contém o projeto-fonte, não um APK. A compilação e os testes em aparelho ainda não foram executados neste ambiente.

## Compilação automática na nuvem (sem instalar ferramentas no PC)
1. Crie um repositório no GitHub e envie o conteúdo desta pasta para ele.
2. Abra a aba **Actions** do repositório e selecione **Build Android APK**.
3. Se necessário, clique em **Run workflow**.
4. Quando a execução terminar com sucesso, abra a execução e baixe o artefato **OS-PERFORMACE46-debug-apk**.
5. Extraia o ZIP do artefato e instale `app-debug.apk` no Android 9 ou superior. Na primeira instalação, o Android pode pedir autorização para instalar apps dessa origem.

O APK gerado por esse fluxo é uma versão **debug** para testes. A compilação ainda precisa ser executada no GitHub Actions e o APK precisa ser testado em um aparelho real.
