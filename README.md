# Stackpack

Mod por Petrick Faria. Escolha a edição do Stackpack correspondente à sua versão do Minecraft e ao seu carregador.

| Minecraft | Carregador | Java | Stackpack | Branch |
| --- | --- | --- | --- | --- |
| 1.21.11 | NeoForge 21.11.48 | 21 | 4.x | [`port/neoforge-1.21.11`](https://github.com/PetrickFaria/Stackpack/tree/port/neoforge-1.21.11) |
| 1.21.11 | Forge 61.2.6 | 21 | 3.x | [`port/1.21.11`](https://github.com/PetrickFaria/Stackpack/tree/port/1.21.11) |
| 26.4.1 | Forge 68.0.1 | 25 | 2.x | [`port/26.4.1`](https://github.com/PetrickFaria/Stackpack/tree/port/26.4.1) |
| 1.19.2 | Forge 43.5.0 | 17 | 1.x | [`work`](https://github.com/PetrickFaria/Stackpack/tree/work) |

### Instalar e compilar a edição NeoForge 1.21.11

Use Minecraft Java 1.21.11, NeoForge 21.11.48 e Java 21. Instale `stackpack-4.0.7-mc1.21.11-neoforge.jar` na pasta `mods` do cliente e do servidor. Faça uma cópia de segurança do mundo com o jogo fechado antes de trocar de carregador.

A progressão de pilhas por slot é de 10 sem mochila, 25 com Couro, 50 com Cobre, 75 com Ferro, 100 com Ouro, 125 com Esmeralda, 150 com Diamante e 250 com Netherita. Recipientes externos continuam limitados a 50 por slot.

Com o JEI opcional 27.55.0.122, use Shift + clique esquerdo no modo de obtenção para colocar uma pilha no cursor, até o limite atual da mochila. Em multiplayer, atualize o Stackpack no cliente e no servidor para usar a integração. As permissões de obtenção continuam seguindo as regras do JEI.

Com Java 21, execute `./gradlew build runGameTestServer` na branch `port/neoforge-1.21.11`. O Gradle Wrapper usa a versão 9.2.1 e o JAR fica em `build/libs`. O workflow publica o artefato validado no mesmo commit da tag `v<versão>-mc1.21.11-neoforge`.

[Baixar o JAR NeoForge](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.7-mc1.21.11-neoforge/stackpack-4.0.7-mc1.21.11-neoforge.jar) · [Relatório da portabilidade](PORTABILIDADE-NEOFORGE-1.21.11.md) · [Versionamento da edição](AGENTS.md#versionamento-e-publicação)

### Instalar e compilar a edição Forge 1.21.11

Use Minecraft Java 1.21.11, Forge 61.2.6 e Java 21. Coloque `stackpack-3.0.0-mc1.21.11.jar` na pasta `mods` do cliente e do servidor. Faça uma cópia do mundo de Minecraft 1.19.2 com o jogo fechado antes de migrar. Mundos salvos no Minecraft 26.4.1 devem continuar nessa edição.

Na branch `port/1.21.11`, execute `./gradlew build runGameTestServer`. O Gradle Wrapper usa a versão 9.5.0. O JAR fica em `build/libs`. Para publicar, use o ID da execução aprovada no campo `publish_run_id` do workflow **Build and validate Stackpack** e a tag `v<versão>-mc1.21.11` no commit aprovado. O workflow publica o próprio artefato testado e o SHA-256. Consulte o [relatório de portabilidade](PORTABILIDADE-1.21.11.md) e o [procedimento de versionamento](AGENTS.md#versionamento-e-publicação).

### Instalar a edição 26.4.1

Use Minecraft Java 26.4.1, Forge 68.0.1 e Java 25. Coloque o JAR na pasta `mods` do cliente e, para multiplayer, também na do servidor. Para migrar um mundo de Minecraft 1.19.2 com Stackpack, faça uma cópia do mundo com o jogo fechado e abra a cópia diretamente com a versão 2.0.1. Se você já gravou o mundo com a versão 2.0.0, use uma cópia anterior à conversão para recuperar quantidades e itens que foram descartados naquela gravação.

[Baixar o JAR](https://github.com/PetrickFaria/Stackpack/releases/download/v2.0.1-mc26.4.1/stackpack-2.0.1-mc26.4.1.jar) · [Relatório de migração e compatibilidade](MIGRACAO-26.4.1.md)

### Compilar a edição 26.4.1

Use Java 25 com acesso aos repositórios oficiais e execute `./gradlew build runGameTestServer`. O Wrapper usa Gradle 9.7.1 e o build usa Forge 68.0.1. O JAR de produção esperado é `build/libs/stackpack-2.0.1-mc26.4.1.jar`. A publicação usa a tag `v2.0.1-mc26.4.1` e o artefato validado pelo workflow da branch `port/26.4.1`.

Nas próximas atualizações da edição 26.4.1, incremente `mod_version` uma vez por lançamento e crie a tag `v<versão>-mc26.4.1` no commit aprovado. Na branch `port/26.4.1`, dispare **Build and validate Stackpack** com o ID da execução aprovada no campo `publish_run_id`. O workflow confere o commit e publica seu artefato com o SHA-256. Consulte [AGENTS.md](AGENTS.md).

## Documentação histórica da edição 1.19.2

## Desenvolvimento

Execute na raiz do checkout com Java 17 e acesso aos repositórios do Forge, Gradle e Minecraft.

```sh
./gradlew test
./gradlew runGameTestServer
./gradlew build
```

O Gradle Wrapper fixa a versão 8.8 e verifica o SHA-256 da distribuição. O build configura o remapeamento do JAR para uso em produção. O servidor de GameTests verifica a integração com Minecraft e Forge, incluindo NBT comprimido, pacotes de itens, coleta no inventário, transferência para baús e inserção em funis.

## Versionamento e publicação

`mod_version` em `gradle.properties` é a fonte oficial da versão. O Gradle a usa no nome `stackpack-<versão>.jar`, em `Implementation-Version` no manifesto e no `mods.toml` empacotado. O Forge lê esse metadado para exibir a versão na lista de mods. O workflow confere os três valores e disponibiliza o JAR remapeado com o arquivo `.jar.sha256` em um artefato identificado pela versão e pelo commit.

Para publicar uma atualização, consulte as tags, as releases e os JARs anteriormente disponibilizados. Incremente a versão uma vez por atualização e registre o mesmo número em `CHANGELOG.md`. Tentativas de build e commits intermediários da mesma atualização usam esse mesmo número.

Após a aprovação do workflow no commit da atualização, baixe o JAR e o `.jar.sha256` gerados nessa execução e confira o checksum com `sha256sum --check` sobre o arquivo `.jar.sha256`. Envie uma tag inédita `v<versão>` que aponte para o commit aprovado. Execute **Build and validate Stackpack** manualmente na branch padrão e informe o ID da execução aprovada no campo `publish_run_id`. O workflow confere a tag e o checksum e cria a release com as notas do changelog, o JAR e o checksum. Preserve os downloads publicados anteriormente. O link direto segue o formato `https://github.com/PetrickFaria/Stackpack/releases/download/v<versão>/stackpack-<versão>.jar`.

Os JARs publicados ficam na página de [releases do Stackpack](https://github.com/PetrickFaria/Stackpack/releases).

## Estado da etapa 1

A base inclui limites de destino para o inventário do jogador e recipientes vanilla selecionados, transferência com Shift e suporte a contagens altas no formato de rede e no NBT. Para contagens acima de 127, o NBT grava a contagem exata em um campo adicional ao lado de `Count`. A leitura vanilla do campo legado recupera apenas 127 unidades nesses stacks. A remoção do Stackpack de mundos com contagens estendidas ainda exige um procedimento de normalização validado.

O build integrado foi executado localmente em Java 17 com Minecraft 1.19.2 e Forge 43.5.0. Os 43 testes unitários e os cinco GameTests passaram. Os GameTests verificaram NBT comprimido, codificação e decodificação de pacotes, coleta em stacks de 10, transferência de 150 itens por Shift para um baú e conservação de excedentes em funis. A validação de multiplayer, interfaces de cliente, migração e caminhos adicionais de automação permanece na etapa 6.

O workflow **Build and validate Stackpack** executa o build, os testes unitários e os GameTests nas branches `work` e `main`. Se a validação passar, o workflow armazena o JAR remapeado e seu SHA-256 como artefatos de validação.

O acesso ao Forge e ao manifesto do Minecraft foi restabelecido. A primeira compilação identificou o uso de uma API de asserção indisponível no Minecraft 1.19.2. Os GameTests passaram após o ajuste. A execução inicial do GitHub Actions segue na fila.

## Estado da etapa 2

As seis mochilas estão registradas com as capacidades e receitas de progressão aprovadas. Os aprimoramentos preservam o NBT, inclusive nomes personalizados e dados de itens. A Netherita usa a bancada de ferreiro do Minecraft 1.19.2 e tem resistência ao fogo. As receitas foram adicionadas ao livro com critérios de desbloqueio.

O build passou com 43 testes unitários e 11 GameTests, incluindo seis testes de receita e consumo de ingredientes. A etapa 3 acrescenta o slot de equipamento e a capacidade dinâmica.

## Estado da etapa 3

O inventário ganhou um slot exclusivo de equipamento e altera a capacidade do inventário principal, da barra de acesso rápido e da mão secundária conforme a mochila. O servidor controla a equipagem, armazena a mochila nos dados do jogador e envia atualizações ao usuário e aos jogadores que o seguem.

O build passou com 43 testes unitários e 14 GameTests. Os três novos casos exercitaram equipar e remover cada mochila, trocar entre capacidades, rejeitar armadura e salvar e restaurar o equipamento. Sessões reais com dois clientes e a apresentação visual seguem pendentes. A próxima etapa implementa a conservação de excedentes nas reduções de capacidade.

## Estado da etapa 4

A retirada e a troca de mochilas redistribuem excedentes no inventário e preservam o restante no NBT da mochila retirada. Ao reequipar, o servidor preenche o inventário e derruba somente o que não couber. A inserção em recipientes vanilla compatíveis transfere o que cabe e mantém o restante na mochila. O tooltip recebe somente o total armazenado para exibição.

O build passou com 43 testes unitários e 19 GameTests. Os cinco novos casos verificaram a retirada da mochila de Ouro com 225 sementes, a troca direta com inventário cheio, a subdivisão dos excedentes em entidades, a inserção simulada e efetiva por automação e a reserva do destino ao retirar com Shift. A próxima etapa completa a apresentação visual.

## Estado da etapa 5

As seis mochilas têm sprites RGBA de 64×64, texturas do modelo 3D e uma aba criativa em ordem de capacidade. A mochila equipada acompanha o torso em terceira pessoa. A aba **Inventário de Sobrevivência** do Criativo usa o inventário vanilla sincronizado com o servidor para permitir equipar e retirar a mochila sem sobrepor os slots.

O build passou com 43 testes unitários e 19 GameTests. No cliente real, foram verificadas as dez contagens solicitadas, a aba com as seis mochilas, a renderização da Netherita nas costas, a equipagem e retirada no Criativo e a preservação de contagens ao salvar e reabrir o mundo. A etapa 6 amplia a cobertura de compatibilidade e prepara a validação do JAR de produção.

## Compatibilidade e instalação

Use Minecraft Java Edition 1.19.2, Forge 43.5.0 e Java 17. Instale o JAR da release na pasta `mods` do cliente e do servidor em partidas multiplayer. O Stackpack não exige Curios ou outro mod auxiliar. Use os artefatos de validação do GitHub Actions em mundos de teste.

### Nitidez dos ícones das mochilas

Na versão 1.0.9, os seis PNGs voltaram à resolução original de 64×64 da versão 1.0.6. Os componentes RGB dos pixels com alfa zero foram zerados. Os testes verificam a transparência e a identidade dos pixels visíveis, incluindo os reflexos metálicos. O ícone cinza do slot vazio continua usando o mesmo recurso da versão 1.0.8.

O Minecraft 1.19.2 desenha cada item da interface em 16×16 unidades lógicas e usa amostragem por vizinho mais próximo. Na escala de interface 2, cada ícone ocupa 32×32 pixels físicos. Na escala 4, ocupa 64×64, quando a resolução da janela permite. A versão 1.0.6 também foi comparada com níveis de mipmap 0 e 4 e produziu a mesma fileira de ícones no baú.

### Limites de empilhamento em inventários externos

O máximo de 50 unidades para itens empilháveis é aplicado aos slots físicos convencionais nos menus, funis e adaptadores `InvWrapper` e `SidedInvWrapper` do Forge, além de inventários que usam a inserção padrão de `ItemStackHandler`. Isso inclui baús normais, de armadilha e do Ender, barris, caixas de shulker, funis, ejetores, liberadores, carrinhos com inventário e os três tipos de fornalha vanilla. No suporte de poções, ingredientes e combustível podem chegar a 50, e os slots de frascos continuam limitados a um. Filtros, slots bloqueados, limites estruturais menores e itens não empilháveis continuam com suas próprias restrições. A produção vanilla das fornalhas aguarda espaço na saída.

Inventários virtuais, comprimidos, com limites explícitos acima de 64 ou com inserção que redireciona slots exigem integração própria. Os caminhos de inserção convencionais não controlam máquinas de outros mods que gravam os resultados por métodos próprios. Esses métodos podem consumir insumos antes de gravar os itens e não oferecem uma forma genérica de devolver excedentes. O limite também depende da implementação quando um mod fornece um menu ou uma interface de automação totalmente próprios.

Nos baús, barris e demais recipientes gerais reconhecidos, a migração busca primeiro pilhas compatíveis e depois slots vazios. Se faltar espaço, o restante permanece no slot original, disponível para retirada. Em máquinas e outros inventários com funções distintas por slot, o excedente fica no próprio slot para evitar mover insumos, combustíveis ou produtos para posições inadequadas.

Na validação da versão 1.0.7, passaram 49 testes JUnit e 50 Forge GameTests. Uma execução separada com mods passou em 58 GameTests. Ela confirmou 50 pérolas do Ender nos baús de ferro, ouro, diamante e cristal do Iron Chests `14.2.7` e no baú de pinheiro do Quark `3.4-418`. Um tubo de itens do Pipez `1.2.16` transferiu uma pérola com NBT entre um barril e um baú, parando quando a pilha chegou a 50. No Sophisticated Storage `0.9.8.1573`, o baú de ferro e o barril de ouro passaram no teste de conservação do conteúdo da mochila diante do redirecionamento. O limite de 50 nesses dois recipientes está fora dessa validação.

### Despejo em recipientes de outros mods

O despejo emergencial funciona em baús e barris reconhecidos pela estrutura do Minecraft ou pelas tags `forge:chests`, `forge:barrels` e `stackpack:emergency_storage`. A última tag permite que um pacote de dados inclua outros blocos de armazenamento geral. O Stackpack examina somente recipientes que sinalizam uma alteração no servidor e usa o `ITEM_HANDLER` sem face para consultar e inserir itens. Recipientes convencionais que expõem `Container` também podem usar o adaptador do Forge.

O despejo limita os depósitos a 50 por pilha e segue os filtros e limites inferiores do destino. O Stackpack desconta da mochila a quantidade aceita na inserção efetiva e confirmada no slot. Se a simulação demonstrar que o inventário ignora o slot solicitado, o conteúdo fica na mochila. Integrações com inventários somente de leitura, expostos apenas por face ou que não sinalizam alterações podem ficar fora desse mecanismo. Redes virtuais e aprimoramentos que redirecionam ou descartam inserções estão fora da cobertura de compatibilidade.

No Forge 43.5.0, o despejo foi validado nos baús de ferro, ouro, diamante e cristal do Iron Chests `14.2.7` e no baú de pinheiro do Quark `3.4-418`. No baú de ferro e no barril de ouro do Sophisticated Storage `0.9.8.1573`, o inventário redireciona a inserção por slot. Nesses dois recipientes, a mochila entra normalmente e conserva o conteúdo emergencial.

### Organização de inventário

O botão **Organizar inventário** aparece próximo ao canto superior direito do inventário pessoal e dos recipientes compatíveis. Ele atua somente no armazenamento daquela interface. A ordem lexicográfica usa o ID completo, como `minecraft:dirt` e `stackpack:leather_backpack`, independentemente do idioma. As pilhas compatíveis são agrupadas e preenchidas da esquerda para a direita, de cima para baixo. Dados NBT e capacidades do Forge participam da comparação entre pilhas.

A organização pessoal abrange os 27 slots principais por padrão. As opções em `config/stackpack-client.toml` ficam sob `[inventorySorting]`:

- `showButton = true` exibe o botão do Stackpack.
- `includeHotbar = false` preserva as posições da barra de acesso rápido. Use `true` para incluir a barra após os 27 slots principais.

O servidor verifica o menu aberto, o acesso, o cursor e os slots antes de aplicar a nova disposição. Armadura, mão secundária, mochila equipada e slots especializados ou bloqueados ficam fora do plano. A organização conserva o conteúdo emergencial das mochilas. Os slots de máquinas seguem suas regras de inserção, combustível e saída.

O botão mede 9,75 × 9,75 unidades da GUI e fica centralizado dois pixels acima da borda do último slot da primeira linha. Quando um texto ou controle ocupa esse ponto, o botão procura a posição livre mais próxima, até 18 unidades para cima ou lateralmente ao longo do cabeçalho da grade. Ele fica oculto quando a tela é estreita com o livro de receitas aberto ou quando faltam espaço ou coordenadas válidas. Se o cabeçalho estiver todo ocupado, o botão procura espaço ao lado, acima da altura do primeiro slot. Com JEI 11.81.0.1103, essa busca também considera as áreas dos ingredientes e favoritos. Os controles próprios do IPN 1.10.20 e do Sophisticated Storage 0.9.8.1573 também entram nessa verificação.

O botão funciona sem outro organizador. Menus com uma grade de armazenamento reconhecida podem usá-lo, incluindo baús vanilla, duplos, com armadilha e do Ender, barris, caixas de Shulker, Iron Chests e baús compatíveis do Quark. Para Sophisticated Storage 0.9.8.1573 com Sophisticated Core 0.6.4.730, a integração preserva os slots reservados e as ampliações do mod. A detecção genérica exige uma grade física de pelo menos nove slots e um único armazenamento identificável. Slots virtuais, grupos ambíguos, slots de máquina e limites próprios de upgrades de empilhamento permanecem fora da organização. A integração de capacidade do Mekanism 10.3.9 aplica-se aos slots convencionais, respeitando seus filtros.


Com Inventory Profiles Next 1.10.20 para Forge 1.19.2, o Stackpack informa ao planejador de organização a capacidade dos slots selecionados. O mesmo ajuste atende o InvTweaks Emu for IPN 1.0.7 quando ele delega a organização ao IPN. A integração usa os botões e regras existentes e a movimentação continua pelos cliques validados do Minecraft.

A organização exige cursor vazio e preserva equipamento, armadura, mão secundária, bloqueios do IPN e filtros dos recipientes. Cada plano válido é enviado em um lote sem intervalo entre cliques, inclusive quando o IPN está configurado para espaçá-los. Isso impede a sobreposição de dois planos do mesmo cliente em cliques repetidos. A integração do IPN é opcional. Com essa versão, o botão nativo também preserva os bloqueios do inventário pessoal e aguarda a resposta do servidor antes de aceitar uma nova organização.

## Migração e remoção

Ao entrar no mundo, stacks legados do jogador acima da capacidade são redistribuídos. Quando o inventário estiver cheio, os excedentes ficam nos dados persistentes do jogador. O servidor tenta recuperá-los ao entrar, fechar um recipiente ou equipar uma mochila. Recipientes compatíveis são normalizados quando abertos. Se ainda estiverem cheios, o excedente fica na pilha de origem até que haja espaço.

A remoção do mod ainda precisa ser validada. Antes de uma tentativa em uma cópia do mundo, esvazie o armazenamento emergencial, recupere o saldo da migração e separe as pilhas que excedem o limite vanilla de cada item. Stacks acima de 127 usam um campo adicional que o Minecraft sem Stackpack não lê. As mochilas são itens registrados pelo mod e dependem dele para serem carregadas.

## Estado da etapa 6

O build com Java 17 passou com 43 testes unitários e 34 GameTests. Os novos casos cobrem clique esquerdo e direito, arraste, clique duplo, atalhos numéricos e mão secundária, limites de automação Forge, coleta de funil em ticks, persistência da migração, os dois estados de `keepInventory`, comércio com aldeão, ejetor, três máquinas de cocção e a transferência pela coleta de uma entidade de item entre jogadores de teste.

A validação realizada no cliente usou um mundo local com servidor integrado. Ainda faltam sessão dedicada com dois clientes, reconexão, troca de dimensão, combinações de animação com armaduras e ensaios de desempenho. Esses resultados não foram inferidos a partir dos testes unitários.
