# Lunyx Aim Assist — Android

Projeto Android nativo (Kotlin), mínimo Android 10 (API 29), com captura de tela autorizada pelo Android, detecção genérica de objetos via ML Kit e sobreposição visual de caixas/retículo.

## O que faz
- Solicita autorização do Android para capturar a tela.
- Usa ML Kit Object Detection em modo stream para localizar objetos na imagem.
- Desenha caixas em volta dos objetos detectados e um retículo central.
- Permite ajustar o tamanho visual do retículo.

## Limites reais
- A detecção é genérica: não reconhece especificamente jogadores, cabeças ou hitboxes do Free Fire.
- Não injeta código no jogo, não lê memória do jogo, não move a mira e não executa disparos.
- A precisão e a taxa de atualização dependem do aparelho, da resolução e da carga do sistema.
- O Android pode bloquear sobreposições em algumas telas ou versões.

## Compilar pelo GitHub Actions
1. Envie todos os arquivos e pastas deste projeto para a raiz de um repositório GitHub, preservando os caminhos.
2. Confirme que `.github/workflows/android-apk.yml` está no repositório.
3. Abra a aba **Actions**.
4. Selecione **Build Android APK** e toque em **Run workflow**.
5. Quando terminar, abra a execução e baixe o artefato `LunyxAimAssist-debug`.

O APK ficará em `app/build/outputs/apk/debug/app-debug.apk` dentro do artefato.

## Compilar localmente
Requer JDK 17, Android SDK com API 35 e Gradle 8.9. Execute:
`gradle :app:assembleDebug`
