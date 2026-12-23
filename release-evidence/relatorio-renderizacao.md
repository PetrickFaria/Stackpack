# Renderização dos sprites do Stackpack 4.0.3

## Arquivos de origem

O repositório, as artes aprovadas na comparação da 4.0.2 e o JAR publicado dessa versão usam os mesmos seis PNGs de 64 × 64. Os arquivos têm RGBA de 8 bits por canal, valores de alfa 0 ou 255 e RGB zero nos pixels transparentes. Os JSONs de itens apontam para os seis modelos `minecraft:item/generated`, cada qual referenciando a sua própria textura. O processamento de recursos do Gradle preserva os PNGs byte a byte. Cada textura aparece uma única vez no JAR.

Os 34 recursos sob `assets/stackpack/` são idênticos nos JARs publicados da 4.0.2 e validados da 4.0.3. Isso abrange os PNGs, modelos, texturas das mochilas equipadas, traduções e ícones. A 4.0.3 adiciona seis referências aos PNGs existentes no atlas da interface.

## Causa e correção

O Minecraft 1.21.11 carrega os PNGs em resolução integral no atlas de itens. O modelo gerado desenha uma face com coordenadas UV normalizadas de 0 a 16. Ao desenhar o item na interface, `GuiRenderer` renderiza esse modelo com iluminação de itens e escreve o resultado em uma célula de um framebuffer intermediário. A célula tem 16 × a escala efetiva da GUI em pixels por lado. A cópia final desse framebuffer para a GUI usa amostragem por vizinho mais próximo. Mesmo com mipmaps desativados, a imagem do primeiro passo já passou pela transformação, amostragem e iluminação do modelo de item. Na captura a 4×, os canais do sprite de couro no caminho padrão diferiram em até 3 níveis de 255.

A 4.0.3 usa as coordenadas UV do sprite original no atlas da GUI e a amostragem por vizinho mais próximo desse atlas. O sprite ocupa os mesmos 16 × 16 pontos da interface e usa a transformação, transparência e recorte da GUI do Minecraft. A pilha e sua sobreposição seguem o código existente. Itens com brilho, modelos substituídos por pacotes de recursos e texturas ausentes ou animadas seguem o renderizador padrão. Um pacote de teste que trocou o modelo da mochila de ouro por um diamante prevaleceu no Baú Arcano. As amostras preservaram o diamante vanilla colocado ao lado como controle.

A mudança se limita à renderização na GUI dos seis itens. A passagem direta elimina um desenho intermediário desses sprites. O atlas da GUI permaneceu em 1024 × 1024 no perfil comparado. Não foi feito benchmark de FPS.

## Comparação dentro do jogo

As capturas foram salvas com F2 em um cliente NeoForge de produção conectado a um servidor de teste. A cena era a mesma em cada par. O modo padrão foi ativado removendo temporariamente, por um pacote de teste, os aliases da GUI. Assim, o item seguiu o renderizador de modelos original sem alterar o PNG de cada amostra. As amostras de 32, 128 e 256 px foram derivadas por vizinho mais próximo, sem novos detalhes. Os recortes do comparativo são 1:1 e a release também inclui as capturas completas.

| PNG de teste | Padrão em 4×, pixels opacos com RGB idêntico | Desenho direto em 4×, mesma medida |
| --- | ---: | ---: |
| 32 × 32 | 4,20% | 35,94% |
| 64 × 64 | 11,25% | 100,00% |
| 128 × 128 | 11,25% | 100,00% |
| 256 × 256 | 11,25% | 100,00% |

A referência da tabela é a arte aprovada de 64 px. Na escala 4×, com janela de 1364 × 1024, os 15.908 pixels opacos dos seis sprites ficaram idênticos à referência. Os 8.668 pixels transparentes mostraram exatamente o cinza do slot. O recorte que inclui o item de controle permaneceu idêntico para o item vanilla. As amostras de 128 e 256 px produziram a mesma imagem da de 64 px no recorte direto do baú. A diferença do caminho padrão em 4× é sutil, principalmente nos níveis de cor.

O par adicional de 64 px foi registrado em 1180 × 812, com escala efetiva 3× e 48 × 48 pixels por ícone. Comparados ao mesmo redimensionamento de referência por vizinho mais próximo, 8,66% dos pixels opacos coincidiram no caminho padrão e 70,50% no direto. A fase de amostragem também pode mudar quais texels aparecem nessa escala. O limite físico de cada célula permanece 16 × a escala da GUI. Em 3× o cliente só pode exibir 48 pixels por lado, e em 2×, 32 pixels. O ganho é de fidelidade ao arquivo, e detalhes menores que a tela pode mostrar ainda se perdem em escalas menores.

## Validação

- Minecraft 1.21.11, NeoForge 21.11.48, Java 21, OpenGL 4.5 com Mesa llvmpipe. Mipmaps em 0 e filtragem RGSS. Os perfis testados usaram JEI 27.55.0.122 e Baús Arcanos NeoForge 2.2.5.
- Cliente sem Sodium e Iris. Matriz completa de resolução em baú vanilla na escala 4×, par de 64 px em 3×, inventário, hotbar e lista do JEI.
- Cliente com Sodium 0.8.15 e Iris 1.10.8, sem shader pack ativo. Verificados a hotbar, o baú vanilla, a mochila no cursor e os seis itens no Baú Arcano de Ferro e na lista do JEI. A fileira no baú vanilla teve os mesmos pixels com e sem os dois mods. Shader packs ativos não foram testados.
- Build local e GitHub Actions. **59 testes unitários e 69 GameTests aprovados**, zero falhas, erros ou testes ignorados. A regressão confere que o atlas da GUI referencia os seis PNGs aprovados. A suíte também compara os pixels dos PNGs e do ícone do slot vazio com as versões aprovadas.
- [GitHub Actions](https://github.com/PetrickFaria/Stackpack/actions/runs/51388987504)
- Commit `8a25d2ed39e5fff8c3504614d3b63c0f3369adc7`
- SHA-256 do JAR validado `d5cd255b95e6837efc1a390c6e683fe9be90a5ec082be61f906a77b224d2e8fc`
