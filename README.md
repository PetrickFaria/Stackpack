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

## Estado da etapa 1

A base inclui limites de destino para o inventário do jogador e recipientes vanilla selecionados, transferência com Shift e suporte a contagens altas no formato de rede e no NBT. Para contagens acima de 127, o NBT grava a contagem exata em um campo adicional ao lado de `Count`. A leitura vanilla do campo legado recupera apenas 127 unidades nesses stacks. A remoção do Stackpack de mundos com contagens estendidas ainda exige um procedimento de normalização validado.

O build integrado está pendente de acesso ao Maven do Forge. Ainda é necessário validar os mixins, interfaces de cliente, caminhos alternativos de transferência, automação, crafting e migração de inventários existentes. Use mundos descartáveis para o desenvolvimento até a validação.

O workflow **Build and validate Stackpack** executa o build, os testes unitários e os GameTests nas branches `work` e `main`. Se a validação passar, o workflow armazena o JAR remapeado e seu SHA-256 como artefatos de validação.

Na retomada da etapa 1, os 43 testes unitários foram executados novamente com Java 17 e todos passaram. A compilação local continua bloqueada pelo proxy ao acessar o Maven do Forge e o manifesto do Minecraft. A validação integrada foi encaminhada ao workflow.
