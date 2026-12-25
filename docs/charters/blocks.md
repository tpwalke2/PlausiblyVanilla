# Blocks Charter

Adds to the family charter, `docs/charter.md`; its rules apply here too. Keywords per RFC 2119.

## Scope test

**Pattern-copy rule.** An idea belongs in Blocks if it copies a pattern Mojang already uses for a comparable block family (stairs, slabs, bricks, chiseled, doors). It MAY recombine existing vanilla behaviors. It MUST NOT invent a new system, light emission, redstone component or material.

## Rules

### Behavior
- A variant MUST keep every behavior of its base block, except where listed under "Deliberate recombinations".

### Recipes
- A shape MUST use the vanilla ratio for that same shape.

### Assets
- Mod icon: signature texture is the quartz door item.

## Deliberate recombinations

Every block that departs from the vanilla behavior of its base block or its shape MUST be listed here by name.

- **Quartz door**: hand-only. Players and villagers open it; redstone and wind charges do not move it; zombies and vindicators cannot break or open it.
- **Quartz trapdoor**: hand-only. Players open it; redstone and wind charges do not move it.
- **Glass slab, stairs, bricks, brick slab, brick stairs, chiseled**, every glass type: hide a face that the same glass fully covers, in any shape, vanilla glass included. Slabs and stairs drop only with Silk Touch, as glass, unlike other slabs and stairs.
