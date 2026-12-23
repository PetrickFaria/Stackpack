# Instruções do Stackpack

## Edições

Mantenha as quatro edições independentes e preserve as branches, tags, releases e JARs publicados. A branch `port/neoforge-1.21.11` usa Minecraft 1.21.11, NeoForge 21.11.48, Java 21 e a série 4.x. A branch `port/1.21.11` mantém a edição Forge 61.2.6 (3.x), a branch `port/26.4.1` mantém a edição 26.4.1 (2.x) e a branch `work` mantém a edição 1.19.2 (1.x).

## Versionamento e publicação

Cada atualização destinada à publicação tem uma versão inédita, inclusive quando só altera código, arte, interface, desempenho ou compatibilidade.

1. Consulte as releases, as tags e os JARs já disponibilizados no GitHub para identificar a última versão dessa edição.
2. Incremente `mod_version` em `gradle.properties` uma vez por atualização, seguindo a progressão `4.0.0`, `4.0.1`, `4.0.2` e assim por diante. Mantenha a mesma versão nas tentativas de compilação, nas execuções do GitHub Actions e nos commits intermediários da atualização.
3. Implemente as alterações solicitadas e registre a versão e suas mudanças em `CHANGELOG.md`.
4. Execute os testes de regressão e o workflow **Build and publish Stackpack for NeoForge** na branch `port/neoforge-1.21.11`. Use o JAR gerado pela execução aprovada para o commit da atualização.
5. Confira o SHA-256 e a consistência entre o nome do JAR, o manifesto, os metadados do NeoForge e a versão do changelog.
6. Envie a tag inédita `v<versão>-mc1.21.11-neoforge` no commit validado. O workflow publica o artefato aprovado e o arquivo `.sha256`. Forneça o link direto de download.

O Gradle usa `mod_version` para o nome do JAR e para a versão interna que o NeoForge exibe. Consulte [Portabilidade para NeoForge 1.21.11](PORTABILIDADE-NEOFORGE-1.21.11.md).
