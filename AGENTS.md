# AGENTS.md

Guidance for AI coding agents (and humans) working in this repository.
`CLAUDE.md` imports this file, so put shared guidance here.

## What this is

A Fabric port of **PlotSquared**, the plot and plot-world management plugin,
for Minecraft 1.21.1. WesterosCraft runs it on the server for the builder
plot world, where builders claim plots with `/plot auto` and build their
application pieces.

How it works:

- `Core/` is upstream PlotSquared's platform-independent code (plots, flags,
  commands, generators, events). `Fabric/` is the Fabric platform, mod id
  `plotsquared-fabric`, server-side only (`environment: server`). `Bukkit/` is
  upstream's and is not built (see `settings.gradle.kts`).
- The Fabric module ports Bukkit listeners to mixins and Stimuli events
  (`Fabric/.../listener`, `mixin`, `event`), and has its own generator,
  queue, player, UUID and permission code.
- It needs WorldEdit at runtime (the WesterosCraft FAWE-Fabric build). It
  compiles against the FAWE jar in `Fabric/DepLibs/`. Plot worlds are created
  through World Manager / Fantasy; permissions go through LuckPerms when it
  is loaded.
- This is a fork of JayemCeekay's Fabric port, which forks upstream. Upstream
  `main` is merged in from time to time and the Fabric module adapted.
- Versions: `mod_version` and others in `gradle.properties`.
- Needs Axiom 6.2.1 or newer. The `Axiom*` mixins only remove changes a player
  may not make and leave the rest to Axiom. Recheck them on every Axiom update,
  and look for new packets that change the world.
- Run Gradle with Java 25 (Loom 1.19 needs it to read Axiom 6.2.1). The jar
  still targets Java 21.

## Docs and links

Read these before changing behaviour:

- PlotSquared wiki: https://intellectualsites.gitbook.io/plotsquared/
- Commands: https://intellectualsites.gitbook.io/plotsquared/features/commands
- API: https://intellectualsites.gitbook.io/plotsquared/api/api-documentation,
  events: https://intellectualsites.gitbook.io/plotsquared/api/event-api,
  flags: https://intellectualsites.gitbook.io/plotsquared/api/flag-api
- How WesterosCraft uses the plot world: https://westeroscraft.com/docs/building/plot-world
- Upstream: https://github.com/IntellectualSites/PlotSquared
- Fabric port this forks: https://github.com/JayemCeekay/PlotSquared
- World Manager: https://modrinth.com/mod/melius-worldmanager
  (source https://github.com/DrexHD/WorldManager)
- Stimuli (server events): https://github.com/NucleoidMC/stimuli
- LuckPerms API: https://luckperms.net/wiki/Developer-API
- WorldEdit/FAWE: https://intellectualsites.github.io/fastasyncworldedit-documentation/
- Fabric docs for 1.21.1: https://docs.fabricmc.net/1.21.1/develop/

There is no WesterosCraft Modrinth page or wiki for this fork; upstream
PlotSquared is not on Modrinth.

## Working rules

- Work on branch `fabric-1.21.1` of github.com/WesterosCraft/PlotSquared
  (`origin`). Ask Jacob before pushing.
- Bump the version on every change, dependency bumps included. Never reuse a
  released version.
- Test on the local dev server before any release. Plot worlds hold player
  builds: never change generator or plot storage behaviour without a way to
  keep existing plots.
