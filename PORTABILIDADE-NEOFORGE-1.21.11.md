# Portabilidade para NeoForge 1.21.11

O Stackpack 4.0.0 usa Minecraft Java 1.21.11, NeoForge 21.11.48 e Java 21. A branch `port/neoforge-1.21.11` parte da tag Forge `v3.0.0-mc1.21.11` no commit `efea7fdba1a3a6ba631e44242d55e7f621cc8761`. A tag de publicação é `v4.0.0-mc1.21.11-neoforge`.

O Gradle lê a versão de `gradle.properties`. O workflow valida o commit da branch, gera o JAR e o SHA-256 e arquiva os relatórios. Quando recebe a tag, publica o JAR daquela execução aprovada.

## Persistência e recipientes

Os identificadores de itens e componentes são os mesmos da edição Forge. O Stackpack lê a reserva de recuperação gravada em `ForgeData/PlayerPersisted` e preserva entradas cuja resolução ainda depende de mods ausentes. Faça uma cópia do mundo com o jogo fechado antes de trocar de carregador.

O despejo de uma mochila e a atualização do seu saldo usam a mesma transação. Recipientes filtrados podem aceitar só parte dos itens. Nessa situação, a mochila conserva o restante. Recipientes que redirecionam a inserção para outro slot ficam fora do despejo automático.

## Validação automatizada

O build local passou em 58 testes unitários e 66 GameTests no NeoForge. A suíte cobre as seis mochilas, as receitas, os limites por destino, cliques e movimentação por Shift, funis, golems de cobre, organização, transações e recuperação de dados legados. Os recursos em `assets/stackpack` têm os mesmos bytes da edição Forge 3.0.0.

## Compatibilidade

Os dois GameTests manuais dos Baús Arcanos exigem um artefato correspondente ao NeoForge. A edição pública de Minecraft 1.21.11 encontrada usa Forge 61.2.6. [Releases de Baús Arcanos](https://github.com/PetrickFaria/Baus-Arcanos/releases)
