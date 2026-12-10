# GhostFace IPTV 2

Projeto Android nativo com entrada exclusiva por Xtream Codes.

## Compilação do APK

O workflow `.github/workflows/android-apk.yml` compila `:app:assembleDebug` no GitHub Actions. Depois de enviar o conteúdo desta pasta para a raiz de um repositório GitHub, abra **Actions**, selecione **Build GhostFace IPTV 2 APK** e use **Run workflow**. O APK de teste ficará no artefato `GhostFace-IPTV2-debug-APK`.

## Estado funcional desta versão-base

- Login Xtream Codes e validação por `player_api.php`.
- Carregamento de categorias e listagem de conteúdo por categoria.
- Navegação D-pad básica e retorno gradual entre telas.
- Confirmação de saída na tela inicial.
- Ainda pendente: reprodução de streams, EPG, pesquisa por títulos de todo o catálogo, Google Cast e testes em Android TV/Fire TV.

Não coloque credenciais IPTV no repositório. Use apenas serviços e listas para os quais tenha autorização.
