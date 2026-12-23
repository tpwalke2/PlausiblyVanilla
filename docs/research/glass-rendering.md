# Glass variants on 26.4 (researched 2026-12-23)

Answers family ticket 05a. Gates 05b.

Source: decompiled 26.4 sources and vanilla data and models from the Loom cache; `FabricMC/fabric-api` branch `26.4` at `16c0f48`. Read, not run.

## Face culling

- Override `skipRendering(state, neighborState, direction)` (`BlockBehaviour`, protected). No mixin, no renderer API.
- `Block.shouldRenderFace` order: full opaque neighbor culls; then `skipRendering`; then occlusion shapes. `noOcclusion()` blocks have empty occlusion shapes, so shape culling never happens between glass blocks. `skipRendering` must do all of it.
- `HalfTransparentBlock.skipRendering` is `neighborState.is(this)`. `SlabBlock` and `StairBlock` do not extend it.
- Rule for partial shapes: cull when neighbor matches and covers own face:
  `!Shapes.joinIsNotEmpty(self.getShape().getFaceShape(dir), neighbor.getShape().getFaceShape(dir.getOpposite()), BooleanOp.ONLY_FIRST)`
- Culling is per direction, all quads or none. Partly covered face renders whole.
- Vanilla slab and stair models already set `cullface` on boundary faces. Inner faces at the mid-plane have none and always render, same as any slab.
- Vanilla glass culls only its own block, so its face toward our shapes still renders. Changing that needs a mixin. Not needed: our face on that side culls, one face remains.
- `Block.shouldRenderFace` is public common code, so server game tests can assert culling per state pair.

## Render layer and water overlay

- Layer comes from sprite transparency (`FaceBakery`, `ChunkSectionLayer.byTransparency`). No registration.
- `FluidRenderer` draws the water overlay sprite against `HalfTransparentBlock` and leaves only. Our slabs and stairs get the flowing sprite unless registered: Fabric API `FluidRenderingRegistry.setBlockTransparency(block, true)`, client side. Needs a client entrypoint.

## Beacon

- `BeaconBeamBlock` is a public interface, `int getColor()`. Any block class may implement it; `BeaconBlockEntity` checks `instanceof`. No Fabric API or mixin.
- Stained shapes: implement it, color `CommonColors.TEXTURE_TINT_COLORS.pick(dyeColor)` as `StainedGlassBlock`. Full bricks and chiseled can extend `StainedGlassBlock` directly (public constructor).
- Plain shapes: do not implement. Beam passes while `getLightDampening() < 15`.
- Server game test: `getBeamSections()` is public, empty until beacon has a pyramid.

## Parity with glass

| Behavior | Full bricks, chiseled | Slabs, stairs |
|---|---|---|
| Base class | subclass `TransparentBlock` (protected constructor) or use `StainedGlassBlock` | subclass `SlabBlock`, `StairBlock` (protected constructor) |
| Culling | inherited covers same block only | override |
| Light | inherited | override `propagatesSkylightDown` to `state.getFluidState().isEmpty()`; double slab is a full shape and would dampen 1 |
| Ambient occlusion | inherited | override `getShadeBrightness` to `1.0F` |
| Visual shape | inherited | override `getVisualShape` to empty |

- Properties: `BlockBehaviour.Properties.ofFullCopy` of the matching vanilla glass. Carries `noOcclusion`, `isValidSpawn`, `isRedstoneConductor`, `isSuffocating`. `ofLegacyCopy` drops the last three.
- Silk Touch and double-slab count: loot table data.

## Tags (required, not cosmetic)

26.4 drives heightmaps, fluid flow, teleport and suffocation from `#minecraft:blocks_motion*`. Vanilla lists `#slabs`, `#stairs` and each glass block.

- Slabs and stairs: add to `minecraft:slabs`, `minecraft:stairs`.
- Bricks and chiseled: add to `minecraft:blocks_motion_no_leaves`.
- All: `minecraft:impermeable`, as vanilla glass.
