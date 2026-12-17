# Glossary

**Blaze Power**: The mod's sole power concept; machines run on heat from Blaze Powder held in their own reserve, like a brewing stand. Not an energy network.

**Blaze Power Core**: Crafted item every machine recipe uses as an ingredient; the single namespacing and gating point for modpacks.

**Completion**: A small addition finishing something vanilla clearly started; passes the inclusion test without filling an automation gap.

**Design Charter**: The mod's ethos plus binding design rules, written as MUST/MUST NOT.

**Gap**: A vanilla automation shortfall the mod addresses. Seed gaps: ore doubling, item processing, autocrafting, mob farming. Not an exhaustive list.

**Mod family**: Plausibly Vanilla's three standalone mods (Machines, Brewing, Blocks) sharing ethos, Minecraft pin and pipeline; no hard dependency between them. ADR 0002.

**Pattern-copy rule**: Blocks' scope test. A block qualifies if Mojang already makes that pattern for a comparable block family; it may recombine existing behaviors but invents no new system.

**Inclusion test**: The Charter test deciding whether an idea belongs in this mod, a separate mod, or nowhere.

**Grinding gear set**: Tool item of the Ore Grinder. Tiers follow vanilla tools (wood, stone, gold, iron, diamond, netherite). Its tier gates which recipes run; its enchantments shape the result.

**Raw ore chunk**: A raw ore item, the output of grinding an ore block. Replaces ground-metal dusts from early ideas.

**Tier**: A tool item's rank in the vanilla ladder; each machine recipe names the minimum tier it needs.

**Machine**: A placed block powered by Blaze Power that performs work on items.

**Fuel unit**: Smallest measure of Blaze Power. One Blaze Powder provides 20; each operation costs at least 1.

**Reserve**: A machine's stored fuel units (cap from tuning, default 20), refilled from its fuel slot one fuel item at a time, only when empty. Lowering the cap never takes stored units away. Lost when the machine is broken.

**Operation**: One unit of a Machine's work, with a fuel cost (at least 1) and a duration. Cost is spent whole at start and may span several fuel items: an Operation starts only when the Reserve plus the fuel slot cover it. Inputs are consumed on completion; if the work changes or becomes impossible mid-way, it aborts with no refund.

**Fuel Efficiency**: Enchantment on a machine's tool item that reduces the operation's fuel surcharge; never the 1-unit baseline.

**Tool item**: The enchantable, wearing item a machine works with (e.g. grinding gear set, printing platen).

**Item Press**: Machine that autocrafts one crafting-table recipe from hopper-fed inputs, running on Blaze Power with no redstone clock.

**Printing Platen**: Tool item of the Item Press. Tiers follow vanilla tools; its tier gates which recipes the press runs.

**Ghost grid**: The Item Press's stored 3x3 pattern of non-consumed items that fixes the recipe it crafts.

**Breaker Head**: Tool item of the Block Breaker. Tiers follow vanilla tools; its tier gates which blocks the Breaker can harvest.

**Placer Arm**: Tool item of the Block Placer. Tiers follow vanilla tools; tier sets speed only.

**Silverfish Scale**: The mod's one Completion item; dropped by silverfish killed by a player, brewed into Haste.

**Mob Farm**: Placeable Machine that spawns real mobs like a vanilla spawner, running on Blaze Power. Mob type comes from its Spawner Heart.

**Spawner Heart**: Tool item of the Mob Farm. One item with a mob-type; obtained only when a Block Breaker destroys a spawner. Enchantable, no durability.

**Block Breaker**: Machine that breaks the block at its face using its own tool item; the tool Tier gates which blocks it can harvest. Only way to destroy a spawner for a Spawner Heart.

**Block Placer**: Machine that places one block per cycle from its hopper-fed inventory into the space at its face, using its own tool item (Tier sets speed only).

**Architecture Charter**: Portable, content-agnostic rules for how a mod's code is organized. Separate from the Design Charter.

**Core / Content / Adapter**: The three code layers. Core is plain Java; Content uses Minecraft types but no loader API; Adapter is the only layer touching Fabric.
