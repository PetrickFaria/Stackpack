# Stackpack 4.0.4 — comparação de sprites com o Jetpack

## Causa encontrada

O JAR Jetpack 0.2.0 fornecido é byte a byte igual ao da release oficial. Os 41 recursos de `assets/jetpack/` são iguais aos do código-fonte da tag `v0.2.0-neoforge`, commit `40ffc6433ccf6b1c327a7c98969232cf060aa43f`. O Gradle empacota os PNGs dos dois mods sem redimensioná-los. [Código-fonte da referência](https://github.com/PetrickFaria/Jetpack/tree/v0.2.0-neoforge)

Ambos usam arte RGBA de 64 × 64 px e alfa binário. O Jetpack tem 2.312 pixels opacos por sprite, com desenho de até 52 × 60 px. As mochilas ocupam de 2.643 a 2.653 pixels opacos e até 56 × 60 px. A diferença de nitidez percebida não vem de margens maiores nas mochilas. O Jetpack separa visualmente os tanques com tons mais escuros e reflexos mais claros. Parte do RGB fora da silhueta do Jetpack fica sob alfa zero. No inventário, todas essas regiões mostram o fundo do slot.

O Jetpack usa `minecraft:item/generated` e a seleção por `display_context` só troca o modelo nos quatro contextos de mão. Os PNGs de 150 × 170 px usados na mão não entram na GUI. O parent `item/generated` fornece `GuiLight.FRONT`, que o Stackpack já herdava. Os pixels dos seis ícones no renderizador padrão ficaram idênticos quando o teste acrescentou explicitamente `gui_light: front`. O Jetpack usa a renderização comum de itens na GUI, inclusive no slot específico via `renderItem`, sem shader de nitidez ou pós-processamento próprio.

A face dos modelos gerados usa UVs normalizadas de 0 a 16. No cliente, o atlas de itens retém os PNGs na resolução original. O modelo passa pela iluminação e é desenhado em uma célula intermediária de `16 × escala da GUI` por lado. Depois essa célula é copiada por vizinho mais próximo para o slot. Em 4×, os RGB opacos do Jetpack no inventário ficaram até três níveis de 255 abaixo dos PNGs e as bordas ficaram intactas. Os 15.908 pixels opacos do Stackpack 4.0.3 já eram idênticos aos seus PNGs, pois o Stackpack usa diretamente o atlas da interface. Os dois atlases foram registrados em 1024 × 1024, com zero níveis extras de mipmap. A distinção visual persistiu entre os dois mods mesmo com os dois caminhos conferidos.

## Correção aplicada

O Stackpack usa variantes de interface de 64 × 64 geradas a partir dos próprios PNGs, com ajuste moderado de contraste nas regiões internas. A preparação combina uma expansão tonal a partir do meio-tom com contraste local e escolhe exclusivamente cores já presentes na paleta de cada mochila. Cada pixel muda no máximo 24 níveis por canal. O contorno, as aberturas, os reflexos claros e os pixels inteiramente transparentes permanecem nas mesmas coordenadas e com os mesmos valores originais. As variantes mantêm o conjunto completo de cores de cada PNG.

O atlas da GUI desenha a variante nos mesmos 16 × 16 pontos do slot. Não há etapa adicional de processamento em tempo de jogo. Os PNGs originais, modelos de item, modelos nas costas, texturas equipadas, ícone cinza, receitas e regras do Stackpack permanecem com os mesmos bytes. Se um pacote substituir o PNG, o atlas usa a textura do pacote. Modelos substituídos e itens com brilho continuam seguindo a renderização padrão. O Stackpack não incorpora arquivos, imagens ou código do Jetpack. As capturas mostram os dois mods instalados separadamente.

### Contraste nas áreas opacas

A tabela usa a diferença entre os percentis 95 e 5 da luminância ponderada do RGB, de 0 a 255. O tamanho de cada ícone é o mesmo em todas as capturas.

| Material | Jetpack 0.2.0 | Stackpack 4.0.3 | Stackpack 4.0.4 |
| --- | ---: | ---: | ---: |
| Madeira / Couro | 162,8 | 102,1 | 113,2 |
| Ferro | 212,3 | 175,3 | 184,5 |
| Ouro | 221,2 | 161,3 | 174,3 |
| Esmeralda | 191,3 | 147,1 | 167,2 |
| Diamante | 212,4 | 163,4 | 180,0 |
| Netherita | 147,7 | 106,2 | 122,0 |

O ajuste dá mais separação aos tons da própria mochila. A referência tem materiais e volumes diferentes. A escala 4× exibe até 64 × 64 pixels por item. Escalas menores exibem proporcionalmente menos pixels.

## Ambiente da comparação

- Minecraft 1.21.11, NeoForge 21.11.48 e Java 21. Cliente gráfico em 1364 × 1024, escala efetiva 4×, amostragem RGSS, OpenGL 4.5 Mesa llvmpipe.
- Jetpack 0.2.0 e Stackpack foram carregados juntos pela mesma instalação. Os seis jetpacks estão na primeira fileira do inventário e as seis mochilas, na segunda. Os arquivos de tela foram gravados com F2 nas mesmas posições e condições. O comparativo usa recortes 1:1.
- Sodium 0.8.15, Iris 1.10.8 com shaders desativados, JEI 27.55.0.122 e Baús Arcanos NeoForge 2.2.5.
- No JAR 4.0.4, os 15.908 pixels opacos da fileira de mochilas coincidiram com as variantes GUI. Os 8.668 pixels transparentes mostraram o cinza do slot. A fileira do Jetpack e o diamante vanilla de controle permaneceram idênticos à captura 4.0.3.
- As seis mochilas foram conferidas no inventário, na lista do JEI e no Baú Arcano de Ferro. O teste de recarga de recursos substituiu somente o PNG de diamante e o cliente respeitou a substituição. A validação não incluiu shader packs ativos.
- O conteúdo do JAR executado no cliente é idêntico ao produzido pelo GitHub Actions. Os 118 recursos anteriores de `assets/stackpack/` e `data/stackpack/` coincidiram byte a byte.
- **65 testes unitários e 69 GameTests aprovados**, zero falhas, erros ou ignorados. A regressão confere as seis variantes de GUI, o mapa de texturas, os valores de alfa, o contorno, os reflexos e a paleta exata. [GitHub Actions](https://github.com/PetrickFaria/Stackpack/actions/runs/51499575151)
- Commit `d0bf3c9edeccd1ababb4ea8eea974cc87e439682`
- SHA-256 do JAR `746de70d0ff42e75a152a1642d9850944bb292cc786bf9c64ea822e41300e48a`
