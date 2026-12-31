# Changelog

## 4.0.7

- A Mochila de Cobre entra entre Couro e Ferro. O aprimoramento usa quatro lingotes de cobre e quatro couros e conserva os dados da mochila.
- O inventário suporta 10, 25, 50, 75, 100, 125, 150 ou 250 itens por slot conforme a mochila equipada. O JEI usa o mesmo limite ao colocar itens no cursor. Recipientes externos mantêm o limite de 50.
- Os modelos equipados seguem os sprites aprovados da 4.0.6, com abas, fechos e cantoneiras nos materiais de cada mochila. Os seis sprites existentes foram preservados byte por byte.
- [Captura no inventário do Minecraft](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.7-mc1.21.11-neoforge/stackpack-4.0.7-inventario.png) · [Relatório dos testes](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.7-mc1.21.11-neoforge/stackpack-4.0.7-testes.md)

## 4.0.6

- Os seis sprites de mochila foram substituídos pelos PNGs aprovados de 64 × 64. O modelo de item e o atlas das interfaces usam cópias idênticas aos arquivos fornecidos.
- [Captura no inventário do Minecraft](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.6-mc1.21.11-neoforge/stackpack-4.0.6-inventario.png)

## 4.0.5

- A produção respeita a capacidade de 50 itens por slot nas fornalhas, na Fornalhas Tech e nos armazenamentos que usam as APIs comuns de inventário. Os limites menores de slots especializados continuam valendo.
- O Fabricador conectado a um estoque aguarda espaço para o lote inteiro, incluindo os recipientes devolvidos pela receita. Ele retoma o pulso pendente quando consegue guardar todos os resultados.
- As pilhas antigas são redistribuídas entre slots compatíveis quando há espaço. Recipientes lotados conservam o restante no slot original e bloqueiam novas inserções nesse slot.
- [Relatório de validação e compatibilidade](https://github.com/PetrickFaria/Stackpack/blob/v4.0.5-mc1.21.11-neoforge/VALIDACAO-ARMAZENAMENTO-4.0.5.md)

## 4.0.4

- As seis mochilas têm mais contraste nos detalhes do inventário, da hotbar, dos baús e do JEI. O ajuste usa apenas tons da própria paleta de cada mochila e conserva a silhueta, as bordas transparentes e os reflexos claros.
- Os sprites de 64 × 64, os modelos e as texturas originais seguem disponíveis para os outros contextos. Pacotes de recursos que substituem o PNG ou o modelo do item continuam a prevalecer.
- [Comparativo com o Jetpack no Minecraft](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.4-mc1.21.11-neoforge/comparativo-jetpack.png) · [Relatório de validação](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.4-mc1.21.11-neoforge/relatorio-jetpack.md)

## 4.0.3

- O inventário, a hotbar, os baús, o JEI e o cursor desenham os seis sprites de mochila diretamente do atlas da interface. Os PNGs aprovados de 64 × 64 permanecem idênticos aos da versão 4.0.2.
- O desenho ocupa os mesmos 16 × 16 pontos da GUI. Pacotes que substituem os modelos e itens com brilho de encantamento seguem o renderizador de itens do Minecraft.
- [Comparativo no Minecraft](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.3-mc1.21.11-neoforge/comparativo-renderizacao.png) · [Relatório de validação](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.3-mc1.21.11-neoforge/relatorio-renderizacao.md)

## 4.0.2

- Shift + clique esquerdo no JEI 27.55.0.122 coloca a pilha no cursor, até o limite da mochila equipada. O jogador escolhe o slot de destino e pode completar uma pilha compatível no cursor.
- O Shift + clique preserva itens que já estão no cursor. O clique direito continua usando a ação de uma unidade do JEI.
- Contornos, dobras e costuras dos seis sprites de mochila refinados. A silhueta, as cores dos materiais, os reflexos claros e a transparência foram preservados.
- [Comparativo dos seis sprites](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.2-mc1.21.11-neoforge/comparativo-sprites.png) · [Relatório dos testes](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.2-mc1.21.11-neoforge/relatorio-testes.md)

## 4.0.1

- Shift + clique esquerdo na lista de itens do JEI 27.55.0.122 usa o limite da mochila equipada, de 10 a 150, e dá apenas a quantidade que cabe no inventário.
- O servidor calcula a quantidade e aplica as permissões do JEI. Quando só o cliente tem JEI, a obtenção continua restrita ao Criativo.
- Itens não empilháveis continuam limitados a uma unidade. Os cliques comuns do JEI mantêm o comportamento original.

## 4.0.0

- Edição independente para Minecraft Java 1.21.11, NeoForge 21.11.48 e Java 21. Instale `stackpack-4.0.0-mc1.21.11-neoforge.jar` no cliente e no servidor.
- Portados o limite de 10 a 150 itens por mochila, o limite de 50 em recipientes convencionais, as receitas, o slot de equipamento e a organização por ID.
- A inserção automatizada e o despejo emergencial usam as transações do NeoForge. A edição também importa excedentes pendentes do Stackpack gravados nos dados do jogador pelo Forge.
- Os sprites, modelos, texturas, interfaces e traduções da edição 3.0.0 foram preservados.
- Baús Arcanos para Minecraft 1.21.11 está disponível para Forge. A validação com esse mod depende de uma edição NeoForge compatível. [Relatório de portabilidade](https://github.com/PetrickFaria/Stackpack/blob/v4.0.0-mc1.21.11-neoforge/PORTABILIDADE-NEOFORGE-1.21.11.md).

## 3.0.0

- Edição independente para Minecraft Java 1.21.11, Forge 61.2.6 e Java 21. Instale `stackpack-3.0.0-mc1.21.11.jar` no cliente e no servidor.
- Portados os limites de 10 a 150 por mochila e 50 nos recipientes convencionais, as seis receitas e aprimoramentos, o slot exclusivo, a organização por ID e a recuperação e o despejo dos itens emergenciais.
- O golem de cobre respeita o espaço disponível no baú e conserva na mão os itens que não couberem.
- Preservados os sprites, o ícone cinza, as texturas e o modelo das mochilas equipadas. A interface foi adaptada às APIs de renderização da versão 1.21.11.
- Cópias criativas também removem listas emergenciais legadas que ficaram aguardando o mod responsável por algum item. Os dados permanecem disponíveis na mochila original.
- Use uma cópia para migrar mundos de Minecraft 1.19.2. Consulte o [relatório de portabilidade](https://github.com/PetrickFaria/Stackpack/blob/port/1.21.11/PORTABILIDADE-1.21.11.md).

## 2.0.1

- A migração direta de Minecraft 1.19.2 para 26.4.1 preserva as contagens legadas de 128 a 150, inclusive quando o Minecraft otimiza as regiões antes de abrir o mundo.
- O conteúdo emergencial das mochilas comuns e equipadas passa para os componentes atuais. O excedente legado salvo nos dados do jogador volta ao inventário conforme houver espaço. A lista original de uma mochila fica preservada quando um item exige um mod ausente.
- **Migre a partir de uma cópia do mundo 1.19.2.** Se o Stackpack 2.0.0 já salvou o mundo, restaure uma cópia anterior à conversão para recuperar dados que foram descartados. [Relatório de migração](https://github.com/PetrickFaria/Stackpack/blob/v2.0.1-mc26.4.1/MIGRACAO-26.4.1.md#mundos-de-minecraft-1192)

## 2.0.0

- Edição independente para Minecraft Java 26.4.1, Forge 68.0.1 e Java 25. Instale `stackpack-2.0.0-mc26.4.1.jar` na pasta `mods` do cliente e em cada servidor da partida.
- Mantidos os limites por mochila, as seis receitas e seus aprimoramentos, o slot exclusivo, o armazenamento emergencial e o organizador por ID. O formato de persistência desta edição guarda pilhas até 150 e usa componentes do Minecraft para o conteúdo emergencial.
- Sprites, ícone cinza, modelos e texturas preservados. Os testes incluíram o cliente conectado a um servidor dedicado, com transferência de 150 itens por Shift + clique e despejo de 140 itens após reconexão.
- **Use um mundo novo.** A conversão de mundos 1.19.2 pode truncar pilhas e perder acesso a itens emergenciais. As integrações com mods opcionais continuam pendentes para esta edição. [Relatório de validação e compatibilidade](https://github.com/PetrickFaria/Stackpack/blob/port/26.4.1/MIGRACAO-26.4.1.md)

## 1.0.16

- Alinhado o interior dos slots de armazenamento e do inventário nas telas dos Baús Arcanos reconhecidas.
- O botão de organização tem uma moldura quadrada completa de 10 × 10 unidades da GUI com o ícone original.

## 1.0.15

- A organização dos Baús Arcanos é ativada pela estrutura do mod. Atualizações de versão e de recursos visuais que preservam o armazenamento continuam compatíveis, incluindo Baús Arcanos 1.0.6 e 1.0.12.

## 1.0.14

- O botão de organização funciona nos oito tipos de Baús Arcanos 1.0.6 e ordena todo o armazenamento por ID, inclusive os itens fora da área visível.
- Nos baús do Ender arcanos, a organização aplica-se ao canal selecionado do jogador e respeita o limite de 50 unidades por pilha.

## 1.0.13

- Corrigido o fechamento do Minecraft ao abrir interfaces de inventário em instalações sem o Sophisticated Storage ou com combinações diferentes de mods opcionais. O botão usa interfaces de acesso independentes das Mixins para detectar os rótulos e os controles da tela.
- Os controles do Sophisticated Core compatível são reconhecidos quando ele está instalado com o Sophisticated Backpacks. A organização continua disponível no inventário pessoal e em recipientes compatíveis.

## 1.0.12

- Botão de organização reduzido de 13 × 13 para 9,75 × 9,75 unidades da GUI, com a mesma área clicável e alinhamento ao último slot da primeira linha.
- A grade é localizada a partir dos slots da tela e pode aparecer após a montagem do menu. A organização reconhece subclasses de slots físicos que preservam o acesso convencional ao inventário.
- Removidos 67 pixels de fundo que ainda apareciam opacos nos sprites de 64 × 64. Os modelos 3D, o ícone do slot vazio e as cores dos pixels restantes foram preservados.

## 1.0.11

- Shift + clique usa a capacidade do destino, inclusive em menus compatíveis do Sophisticated Storage e nos slots convencionais do Mekanism. Excedentes ficam disponíveis no inventário de origem quando o destino está cheio.
- Novo botão de organização no inventário pessoal e em recipientes compatíveis. O servidor combina pilhas compatíveis e ordena os itens pelo ID completo, respeitando a capacidade, os filtros e os slots protegidos.
- Configurações de cliente para ocultar o botão e incluir a hotbar na organização pessoal.

## 1.0.10

- Integração opcional com Inventory Profiles Next 1.10.20 no Forge 1.19.2, incluindo o InvTweaks Emu for IPN 1.0.7. A organização usa os limites do destino e protege o equipamento, a mão secundária e os slots bloqueados.

## 1.0.9

- Restaurados os seis sprites de 64×64 da versão 1.0.6. O fundo e os vazados têm alfa e RGB zerados, com preservação de todos os pixels visíveis.

## 1.0.8

- O slot vazio exibe o sprite da Mochila de Couro em tons de cinza, com a mesma silhueta, os mesmos detalhes e o mesmo canal alfa do original.
- Revalidada a transparência dos seis sprites de 128×128. Os PNGs e os detalhes claros da arte foram preservados.

## 1.0.7

- Slots físicos convencionais usam o máximo de 50 itens pelo menu, pelos funis e pelas implementações de inventário padrão do Forge. Restrições de slots especializados e as capacidades das mochilas continuam valendo.
- Recipientes reconhecidos redistribuem pilhas antigas acima de 50 quando há espaço e deixam o saldo na origem.
- Os seis sprites passaram de 64×64 a 128×128 por vizinho mais próximo. Pixels transparentes tiveram o RGB zerado antes da ampliação. Um teste verifica os quatro pixels de cada bloco e a identidade da arte aprovada.

## 1.0.6

- Diagnóstico da nitidez no inventário com os seis sprites de 64×64. A escala da interface determina quantos pixels físicos o Minecraft dedica a cada ícone. A arte e a renderização permanecem iguais às da versão 1.0.5.

## 1.0.5

- Removidos pontos opacos de fundo nas bordas e nos vazados dos seis sprites, com preservação dos demais pixels.
- O despejo emergencial agora usa os inventários do Forge em baús e barris compatíveis. Pilhas existentes têm prioridade, cada depósito respeita o limite de 50 e as restrições do recipiente, e o saldo fica na mochila.

## 1.0.4

- Modelos 3D das seis mochilas equipadas alinhados aos sprites dos itens, com aba em camadas, bolsos laterais, fivela quadrada, alça superior vazada e acabamentos por material.

## 1.0.3

- Substituídos os sprites de Ferro, Ouro, Esmeralda e Netherita pelos quatro PNGs originais de 64×64 fornecidos para esta atualização.

## 1.0.2

- Substituídos os sprites de Couro, Ferro, Ouro, Esmeralda, Diamante e Netherita pelos seis PNGs originais de 64×64 fornecidos para esta atualização.
- Atualizado o ícone cinza do slot vazio com a silhueta da nova Mochila de Couro.

## 1.0.1

- Fonte única de versão para o nome do JAR, os metadados do Forge, o manifesto e o artefato do GitHub Actions. O workflow verifica esses valores antes de gerar o SHA-256.
- Primeira release no GitHub, com os refinamentos de despejo, sprites, modelos 3D e slot lateral já presentes no último JAR de validação.

## 1.0.0 (builds de validação)

- Limites de 10 itens no inventário inicial, de 50 em recipientes compatíveis e de até 150 com uma mochila equipada.
- Seis mochilas com receitas de fabricação e aprimoramento que mantêm o nome e os itens armazenados. A etapa de Netherita usa a bancada de ferreiro do Minecraft 1.19.2.
- Slot de equipamento, sincronização de capacidade e armazenamento emergencial com redistribuição para o inventário ou recipientes.
- Contagens acima de 127 em NBT e pacotes de itens, migrando inventários de jogadores sem descartar excedentes.
- Sprites e modelos 3D, aba criativa, tooltips e traduções para português do Brasil e inglês.
- Validação automatizada com JUnit e Forge GameTests. O GitHub Actions gera o JAR remapeado de validação e seu SHA-256.

### Refinamentos

- O despejo prioriza pilhas compatíveis nas duas metades de um baú duplo e conserva o saldo no NBT da mochila quando o recipiente está cheio ou rejeita um item.
- Sprites de 64×64 com novos sombreados e costuras sobre a silhueta original. As texturas do modelo acompanham os materiais dos sprites e a geometria refinada mantém espaço para as armaduras.
- O slot de equipamento tem um painel lateral no inventário e um ícone cinza visível quando vazio. A posição se ajusta ao espaço disponível e ao livro de receitas.
