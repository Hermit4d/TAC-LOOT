# TAC Loot Points (Minecraft 1.16.5 / Forge 36.2.x)

Gera pontos de loot proceduralmente no mundo com armas completas e municao do
**Timeless and Classics Guns (TAC)**.

## Como funciona
- O mundo e dividido em celulas de `spacingChunks` x `spacingChunks` chunks.
- Cada celula tem (chance `spawnChance`) um unico ponto de loot, em posicao
  deterministica (seed do mundo + coordenadas da celula).
- Ponto comum = barril de municao (chance `commonGunChance` de trazer uma arma).
- Ponto raro (`rareChance`) = bau militar com 1-2 armas + 3-5 pilhas de municao.
- Itens vem de `config/tacloot-common.toml`. Listas vazias = auto-deteccao de tudo do namespace `tac`.

## Comandos (OP)
- `/tacloot spawn [rare]`  cria um ponto na sua frente (teste rapido)
- `/tacloot items`         mostra as armas/municao que estao no pool
- `/tacloot reload`        recarrega o pool depois de editar a config

## Build
1. Baixe o MDK Forge 1.16.5 (36.2.x) e copie a pasta `src/` deste projeto por cima da dele
   (ou use o `build.gradle` incluido junto com o wrapper do MDK).
2. `./gradlew build` -> jar em `build/libs/`.
3. Coloque o jar na pasta `mods/` junto com Forge 36.2.x, Obfuscate e TAC 0.3.x (1.16.5).

Observacao: so chunks NOVOS recebem pontos. Para testar, crie um mundo novo ou explore areas ainda nao geradas.

## Gerar o .jar sem instalar nada (GitHub Actions)
1. Crie um repositorio no GitHub (github.com > New repository).
2. Em "Add file > Upload files", envie TODO o conteudo desta pasta (build.gradle, settings.gradle, src/, .gitignore).
3. Crie o workflow: "Add file > Create new file", nome `.github/workflows/build.yml`,
   e cole o conteudo de `build.yml.copia-do-workflow.txt`.
4. Aba "Actions" > aguarde o "Build mod" ficar verde (cerca de 3-6 min na primeira vez).
5. Abra a execucao > secao "Artifacts" > baixe `tacloot-jar` (zip com o .jar dentro).
