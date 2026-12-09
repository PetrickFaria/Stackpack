# Stackpack

Mod em desenvolvimento para Minecraft Java Edition 1.19.2, Forge 43.5.0 e Java 17, por Petrick Faria.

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

Os seis PNGs têm 64×64 pixels. O Minecraft 1.19.2 desenha cada item da interface em 16×16 unidades lógicas e usa amostragem por vizinho mais próximo. Na escala de interface 2, cada ícone ocupa uma área de 32×32 pixels físicos. Pontos finos de costura e reflexos podem sumir porque a imagem precisa ser reduzida. A escala 4, quando disponível na resolução da janela ou em tela cheia, oferece uma área de 64×64 pixels por ícone. Ela também aumenta o restante da interface.

No teste com Forge 43.5.0, a fileira do baú com as seis mochilas e três itens vanilla foi idêntica pixel a pixel com níveis de mipmap 0 e 4 na mesma escala. Os PNGs, o canal alfa e os modelos de item da versão 1.0.5 foram preservados.

### Despejo em recipientes de outros mods

O despejo emergencial funciona em baús e barris reconhecidos pela estrutura do Minecraft ou pelas tags `forge:chests`, `forge:barrels` e `stackpack:emergency_storage`. A última tag permite que um pacote de dados inclua outros blocos de armazenamento geral. O Stackpack examina somente recipientes que sinalizam uma alteração no servidor e usa o `ITEM_HANDLER` sem face para consultar e inserir itens. Recipientes convencionais que expõem `Container` também podem usar o adaptador do Forge.

O despejo limita os depósitos a 50 por pilha e segue os filtros e limites inferiores do destino. O Stackpack desconta da mochila a quantidade aceita na inserção efetiva e confirmada no slot. Se a simulação demonstrar que o inventário ignora o slot solicitado, o conteúdo fica na mochila. Integrações com inventários somente de leitura, expostos apenas por face ou que não sinalizam alterações podem ficar fora desse mecanismo. Redes virtuais e aprimoramentos que redirecionam ou descartam inserções estão fora da cobertura de compatibilidade.

No Forge 43.5.0, o despejo foi validado nos baús de ferro, ouro, diamante e cristal do Iron Chests `14.2.7` e no baú de pinheiro do Quark `3.4-418`. No baú de ferro e no barril de ouro do Sophisticated Storage `0.9.8.1573`, o inventário redireciona a inserção por slot. Nesses dois recipientes, a mochila entra normalmente e conserva o conteúdo emergencial.

## Migração e remoção

Ao entrar no mundo, stacks legados do jogador acima da capacidade são redistribuídos. Quando o inventário estiver cheio, os excedentes ficam nos dados persistentes do jogador. O servidor tenta recuperá-los ao entrar, fechar um recipiente ou equipar uma mochila. Recipientes compatíveis são normalizados quando abertos. Se ainda estiverem cheios, o excedente fica na pilha de origem até que haja espaço.

A remoção do mod ainda precisa ser validada. Antes de uma tentativa em uma cópia do mundo, esvazie o armazenamento emergencial, recupere o saldo da migração e separe as pilhas que excedem o limite vanilla de cada item. Stacks acima de 127 usam um campo adicional que o Minecraft sem Stackpack não lê. As mochilas são itens registrados pelo mod e dependem dele para serem carregadas.

## Estado da etapa 6

O build com Java 17 passou com 43 testes unitários e 34 GameTests. Os novos casos cobrem clique esquerdo e direito, arraste, clique duplo, atalhos numéricos e mão secundária, limites de automação Forge, coleta de funil em ticks, persistência da migração, os dois estados de `keepInventory`, comércio com aldeão, ejetor, três máquinas de cocção e a transferência pela coleta de uma entidade de item entre jogadores de teste.

A validação realizada no cliente usou um mundo local com servidor integrado. Ainda faltam sessão dedicada com dois clientes, reconexão, troca de dimensão, combinações de animação com armaduras e ensaios de desempenho. Esses resultados não foram inferidos a partir dos testes unitários.
