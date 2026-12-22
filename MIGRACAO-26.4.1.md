# Migração do Stackpack para Minecraft 26.4.1

A edição 2.0.0 em `port/26.4.1` parte da release 1.0.16 para Minecraft 1.19.2, commit `fb4fa06d6ed8d6da0f4fe1e180a31850ccd0d824`. Esse é também o commit da branch remota `work`. A configuração inicial da migração foi registrada no commit `8621e7cd1659904ea29a6fd73eb12f7bec8f3c8a`.

## Ambiente oficial confirmado

- O manifesto oficial da Mojang identifica Minecraft Java Edition 26.4.1 como release, com Java 25. O servidor e o cliente oficiais não exigem remapeamento de nomes.
- O MDK oficial do Forge 68.0.1 compilou com Temurin 25, Gradle 9.7.1 e ForgeGradle 7.0.42. O SHA-256 do Gradle Wrapper e o SHA-1 do ZIP do MDK foram conferidos contra as distribuições oficiais.
- No Cloud, o processo filho Minecraft Mavenizer precisou receber o proxy da sessão. O Mavenizer usa Java 8 num passo interno e recebeu uma instalação Temurin 8 verificada após detectar um arquivo truncado na provisão automática. O Stackpack tem Java 25 como toolchain de compilação e execução.
- O MDK passou em `build`. O Stackpack também compilou e passou nos 58 testes unitários e 61 GameTests locais com Forge 68.0.1. Os dois GameTests para Baús Arcanos aguardam uma versão do mod para o novo ambiente.

## Inventário de funcionalidades e verificações

| Área | Implementação de 1.19.2 a preservar | Verificação para a edição 2 |
| --- | --- | --- |
| Limites de destino | `StackLimits`, `HandlerSlotLimits`, Mixins de inventário, contêiner e slot. Capacidades 10/25/50/75/100/125/150, recipientes 50 e itens não empilháveis 1. | Limites nos slots físicos e exceções legítimas. |
| Transferências | `PlayerInventoryMixin`, `ContainerInteractionMixin`, `QuickMoveMixin`, `CreativeSlotValidationMixin`, funis, máquinas, itens no chão e adaptadores Forge. | Cliques, atalhos, automação, excedentes e conservação em destino cheio. |
| Contagens | `ItemStackCountMixin`, `ItemPacketCountMixin` e `StackCount`. | Codecs 26.4.1, inclusive disco, rede, sincronização, contagem 127, 128 e 150. |
| Mochilas e receitas | `Backpacks`, `BackpackItem`, `BackpackUpgradeRecipe`, seis itens e receitas, avanços e aba Criativa. | Registro, progressão, preservação de componentes e Netherita com uma barra e sem molde extra. |
| Equipamento | `BackpackWearer`, `BackpackEquipment`, `BackpackSlot`, Mixins de menu e jogador, `BackpackPlayerEvents` e `BackpackNetwork`. | Slot exclusivo nas telas, equipagem, persistência, morte, respawn, troca de dimensão, reconexão e keepInventory. |
| Armazenamento | `EmergencyStorage`, `ForgeStorageBackpackEvents`, Mixins de gravação no contêiner, inserção e mudanças em entidades de bloco. | Recuperação, redistribuição, troca direta, despejo, resto na mochila, metadados e conservação de itens. |
| Cliente | `BackpackRenderLayer`, `StackpackClientEvents`, `InventoryScreenMixin`, `CreativeEquipmentScreen`, 6 sprites, 6 texturas das costas, geometria e ícone cinza. | Identidade dos PNGs, transparência, modelo com armadura, terceira pessoa, multiplayer e escalas da GUI. |
| Organizador | `SortButtonEvents`, `SortButtonBounds`, `SortConfig`, `SortSlots`, `StorageSortAccess`, `InventoryOrdering` e `SortNetwork`. | Moldura 10 × 10, ícone original, posição, clique, ordem por ID, pilhas, hotbar, proteção de slots e concorrência. |
| Terceiros | Adaptadores e verificações via `CompatibilityMixins`, `ArcaneSortCompatibility`, `InventoryProfilesSort`, Mixins específicos e detecção das sobreposições do JEI. | Verificar cada assinatura contra uma versão Forge do alvo. O fallback do organizador depende de uma grade física e um armazenamento reconhecível. |
| Arquivos antigos | Equipamento, saco de excedentes, marcador `StackpackCount` e dados dentro de NBT legado. | Conversão adicionada na edição 2.0.1. |
| Testes | Seis classes JUnit e 12 classes de GameTests na origem, incluindo cenários condicionais a mods externos. | Portar os casos à API nova e manter os testes condicionais com dependências compatíveis. Validar também JAR de produção no cliente e servidor dedicado. |

## Dependências opcionais

A consulta à API do Modrinth para Minecraft 26.4.1 e Forge encontrou Inventory Profiles Next 2.3.9 e libIPN 6.10.0. A inicialização falhou em `LibIPNClientInit.run` quando a biblioteca procurou o campo `MinecraftForge.EVENT_BUS`, que está ausente no Forge 68.0.1. O teste de compatibilidade com esse par ficou bloqueado na inicialização.

