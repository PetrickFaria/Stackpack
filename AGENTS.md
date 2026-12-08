# Instruções do Stackpack

## Versionamento e publicação

Cada atualização destinada à publicação tem uma versão inédita, inclusive quando só altera código, arte, interface, desempenho ou compatibilidade.

1. Consulte as releases, as tags e os JARs já disponibilizados no GitHub para identificar a última versão publicada.
2. Incremente `mod_version` em `gradle.properties` uma vez por atualização, seguindo a progressão `1.0.0`, `1.0.1`, `1.0.2` e assim por diante. Mantenha a mesma versão nas tentativas de compilação, nas execuções do GitHub Actions e nos commits intermediários da atualização.
3. Implemente as alterações solicitadas e registre a versão e suas mudanças em `CHANGELOG.md`.
4. Execute os testes de regressão e o workflow **Build and validate Stackpack**. Use o JAR remapeado gerado pela execução aprovada para o commit da atualização.
5. Confira o SHA-256 e a consistência entre o nome do JAR, o manifesto, os metadados do Forge e a versão do changelog.
6. Publique uma nova release com a tag `v<versão>` no commit validado. Anexe o JAR e o arquivo `.sha256` e forneça o link direto de download. Preserve todas as tags, releases e os JARs publicados anteriormente.

O Gradle usa `mod_version` para o nome do JAR e para a versão interna que o Forge exibe. Consulte [Versionamento e publicação](README.md#versionamento-e-publicação) para o procedimento de entrega.
