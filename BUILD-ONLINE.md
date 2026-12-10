# Gerar o APK na nuvem (GitHub Actions)

Este projeto inclui `.github/workflows/android-apk.yml`. O workflow instala Java 17, Gradle 8.13 e Android SDK 36 em um runner Linux e executa `:app:assembleDebug`. O APK resultante será disponibilizado como artefato da execução.

## Como iniciar
1. Entre em https://github.com e crie um repositório vazio chamado `GhostFaceIPTV2`.
2. Extraia este ZIP e envie **o conteúdo da pasta `GhostFaceIPTV2`** para a raiz do repositório (incluindo a pasta oculta `.github`).
3. No GitHub, abra a aba **Actions** e selecione **Build GhostFace IPTV 2 APK**.
4. Clique em **Run workflow**. Também haverá execução automática quando houver push para `main` ou `master`.
5. Quando terminar com sucesso, abra a execução e baixe o artefato `GhostFace-IPTV2-debug-APK`. Dentro dele estará `app-debug.apk`.

O APK `debug` é instalável para testes. Para distribuir como versão de produção, será necessário configurar uma chave de assinatura privada e um fluxo `release`.

## Estado funcional desta base
- Login Xtream Codes e validação via `player_api.php`.
- Carregamento de categorias e consultas de canais/filmes/séries por categoria.
- Navegação D-pad básica.
- **Ainda não concluído nesta base:** reprodução de streams, EPG, pesquisa por título em todo o catálogo, integração Cast e testes reais em Android TV/Fire TV. A tela de resultados atual pesquisa nomes de categorias, não títulos de todos os itens.

Não coloque usuário/senha IPTV em repositórios ou logs. O app grava as credenciais localmente no dispositivo; use somente serviços e listas para os quais você tenha autorização.
