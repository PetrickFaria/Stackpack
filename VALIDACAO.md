# Validação do Stackpack

Ambiente de teste com Minecraft Java 1.19.2, Forge 43.5.0, Temurin Java 17 e Gradle 8.8.

| Verificação automatizada | Executados | Aprovados | Reprovados |
| --- | ---: | ---: | ---: |
| JUnit | 43 | 43 | 0 |
| GameTestServer do Forge | 39 | 39 | 0 |
| Total da última suíte local | 82 | 82 | 0 |

Os testes unitários exercitam limites por destino, itens não empilháveis, a contagem de cada nível e os formatos NBT e de rede. Os GameTests executam os caminhos reais da versão-alvo.

| Grupo | Casos do GameTestServer | Cobertura |
| --- | ---: | --- |
| Empilhamento | 5 | NBT comprimido, pacotes e contagens até 150, coleta, Shift e inserção em funil |
| Receitas | 6 | Fabricação, melhorias com preservação de NBT, consumo de materiais e Netherita |
| Equipamento | 3 | Equipar e retirar cada nível, troca direta, restrição do slot e persistência |
| Excedentes | 10 | Redistribuição, inventário cheio, descarte controlado, baús simples, duplos, de armadilha e do Ender, múltiplos itens e NBT, automação, restrições de shulker e fornalha e retirada com Shift |
| Interação | 7 | Arraste, clique duplo, cliques esquerdo e direito, teclado e mão secundária, slot cheio, Forge e funil em ticks |
| Persistência | 4 | Migração, retenção em baú cheio e morte com as duas configurações de `keepInventory` |
| Mecânicas vanilla | 4 | Fornalha, alto-forno e defumador, ejetor, comércio e coleta de um stack derrubado entre jogadores de teste |

A verificação manual usou o cliente real com servidor integrado. Foram observados o modelo de Netherita em terceira pessoa, os seis sprites na aba criativa, o slot no Criativo, as dez contagens solicitadas e a restauração do equipamento e das contagens ao reabrir o mundo. A aba de inventário do Criativo usa a tela vanilla conectada ao menu do servidor para que o slot extra não se sobreponha à barra de acesso rápido.

As verificações encontraram e corrigiram a asserção incompatível com 1.19.2, a sobreposição no Criativo, o excesso nas trocas por teclado e a saída de cocção acima de 50.

O refinamento visual foi inspecionado em terceira pessoa, com caminhada, corrida, agachamento, natação, peitoral de ferro e voo com élitros. No inventário, o ícone cinza apareceu quando o slot ficou vazio, e o painel se deslocou quando o livro de receitas abriu. Faltam os ensaios com o JAR em servidor dedicado de produção, desconexão durante transferência, reconexão, Nether e End e testes de carga. A instalação dedicada de teste foi preparada e aguarda a aceitação da EULA.

Para cada release, o GitHub Actions verifica o nome e a versão interna do JAR remapeado, gera o SHA-256 e disponibiliza os relatórios dos testes. O procedimento de entrega está em [Versionamento e publicação](README.md#versionamento-e-publicação).
