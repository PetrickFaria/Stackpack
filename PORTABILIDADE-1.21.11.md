# Stackpack para Minecraft 1.21.11

A branch `port/1.21.11` parte do Stackpack 2.0.1 para Minecraft 26.4.1, na tag `v2.0.1-mc26.4.1` e no commit `6db42a4ce6842b3dbd668cd6d2968079d104eb60`. A edição original continua na branch `work` e a edição 26.4.1 na branch `port/26.4.1`.

O alvo é Minecraft Java 1.21.11, Forge 61.2.6 e Java 21. O MDK oficial usa Gradle 9.5.0 e mapeamentos `official`. A distribuição do Wrapper tem SHA-256 fixado.

## Jogabilidade e recursos

Os 34 arquivos de recursos visuais dentro de `assets/stackpack` são idênticos aos da 2.0.1. O cliente renderizou os seis sprites e o modelo equipado. O ícone cinza e o organizador foram conferidos na interface com escalas 2 e 3. O Forge carrega o mesmo `pack.mcmeta` para os recursos de cliente e dados de servidor. O intervalo é válido nos dois codecs, e `mods.toml` limita o mod à versão 1.21.11.

Em um servidor dedicado aberto por dois clientes Forge, os dois jogadores usaram o mesmo baú ao mesmo tempo. O servidor registrou a transferência de 150 diamantes em três pilhas de 50 e de 10 esmeraldas, esvaziou os slots de origem e sincronizou o resultado nos clientes. A organização nativa pôs os itens em ordem por ID.

A execução local passou em 58 testes unitários e 65 Forge GameTests, incluindo os limites de 10, 25, 50, 64, 75, 100, 125, 127, 128 e 150, baús de cobre, transferência automatizada e proteção de itens legados contra duplicação. Os dois GameTests opcionais de Baús Arcanos dependem de um artefato compatível.

## Compatibilidade

- Baús Arcanos tem artefatos públicos para 1.19.2 e 26.4.1. A detecção estrutural e os testes de armazenamento local e Ender continuam disponíveis para validar uma futura edição Forge 1.21.11. [Baús Arcanos](https://github.com/PetrickFaria/Baus-Arcanos/releases)
- Inventory Profiles Next 2.2.5 e libIPN 6.6.3 foram publicados para o alvo. Os arquivos de Inventory Profiles Next distribuídos por Modrinth e CurseForge são idênticos e vieram sem `META-INF/mods.toml`. O Forge reconheceu libIPN e ignorou Inventory Profiles Next. Os pontos de integração foram adaptados às assinaturas da 2.2.5. O teste de organização via IPN depende de um artefato oficial que o Forge reconheça. [Modrinth](https://modrinth.com/mod/inventory-profiles-next/version/ByDLCI8L) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/inventory-profiles-next/files/7810572)
- A validação com Iron Chests, Sophisticated Storage, Sophisticated Backpacks, Mekanism, Inventory Tweaks, JEI, Quark e Pipez ficou pendente. A busca por artefatos públicos para a combinação exata de Minecraft 1.21.11 e Forge não encontrou versões executáveis para esses testes. O Stackpack funciona sem dependências de outros mods.

## Mundos de Minecraft 1.19.2

Faça uma cópia com o jogo fechado e migre a cópia. Mundos de Minecraft 26.4.1 devem continuar nessa edição.

Em um servidor dedicado Forge 61.2.6 com o JAR de produção, a cópia de teste manteve 150 blocos de terra e 127 papéis no inventário, 129 ferros no Ender, 128 pedras no baú e uma entidade com 145 carvões. A migração recuperou os 130 pedregulhos pendentes do jogador e preservou os conteúdos emergenciais das mochilas (128 ouros, 149 esmeraldas, 140 pérolas do Ender e uma espada com nome, encantamento e desgaste). Os valores foram conferidos pelos dados do servidor e no NBT salvo em disco.

Uma segunda cópia passou por `--forceUpgrade`. A conferência dos arquivos de região confirmou 128 pedras e 149 esmeraldas no conteúdo da mochila do baú e a entidade com 145 carvões. A verificação SHA-256 dos arquivos do mundo de origem confirmou sua integridade.

O Forge sinalizou atributos removidos do Minecraft 1.19.2 durante o carregamento da cópia. A verificação do Stackpack abrange os itens, seus componentes e os inventários de teste. Mundos com dados de outros mods dependem das migrações oferecidas por esses mods.

[MDK oficial do Forge](https://maven.minecraftforge.net/net/minecraftforge/forge/1.21.11-61.2.6/forge-1.21.11-61.2.6-mdk.zip)