A consulta retornou lista vazia para Iron Chests, Sophisticated Storage, Sophisticated Backpacks, Mekanism, JEI, Quark e Pipez. A compilação mais recente consultada dos Baús Arcanos gerou um artefato para Minecraft 1.19.2. A estratégia legada permanece como referência para a revisão dos futuros menus, assinaturas, áreas de tela e inventários expostos ao Forge. As integrações são opcionais. Dois GameTests de Baús Arcanos estão marcados para execução manual quando houver um JAR compatível.

## Validação da edição 2.0.0

| Verificação | Resultado |
| --- | --- |
| JUnit e Forge GameTests | 58 testes unitários e 61 GameTests aprovados localmente e no GitHub Actions, zero falhas nessas baterias. |
| Inicialização de produção | O mesmo JAR do workflow inicializou um cliente gráfico e um servidor dedicado Forge 68.0.1 com Java 25. Dois clientes entraram no mesmo mundo de teste. |
| Renderização | Os 20 arquivos de texturas e os seis arquivos de modelos empacotados são idênticos aos do JAR 1.0.16. No cliente foram conferidos o ícone cinza, sprites no inventário, o modelo da mochila equipada em terceira pessoa e o botão de organização do baú. |
| Transferências e organização | Shift + clique moveu 150 terras para um baú em três pilhas de 50. O botão reorganizou maçãs, terra e papel por ID sem alterar as quantidades. Os testes integrados incluem destino cheio, automação, filtros, outros recipientes vanilla e ações de dois jogadores. |
| Armazenamento emergencial | Após retirar a mochila de Netherita com inventário cheio, sobraram 10 terras no inventário e 140 na mochila. As 140 persistiram na reconexão e foram depositadas no baú em pilhas de 50, 50 e 40. A leitura do servidor confirmou 290 terras no baú após as duas operações e uma mochila sem conteúdo emergencial após o despejo. |
| Persistência e metadados | Os testes exercitam os codecs de disco e rede, as contagens acima de 127, os componentes dos itens, o equipamento e a conservação de dados após salvar e carregar. O workflow verifica Minecraft 26.4.1, Forge 68.0.1 e versão 2.0.0 no manifesto, em `mods.toml` e no nome do JAR. |

A primeira execução aprovada da porta inclui os relatórios JUnit e GameTest no artefato `validation-reports`. [GitHub Actions](https://github.com/PetrickFaria/Stackpack/actions/runs/51180240426)

## Mundos de Minecraft 1.19.2

### Como migrar com a edição 2.0.1

1. Feche o jogo ou pare o servidor 1.19.2 e guarde uma cópia integral da pasta do mundo.
2. Com Minecraft 26.4.1, Forge 68.0.1 e Stackpack 2.0.1 instalados, abra uma cópia desse mundo. Em multiplayer, use o JAR 2.0.1 no cliente e no servidor.
3. Confira o inventário, a mochila equipada e os baús antes de adotar a cópia como seu mundo principal. O Stackpack recupera o excedente pendente quando houver espaço. Os limites de pilha continuam valendo após a conversão.

Se a cópia já foi gravada com o Stackpack 2.0.0, volte ao backup do 1.19.2 para recuperar pilhas truncadas ou conteúdo emergencial descartado naquela gravação. A versão 2.0.1 ainda converte cargas que permaneceram no campo legado `minecraft:custom_data`. Quando um item da carga depende de um mod ausente, a mochila preserva a lista antiga para tentar de novo quando os itens voltarem a ser reconhecidos.

A conversão usa o DataFixer do Minecraft para nomes personalizados, encantamentos, durabilidade e metadados dos itens. O Stackpack restaura a contagem exata durante a conversão de itens do jogo e usa o mesmo DataFixer para os itens que a versão 1.19.2 guardava em campos próprios, incluindo mochila equipada, conteúdo emergencial e excedentes pendentes do Forge.

Os GameTests da 2.0.1 exercitam a leitura dos dados de jogador de 1.19.2, a redistribuição no baú do Ender, a conversão de uma mochila salva como entidade, o tratamento de itens de mods ausentes e a recuperação única dos excedentes do Forge. O relatório XML fica no artefato `validation-reports` da execução vinculada na release.

## Progresso

- [x] Identificar release, commit, branch e ambientes oficiais.
- [x] Criar uma branch isolada e compilar o módulo de referência do MDK.
- [x] Auditar os subsistemas e a cobertura de regressão da origem.
- [x] Portar os limites e as transferências. Os GameTests cobrem disco, rede, pilhas até 150, Shift, cliques, automação e recipientes.
- [x] Portar equipamento, receitas e armazenamento. Os GameTests de ingredientes, componentes, morte, recuperação e despejo passaram.
- [x] Validar renderização, organização e transferências do JAR de produção no cliente e no servidor dedicado. Integrações com mods opcionais ficam pendentes até haver versões utilizáveis.
- [x] Avaliar uma cópia de mundo 1.19.2 e documentar a necessidade de mundos novos para a edição 2.0.0.
- [x] Validar build, metadados e SHA-256 no workflow de produção. A release da porta usa a série de tags `v2.x.y-mc26.4.1`.

[Manifesto oficial do Minecraft](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json) · [MDK oficial do Forge 68.0.1](https://maven.minecraftforge.net/net/minecraftforge/forge/26.4.1-68.0.1/forge-26.4.1-68.0.1-mdk.zip) · [Build dos Baús Arcanos](https://github.com/PetrickFaria/Baus-Arcanos/actions/runs/51157574481)
