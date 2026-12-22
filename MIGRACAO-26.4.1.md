# Migração do Stackpack para Minecraft 26.4.1

A migração parte da release 1.0.16 para Minecraft 1.19.2, commit `fb4fa06d6ed8d6da0f4fe1e180a31850ccd0d824`. A referência remota `work` apontava para esse mesmo commit no início. O desenvolvimento da edição 2.0.0 ocorre em `port/26.4.1`.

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
| Arquivos antigos | Equipamento, saco de excedentes, marcador `StackpackCount` e dados dentro de NBT legado. | Validar somente com cópias. A migração de mundos de 1.19.2 está pendente. Evite abrir mundos originais com a edição em desenvolvimento. |
| Testes | Seis classes JUnit e 12 classes de GameTests na origem, incluindo cenários condicionais a mods externos. | Portar os casos à API nova e manter os testes condicionais com dependências compatíveis. Validar também JAR de produção no cliente e servidor dedicado. |

## Dependências opcionais

A consulta inicial à API do Modrinth para Minecraft 26.4.1 e Forge encontrou Inventory Profiles Next `forge-26.4-2.3.9`, pendente de revisão dos pontos de integração e teste. A mesma consulta retornou lista vazia para Iron Chests, Sophisticated Storage, Sophisticated Backpacks, Mekanism, JEI, Quark e Pipez. A compilação mais recente consultada no repositório dos Baús Arcanos gerou um artefato para 1.19.2, assim como os metadados da branch principal. As integrações continuam opcionais.

## Progresso

- [x] Identificar release, commit, branch e ambientes oficiais.
- [x] Criar uma branch isolada e compilar o módulo de referência do MDK.
- [x] Auditar os subsistemas e a cobertura de regressão da origem.
- [x] Portar os limites e as transferências. Os GameTests cobrem disco, rede, pilhas até 150, Shift, cliques, automação e recipientes.
- [x] Portar equipamento, receitas e armazenamento. Os GameTests de ingredientes, componentes, morte, recuperação e despejo passaram.
- [ ] Validar a renderização e a organização no cliente. Os testes automatizados de organização passaram. As integrações com mods opcionais dependem de validação específica.
- [ ] Aprovar testes, validar mundos e clientes e publicar o JAR de produção.

Fontes oficiais: [manifesto do Minecraft](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json) · [MDK do Forge 68.0.1](https://maven.minecraftforge.net/net/minecraftforge/forge/26.4.1-68.0.1/forge-26.4.1-68.0.1-mdk.zip) · [build dos Baús Arcanos](https://github.com/PetrickFaria/Baus-Arcanos/actions/runs/51157574481)
