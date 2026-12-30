# Validação de armazenamento · Stackpack 4.0.5

Minecraft Java 1.21.11, NeoForge 21.11.48, Java 21. Base publicada `v4.0.4-mc1.21.11-neoforge`. Os ensaios com mods usaram o servidor dedicado e uma cópia do mundo de teste.

## Causa e correção

O limite da interface e dos funis já existia. O código interno da Fornalhas Tech calculava o espaço pelo limite herdado de `Container` e escrevia o resultado diretamente na lista da máquina. O caminho de inserção do Stackpack não era consultado. Com o Stackpack 4.0.4, uma saída iniciada com 49 barras terminou com 57 após assar oito minérios.

A implementação aplica 50 às capacidades de armazenamento padrão de `Container`, `ItemStackHandler` e `ItemStacksResourceHandler`. A operação transacional revalida a capacidade efetiva, inclusive se o mod sobrescrever o valor anunciado e delegar a inserção à implementação padrão. Restrições de item, de slot e de lado continuam valendo. O inventário do jogador conserva os limites de 10, 25, 50, 75, 100, 125 e 150, e o armazenamento emergencial das mochilas segue seu fluxo existente.

A fornalha verifica se o lote inteiro cabe antes de consumir um ingrediente. O Fabricador ligado a um armazenamento prepara os resultados e os recipientes devolvidos pela receita na mesma transação. Se algum deles ficar de fora, a transação volta ao estado inicial e o pulso pendente tenta novamente. O Fabricador sem estoque conectado conserva a ejeção no mundo.

A recuperação move apenas a quantidade efetivamente aceita e conserva os componentes. Uma saída antiga com 57 barras e um único slot preservou as 57. Ao habilitar uma segunda saída válida, a máquina separou a pilha em 50 e 7. As pilhas incompatíveis ou sem destino continuam disponíveis no slot original enquanto o armazenamento estiver cheio.

## Testes automatizados

`./gradlew --no-daemon --console=plain build runGameTestServer` aprovou **65 testes unitários e 74 GameTests**, com zero falhas, erros ou ignorados. Os testes cobrem clique, Shift, arraste, clique duplo, funis, transporte, armazenamento cheio, limites dos sete equipamentos, serialização, reversão transacional e conservação de pilhas antigas. Os cenários novos verificam também receitas com resultados múltiplos, múltiplos destinos e devolução de baldes no Fabricador.

Foram comparados 53 recursos de arte, receitas e avanços entre o JAR anterior e o JAR candidato. Todos tinham os mesmos bytes.

## Ensaios com os mods reais

| Mod e versão | Resultado no servidor |
| --- | --- |
| Fornalhas Tech 1.0.68 | Com 49 barras e três minérios, produziu uma barra e parou com dois minérios. Ao retirar uma barra, retomou e deixou um minério. Uma receita de três barras parou com dois espaços disponíveis e retomou com três, completando dois slots de saída em 50 cada. A saída antiga de 57 conservou a quantidade e foi redistribuída em 50 e 7 quando a melhoria habilitou uma segunda saída. |
| Baús Arcanos 2.2.6 | No carregamento, 65 e 40 barras foram reorganizadas em 50, 50 e 5. Um funil que levou duas barras a um slot com 49 deixou o baú com 50 e uma barra no slot seguinte. |
| KraftCity 1.2.48 | O conversor completou a saída até 50 esmeraldas e conservou os nove fragmentos restantes. Ao liberar espaço, retomou o processamento e manteve o progresso dos fragmentos acumulados. Uma estação industrial conservou os três ingredientes com apenas dois espaços para um lote de três. Ao liberar um terceiro espaço, consumiu um ingrediente e depositou o lote completo em dois slots. |
| TMU 1.21.11-neoforge-1.0.4 | Com um espaço, entregou e cobrou uma unidade ao solicitar dez. A repetição com a saída cheia entregou zero e não cobrou. Ao liberar três espaços, entregou e cobrou três. Ao carregar uma saída antiga de 75 unidades, redistribuiu em 50 e 25. |
| Minecraft e NeoForge | Uma fornalha vanilla com receita de três barras manteve os três ingredientes quando a saída tinha somente dois espaços. Com três espaços disponíveis, a saída chegou a 50 após consumir um ingrediente. Um baú carregado com pilhas de 110 e 47 foi reorganizado em 50, 50, 50 e 7. |

Fontes dos JARs testados. [Fornalhas Tech](https://github.com/PetrickFaria/fornalhas-tech/releases/tag/v1.0.68-mc1.21.11) · [Baús Arcanos](https://github.com/PetrickFaria/Baus-Arcanos/releases/tag/v2.2.6-neoforge-mc1.21.11) · [KraftCity](https://github.com/PetrickFaria/KraftCity/releases/tag/neoforge-1.21.11-v1.2.48) · [TMU](https://github.com/PetrickFaria/TMU/releases/tag/neoforge-v1.21.11-1.0.4)

## Limites de compatibilidade

O limite genérico se aplica aos caminhos de armazenamento e transferência descritos acima. Uma máquina que usa uma estrutura privada, altera uma pilha em memória e consome um ingrediente antes de conferir a capacidade precisa de um ponto de integração no produtor. Alterar globalmente `ItemStack.grow` ou descartar itens depois da produção poderia perder itens ou interferir no inventário do jogador. Os ensaios cobriram os caminhos descritos na tabela, com as versões indicadas.
