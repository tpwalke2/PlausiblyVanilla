# Machines Charter

Adds to the family charter, `docs/charter.md`; its rules apply here too. Keywords per RFC 2119.

## Scope test

An idea belongs in Machines if both hold:
- It automates or smooths something vanilla players already do by hand.
- If it needs power, it uses Blaze Power only.

Seed gaps: ore doubling, item processing, autocrafting, mob farming. Gaps are a seed, not a boundary; the scope test decides.

## Rules

### Blaze Power
- Each Machine MUST hold its own fuel reserve of Blaze Powder, brewing-stand model.

### Blaze Power Core
- Every Machine's crafting recipe MUST use the **Blaze Power Core** (a crafted item made from vanilla blaze materials) as an ingredient. Reason: one namespacing and gating point for modpacks.
- The Blaze Power Core's own recipe MUST stay configurable.
- The Blaze Power Core gates progression: a Machine's crafting recipe MUST unlock on obtaining it, Tool item recipes on obtaining their Machine.

### Automation
- Automation MUST work through hoppers, droppers and comparators.

### Recipes
- Recipes a Machine runs MUST be data-driven, and tier-gated per recipe where a Tool item exists.
- A recipe this mod ships MUST NOT output its own input, directly or via other recipes this mod ships. Vanilla crafting recipes the Item Press runs are not covered.
- Multiplication MUST happen at a single step.
- Multi-step crafting chains MAY be used where needed (e.g. through the Blaze Power Core). Chain length is judged per recipe.

### Look and feel
- Machine blocks MUST derive from the furnace shape.

### Assets
- Machines MUST share the furnace-derived base (sides, top) plus one common Blaze Power accent, and differ by front-face icon showing the function.
- Machines MUST have lit/unlit blockstate variants (furnace-style). Animated `.mcmeta` textures MAY be used, never required.
- Tool items MUST use one head shape per tool with per-tier recolor from the vanilla tier palettes.
- Spawner Heart SHOULD tint one base texture per mob type and show a small mark of the mob on top, via a data-driven item-model selector, with fallback to the plain base icon for unknown or modded mobs.
- Machine GUIs MUST show fuel with the brewing-stand gauge look.
- Mod icon: signature texture is the Blaze Power Core.
