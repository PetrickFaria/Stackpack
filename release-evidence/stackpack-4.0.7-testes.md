# Validação do Stackpack 4.0.7

Minecraft Java 1.21.11, NeoForge 21.11.48 e Java 21. Base publicada `v4.0.6-mc1.21.11-neoforge`.

## Testes automatizados

Foram aprovados 64 testes unitários e 75 GameTests, sem falhas ou testes ignorados. Foram exercitados os aprimoramentos Couro → Cobre → Ferro e as demais receitas, com consumo dos ingredientes e conservação dos componentes da mochila, inclusive o armazenamento emergencial. Os testes também verificam os oito limites, o transporte de 250 itens por pacotes de inventário e cursor, NBT comprimido, transferências manuais e com Shift, organização por ID, blocos de estoques externos, salvamento de itens e migração de dados legados.

Os testes da redução de Netherita para Diamante conferem dois inventários. Com espaço, a pilha de 250 se reparte em 150 e 100. Sem espaço, a mochila removida conserva os 100 excedentes, inclusive após salvar. Reequipá-la recompõe a pilha exatamente uma vez.

[GitHub Actions e relatórios automatizados](https://github.com/PetrickFaria/Stackpack/actions/runs/53019606255)

## Servidor dedicado e cliente Minecraft

- **JEI 27.55.0.122**. Um operador com Netherita recebeu 250 blocos de terra no cursor por Shift + clique. Após colocar a pilha no inventário e equipar Diamante, os 250 novos blocos e os 100 já presentes ficaram em pilhas de 150, 150 e 50.
- **Fornalhas Tech 1.0.68**. A saída com 49 barras chegou a 50. Dos três minérios de entrada, dois permaneceram na máquina.
- **Baús Arcanos 2.2.6**. O baú previamente preenchido no mundo de teste foi lido com as seis mochilas existentes e as quantidades originais. Duas transferências por Shift com 50 terras cada ocuparam dois slots de 50 no baú.
- **Mundo da 4.0.6**. Uma cópia abriu com a Esmeralda equipada, a pilha anterior de 100 blocos e um excedente de 137 pedregulhos dentro da mochila de Ferro. O tooltip da Esmeralda mostrou o novo limite de 125. Na reabertura com o JAR final, as pilhas de 150, 150 e 50, o excedente de 137 e a mochila de Diamante equipada foram lidos do mesmo mundo salvo.

## Arte e modelos

Os hashes dos seis sprites de item e de suas cópias para as interfaces coincidem com os da 4.0.6. O ícone cinza de slot vazio também foi conferido. A mochila de cobre segue o sprite de ferro, com 347 pixels de ferragens recoloridos e o mesmo canal alfa. O modelo de cobre usa a mesma geometria e atlas de base do Ferro, com a paleta de cobre aplicada às ferragens. Os modelos equipados receberam abas, fivela e reforços inspirados nos sprites aprovados, com as alças e o encaixe no torso preservados.

[Sete mochilas no inventário](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.7-mc1.21.11-neoforge/stackpack-4.0.7-inventario.png) · [Cobre equipada em terceira pessoa](https://github.com/PetrickFaria/Stackpack/releases/download/v4.0.7-mc1.21.11-neoforge/stackpack-4.0.7-cobre-equipada.png)
