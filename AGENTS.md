# Instruções do Stackpack

## Edições

A branch `port/26.4.1` é a edição Minecraft 26.4.1 com Forge 68.0.1 e Java 25. A branch `work` é a edição Minecraft 1.19.2. Mantenha as duas edições independentes e preserve os JARs já publicados. Ao trabalhar nesta branch, use a série de versões 2.x e leia [Migração para 26.4.1](MIGRACAO-26.4.1.md).

## Versionamento e publicação

Cada atualização destinada à publicação tem uma versão inédita, inclusive quando só altera código, arte, interface, desempenho ou compatibilidade.

1. Consulte as releases, as tags e os JARs já disponibilizados no GitHub para identificar a última versão publicada.
2. Incremente `mod_version` em `gradle.properties` uma vez por atualização, seguindo a progressão `2.0.0`, `2.0.1`, `2.0.2` e assim por diante. Mantenha a mesma versão nas tentativas de compilação, nas execuções do GitHub Actions e nos commits intermediários da atualização.
3. Implemente as alterações solicitadas e registre a versão e suas mudanças em `CHANGELOG.md`.
4. Execute os testes de regressão e o workflow **Build and validate Stackpack**. Use o JAR gerado pela execução aprovada para o commit da atualização.
5. Confira o SHA-256 e a consistência entre o nome do JAR, o manifesto, os metadados do Forge e a versão do changelog.
6. Envie a tag `v<versão>-mc26.4.1` no commit validado e publique com o campo `publish_run_id` do workflow, usando o ID da execução aprovada. A release recebe o JAR e o arquivo `.sha256`. Forneça o link direto de download e preserve todas as tags, releases e os JARs publicados anteriormente.

O Gradle usa `mod_version` para o nome do JAR e para a versão interna que o Forge exibe. Consulte [Versionamento e publicação](README.md#versionamento-e-publicação) para o procedimento de entrega.
