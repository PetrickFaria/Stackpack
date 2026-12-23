# Stackpack 4.0.2 — Relatório de validação

Minecraft Java 1.21.11, NeoForge 21.11.48, Java 21 e JEI 27.55.0.122, com MezzConfig 0.7.6. Base de comparação Stackpack 4.0.1. O JAR usado na validação corresponde byte a byte ao artefato aprovado no GitHub Actions.

## JEI

| Mochila | Unidades no cursor | Servidor dedicado com JEI |
| --- | ---: | --- |
| Sem mochila | 10 | Aprovado |
| Couro | 25 | Aprovado |
| Ferro | 50 | Aprovado |
| Ouro | 75 | Aprovado |
| Esmeralda | 100 | Aprovado |
| Diamante | 125 | Aprovado |
| Netherita | 150 | Aprovado |

- A troca de mochila com a lista aberta aplicou a capacidade atual. Os itens ficaram no cursor até serem depositados em um slot escolhido.
- A partir de 150 itens, o depósito manual colocou 50 no baú e deixou 100 no cursor. Novo Shift + clique no mesmo ingrediente completou o cursor até 150. O depósito no slot escolhido do jogador manteve a quantidade inteira.
- O clique direito em uma mochila no JEI colocou uma unidade no cursor. O Shift + clique em outro ingrediente preservou a mochila já carregada.
- Ao retirar a permissão de operador em Sobrevivência, o servidor recusou a solicitação e o JEI exibiu sua mensagem de permissão.
- Os GameTests cobriram as sete capacidades, a retirada da mochila, o pacote do cursor acima de 127, as restrições de um item danificado e o preenchimento do cursor com o inventário cheio. A suíte automatizada rodou sem o JEI instalado.

## Sprites

- Foram refinadas as dobras da aba e dos bolsos e as transições nos contornos dos seis sprites. Uma comparação de pixels confirmou a mesma máscara alfa e o uso das cores de cada PNG original. Os reflexos mais claros foram preservados pixel a pixel. As seis imagens continuam com alfa binário e RGB zero no fundo transparente.
- Os sprites de 64×64, uma variante refinada de 128×128 e os originais de 4.0.1 foram comparados no cliente real, na escala 3, com o mesmo baú e a mesma lista do JEI. O ícone de 16 unidades da GUI ocupa 48 pixels físicos nessa escala. A versão de 128×128 não produziu um ganho visual consistente no jogo e a de 64×64 foi mantida.
- O cliente com o JAR aprovado também foi conferido na escala 2, no baú, no JEI, na barra rápida e com a mochila na mão. O inventário do Criativo recebeu 150 itens no cursor local, e a barra rápida exibiu a mesma quantidade após o depósito manual.
- Os seis PNGs foram conferidos separadamente sobre fundo claro e escuro. O comparativo publicado usa recortes das capturas do jogo, ampliados por vizinho mais próximo.
- A comparação do Git confirmou a preservação do ícone vazio, dos modelos e suas texturas, do botão de organização, das receitas e dos arquivos da integração com Baús Arcanos.
- Os dois GameTests opcionais de Baús Arcanos ficaram fora da execução. A edição 1.21.11 disponível usa Forge.

## Compilação e integridade

- 58 testes unitários e 69 GameTests aprovados, com zero falhas. [Execução no GitHub Actions](https://github.com/PetrickFaria/Stackpack/actions/runs/51381566454)
- Commit `3575390a7b431823d3134997c781ac3897a5f32d`
- SHA-256 `d4d41b77ec6b23a27a8bbb7a5cf056dd9a51cfffdc6129d0a83498feb633d35d`
