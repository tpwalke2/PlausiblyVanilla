# Recipe-book fill for the Item Press: hook or mixin? (researched 2026-12-14)

Answers the research gate for wayfinder ticket 10 (`docs/wayfinder/tickets/05-autocrafting-imprinter-and-press.md`, "Recipe source"; `docs/feature-map.md` F4 "possible client-side recipe-book fill hook"). Target: Minecraft 26.4, Fabric API `0.169.4+26.4`, Loader `0.20.1`, Java 25.

Method: layers labelled per claim, same scheme as `docs/research/fortune-synthetic-tool.md`.
- **source-read**: 26.4 classes decompiled with Vineflower 1.11.1 from `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged-deobf/26.4/minecraft-merged-deobf-26.4.jar`. Fabric API sources: all 46 module sources jars of the `0.169.4+26.4` BOM (`~/.gradle/caches/fabric-loom/fabric-api/fabric-api-0.169.4+26.4.pom`), downloaded from `https://maven.fabricmc.net/net/fabricmc/fabric-api/<module>/<version>/<module>-<version>-sources.jar` and grepped.
- **bytecode-read**: `javap -p -c` on the same jar.
- **docs**: `https://docs.fabricmc.net/develop/class-tweakers/enum-extension`.
- **runtime-proven**: none. No game was run. The client recipe-book UI cannot be tested server-side; server path was not exercised either (source is unambiguous, see section 1).
- **inference**: marked.

Requirement recap: click recipe in book while Item Press menu is open; 3x3 ghost grid in the block entity filled; ghosts never consumed; recipe must be unlocked; player must hold the items; hand-placing ghosts also allowed; fallback = plain ghost grid, no book. Charter: `docs/architecture-charter.md` "Adapter code MUST prefer a Fabric API event over a mixin whenever one exists"; `docs/feature-map.md` Mixin policy: target zero mixins, any mixin is a listed exception.

## Verdict (one sentence)
No mixin and no Fabric API hook are needed: a custom `RecipeBookMenu` subclass plus a small client `AbstractRecipeBookScreen` subclass reusing `RecipeBookType.CRAFTING` makes vanilla's own recipe book and packet path work, so ticket 10 fits Sonnet 5.5 `high` (client code needed, but the Press screen needs a client entrypoint anyway).

## 1. How vanilla fill works end to end (26.4)
Click path (source-read, `net/minecraft/client/gui/screens/recipebook/`, `net/minecraft/client/multiplayer/MultiPlayerGameMode.java`):
1. `RecipeButton.onPress` -> `recipePlacer.placeRecipe(collection, displayId, input.hasShiftDown())`. Right click opens `OverlayRecipeComponent` when a collection has several recipes.
2. `RecipeBookComponent.tryPlaceRecipe(collection, RecipeDisplayId, useMaxItems)` -> `minecraft.gameMode.handlePlaceRecipe(containerMenu.containerId, recipe, useMaxItems)`.
3. `MultiPlayerGameMode.handlePlaceRecipe` sends `ServerboundPlaceRecipePacket(int containerId, RecipeDisplayId recipe, boolean useMaxItems)`. `RecipeDisplayId` is `record(int index)`: an index into the server's `RecipeManager.allDisplays` list.

Server handler (source-read, `net/minecraft/server/network/ServerGamePacketListenerImpl.handlePlaceRecipe`, lines ~2040-2068), checks in order:
- not spectator; `player.containerMenu.containerId == packet.containerId()`; `containerMenu.stillValid(player)`;
- `server.getRecipeManager().getRecipeFromDisplay(id)` non-null (`ServerDisplayInfo(RecipeDisplayEntry display, RecipeHolder<?> parent)`; index bounds checked);
- **`player.getRecipeBook().contains(recipe.id())`** (unlock check, see section 4);
- **`player.containerMenu instanceof RecipeBookMenu`**;
- `!recipe.value().placementInfo().isImpossibleToPlace()`;
- then `recipeBookMenu.handlePlacement(useMaxItems, player.isCreative(), recipe, level, inventory)`; if it returns `PostPlaceAction.PLACE_GHOST_RECIPE`, server sends `ClientboundPlaceGhostRecipePacket(containerId, display)`.
- **It does not check recipe type or category.** A client may send any known recipe's display id (furnace, stonecutter) to any `RecipeBookMenu`. Vanilla `AbstractCraftingMenu.handlePlacement` casts `RecipeHolder<?>` to `RecipeHolder<CraftingRecipe>` unchecked. The Press must `instanceof CraftingRecipe` itself (inference from source-read).

What a menu must provide (source-read, `net/minecraft/world/inventory/RecipeBookMenu.java`, the whole class):
```java
public abstract class RecipeBookMenu extends AbstractContainerMenu {
  RecipeBookMenu(MenuType<?> type, int containerId);
  abstract PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear,
        RecipeHolder<?> recipe, ServerLevel level, Inventory inventory);
  abstract void fillCraftSlotsStackedContents(StackedItemContents stackedContents);
  abstract RecipeBookType getRecipeBookType();
  enum PostPlaceAction { NOTHING, PLACE_GHOST_RECIPE }
}
```
No grid size, no result slot, no category here. Those live in `AbstractCraftingMenu extends RecipeBookMenu` (`getResultSlot()`, `getInputGridSlots()`, `getGridWidth/Height()`, `owner()`, plus `TransientCraftingContainer craftSlots`/`ResultContainer resultSlots` fields) which `CraftingMenu` and `InventoryMenu` extend. Its `handlePlacement` delegates to `ServerPlaceRecipe.placeRecipe(...)` and is overridable.

Client side attaches only to screens of a specific type (source-read):
- `AbstractRecipeBookScreen<T extends RecipeBookMenu> extends AbstractContainerScreen<T> implements RecipeUpdateListener` (public, abstract; constructor `(T menu, RecipeBookComponent<?> component, Inventory, Component title)`; one abstract method `ScreenPosition getRecipeBookButtonPosition()`). It adds the toggle button, shifts `leftPos`, forwards clicks/keys/render, and routes `fillGhostRecipe`.
- `RecipeUpdateListener { void recipesUpdated(); void fillGhostRecipe(RecipeDisplay) }`. `ClientPacketListener.handlePlaceRecipe(ClientboundPlaceGhostRecipePacket)` and `refreshRecipeBook` only talk to the open screen if it implements this interface.
- The book widget is not a free-floating overlay: a screen not extending `AbstractRecipeBookScreen` (or implementing the interface and wiring a component by hand) has no recipe book. `CrafterScreen extends AbstractContainerScreen<CrafterMenu>`, `CrafterMenu extends AbstractContainerMenu implements ContainerListener`: no recipe book anywhere in the Crafter (source-read; the only "recipe" code is `refreshRecipeResult`, a live result preview). So the Crafter is no precedent for fill.
- `RecipeBookComponent<T extends RecipeBookMenu>` is public abstract; abstract members: `getFilterButtonTextures()`, `getRecipeFilterName()`, `isCraftingSlot(Slot)`, `selectMatchingRecipes(RecipeCollection, StackedItemContents)`, `fillGhostRecipe(GhostSlots, RecipeDisplay, ContextMap)`. `CraftingRecipeBookComponent extends RecipeBookComponent<AbstractCraftingMenu>` is the vanilla 3x3 implementation (generic bound is `AbstractCraftingMenu`, so reuse as-is needs that base class).

Custom `RecipeBookType`? **Closed enum, extending it needs a mixin anyway.**
- `RecipeBookType { CRAFTING, FURNACE, BLAST_FURNACE, SMOKER }` (source-read). `RecipeBookSettings` stores exactly four `TypeSettings` fields, `getSettings`/`updateSettings` are switches over the enum, codec `MAP_CODEC` and `STREAM_CODEC` have four fixed members (source-read). `getSettings` bytecode: `tableswitch` with `default -> new MatchException` (bytecode-read). A new constant would throw there on first book open.
- Fabric offers an enum extender: class tweaker directive `extend-enum net/minecraft/world/inventory/RecipeBookType MYMOD_PRESS` (docs; needs class tweaker header `v2`, Loader >= 0.19.0, Loom >= 1.16; this repo has Loader 0.20.1 and Loom 1.20.2; Loader 0.20.1 jar contains `net/fabricmc/loader/impl/lib/classtweaker/impl/EnumExtensionImpl.class`, bytecode-read). Not a Fabric API module. Docs warn that vanilla `switch` without a safe `default` crashes, which is exactly `RecipeBookSettings`. So a custom type = enum extension + mixin on `RecipeBookSettings` (+ settings persistence). Rejected, see section 3(a) for why it is unnecessary.

## 2. Fabric API 0.169.4+26.4: nothing for the recipe book
Searched all 46 sources jars (grep `RecipeBook|RecipeUpdateListener|PlaceRecipe|RecipeDisplay`, class names and `*.mixins.json`/`*.classtweaker`):
- Only hit: `fabric-screen-api-v1-6.0.8+766e951b72`, `net/fabricmc/fabric/mixin/screen/AbstractRecipeBookScreenMixin.java`. It injects after `RecipeBookComponent.extractRenderState` to fire `ScreenEvents.afterForeground`. A render hook, not a fill hook.
- `fabric-recipe-api-v1-10.0.25+766e951b72` contents: `CustomIngredient`, `CustomIngredientSerializer`, `DefaultCustomIngredients` (`all`, `any`, `difference`, `components`, `customData`), `FabricIngredient`, `FabricRecipeManager`, `FabricRecipeAccess`, `sync.RecipeSynchronization`, `sync.SynchronizedRecipes`, client `ClientRecipeSynchronizedEvent`. Ingredient types and recipe sync to client only. No recipe-book type, no placement hook, no category API, no enum extension.
- `fabric-menu-api-v1-2.0.48+a287670172`: `ExtendedMenuType`, `ExtendedMenuProvider`, `FabricMenuProvider`. Opens menus with extra synced data. Its class tweaker (`fabric-menu-api-v1.classtweaker`) makes `MenuScreens.register(WritableRegistry, MenuType, ScreenConstructor)` and `getConstructor` accessible; its javadoc says "remember to also register the screen using vanilla's MenuScreens". No recipe-book content.
- No enum-extension helper in any API module (grep for enum extenders: none). Enum extension is Loader/Loom class tweaker only (section 1).
- Statement: **Fabric API has no event, hook, or screen integration for placing a recipe into a custom menu.** It does not need one: the vanilla server path already dispatches to the open `RecipeBookMenu`.
- Fabric networking is available if needed: `net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.serverboundPlay()/clientboundPlay()`, `ServerPlayNetworking.registerGlobalReceiver(Type, PlayPayloadHandler)`, `net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload)` (source-read, `fabric-networking-api-v1-6.4.10+76502a6c72`).

## 3. Routes compared
**(a) Reuse `RecipeBookType.CRAFTING` with a custom `RecipeBookMenu` (vanilla book, vanilla packet). Works, no mixin.**
- Server: `ItemPressMenu extends RecipeBookMenu` (or `AbstractCraftingMenu` to reuse `CraftingRecipeBookComponent` unchanged at the cost of an unused `TransientCraftingContainer` and a result slot to return from `getResultSlot()`). `getRecipeBookType()` returns `RecipeBookType.CRAFTING`. `handlePlacement` is where the fill happens; `fillCraftSlotsStackedContents` should add nothing (ghosts are not real items), so the "craftable only" filter and the placement test both mean "the player's inventory holds the items". The server already enforced the unlock check before calling it (section 1).
- What then applies (source-read): book contents are the player's whole `ClientRecipeBook`; `CraftingRecipeBookComponent` tabs show the four crafting categories (`CRAFTING_EQUIPMENT/BUILDING_BLOCKS/MISC/REDSTONE`); open/filter state is `RecipeBookSettings.crafting`, **shared with the crafting table and the inventory 2x2** (`InventoryMenu.getRecipeBookType()` also returns `CRAFTING`). Opening the book in the Press opens it everywhere. Acceptable, matches what two vanilla menus already do. Special recipes never enter the book (`ServerRecipeBook.addRecipes` skips `recipe.isSpecial()`), which already excludes firework/map/dye/shield/repair; `loadUntrusted` does not re-check this (inference: still test-guard in `handlePlacement`).
- Client: `ItemPressScreen extends AbstractRecipeBookScreen<ItemPressMenu>` with a `RecipeBookComponent<ItemPressMenu>` subclass (copy `CraftingRecipeBookComponent`: ~60 lines, 3x3 placement through `PlaceRecipeHelper`, `canDisplay` always true for 3x3). The 3x3 ghost target is reachable: `isCraftingSlot` returns true for the 9 ghost slots; `fillGhostRecipe` maps them. Screen registration: `MenuScreens.register` is private in 26.4 (javap); Fabric's menu-api exposes it by class tweaker, a mod needs its own class tweaker or the equivalent (unverified which route ticket 09 uses).
- Cost small to medium. Mixin: no. Client code: yes (screen + component + client entrypoint; the Press screen needs those regardless).

**(b) Server-side only override of the placement handler.** `handlePlacement` override is exactly (a)'s server half; there is nothing to override outside a `RecipeBookMenu`. Server alone cannot show the book: without the client screen nothing sends `ServerboundPlaceRecipePacket`. So "server-only" is not a standalone route; vanilla clients without a client-side Press screen cannot open the Press screen at all (custom menu type needs a client screen, inference).

**(c) Custom client widget + Fabric networking payload.** Possible with only Fabric API (`PayloadTypeRegistry`, `ClientPlayNetworking.send`, `ServerPlayNetworking.registerGlobalReceiver`): client lists recipes from `minecraft.player.getRecipeBook()` (a `ClientRecipeBook`), sends a recipe id, server validates with `ServerRecipeBook.contains(ResourceKey<Recipe<?>>)` and `RecipeManager`. No mixin. Cost large (own widget, search, pagination, tab UI, narrator support) and the UX is not the vanilla book. Only worth it if (a) fails.

**(d) Other.** Crafter: no recipe book (section 1). JEI/REI/EMI transfer handlers are mod-defined, not vanilla or Fabric API; out of scope per charter ("MUST NOT hard-depend on any other mod").

**(e) Custom `RecipeBookType` (own book state).** Enum extension via class tweaker + mixin on `RecipeBookSettings` + persistence. Mixin yes, large cost, no UX gain over (a). Rejected.

## 4. "Recipe is unlocked for this player" (26.4)
- Identity: placement packet carries only `RecipeDisplayId(index)`. Server resolves it to `RecipeManager.ServerDisplayInfo`; `.parent()` is the `RecipeHolder<?>` whose `id()` is `ResourceKey<Recipe<?>>` (source-read, `RecipeManager.getRecipeFromDisplay`).
- Check: `ServerRecipeBook.contains(ResourceKey<Recipe<?>> id)` = membership in the `known` identity set (source-read, `net/minecraft/stats/ServerRecipeBook.java`). Obtain via `ServerPlayer.getRecipeBook()`. This is already performed in `ServerGamePacketListenerImpl.handlePlaceRecipe` before the menu sees the recipe, so the menu inherits the guarantee. A mod calling `handlePlacement` on its own (tests, a custom payload route) must repeat it.
- Unlock sources unchanged: `ServerRecipeBook.addRecipes` (advancements, `/recipe give`); it fires `CriteriaTriggers.RECIPE_UNLOCKED`. Ticket 16 (advancement tree + recipe unlocks) therefore gates what the Press book shows.
- Client side: the book holds `RecipeDisplayEntry` (id, display, group, category, craftingRequirements) pushed by `ClientboundRecipeBookAddPacket`; the client never has a `Recipe`, only displays.

## 5. Recipe to the 9 ghost items (server, in `handlePlacement`)
- Real recipe available server-side: `recipe.value()` is a `Recipe<?>`; require `instanceof CraftingRecipe`. Client only has `ShapedCraftingRecipeDisplay(width, height, List<SlotDisplay> ingredients, result, craftingStation)` / `ShapelessCraftingRecipeDisplay(ingredients, result, station)` (source-read). Do exact-item filtering from the server `Recipe`, never from the display.
- Pattern: `recipe.placementInfo()` = `PlacementInfo { List<Ingredient> ingredients; IntList slotsToIngredientIndex }`. For shaped, `slotsToIngredientIndex` has `width*height` entries, `-1` for gaps, other entries index into the compacted `ingredients` list (`PlacementInfo.createFromOptionals`). Shapeless: `create(list)` with identity indices (source-read). `ShapedRecipe.getWidth()/getHeight()` exist; `getIngredients()` is `List<Optional<Ingredient>>` row-major (`@VisibleForTesting`). Mirror: `ShapedRecipePattern` keeps a `symmetrical` flag and `matches` tries the mirrored form too. The placement helper always uses the unmirrored layout.
- Lay-out helper: `net.minecraft.recipebook.PlaceRecipeHelper.placeRecipe(gridW, gridH, recipe, entries, Output(item, gridIndex, x, y))` is a public interface static (source-read). For a 3x3 grid shaped recipes are left-aligned, except a 1-wide recipe is centered in column 1 and a 1-high recipe in row 1 (`shouldCenterRecipe = recipeSize < gridSize/2.0F`). Use the same helper so Press ghosts look like vanilla table placement.
- Alternatives per slot: `Ingredient` wraps a `HolderSet<Item>` (tag or list). `Ingredient.items()` is `@Deprecated` in 26.4; use `acceptsItem(Holder<Item>)` / `test(ItemStack)`. Fabric `CustomIngredient` instances still present as `Ingredient`; component-sensitive ones are decided by `test(ItemStack)`, not by the item holder (inference from `fabric-recipe-api-v1` `IngredientMixin`/`FabricIngredient`, not deeply read).
- Vanilla alternative picking (source-read, `ServerPlaceRecipe.tryPlaceRecipe`): builds `StackedItemContents`, fills with `inventory.fillStackedContents` (+ `menu.fillCraftSlotsStackedContents`), then `canCraft(recipe, amount, itemsUsedPerIngredient::add)` yields one `Holder<Item>` per entry of `placementInfo().ingredients()` (multiset matching via `StackedContents.RecipePicker`). The caller maps `slotsToIngredientIndex` to grid slots. Reuse this verbatim for the Press: `StackedItemContents c = new StackedItemContents(); inventory.fillStackedContents(c); List<Holder<Item>> used = new ArrayList<>(); if (c.canCraft(recipe.value(), 1, used::add)) { ... set ghost slot to new ItemStack(used.get(idx)) }`. No inventory mutation at all: ghosts are copies, nothing is moved, which satisfies "not consumed".
- Gotcha (source-read, `Inventory.isUsableForCrafting`): stacks that are damaged, enchanted or have `CUSTOM_NAME` are excluded from `fillStackedContents`. A player holding only renamed items cannot fill. Vanilla behaviour; decide if the Press matches it (recommended yes).
- Failure path: vanilla returns `PLACE_GHOST_RECIPE` and clears the grid first when items are missing. For the Press return `NOTHING` (grid untouched) or `PLACE_GHOST_RECIPE` for a visual "you lack items" overlay without clearing; the overlay is client-only and drawn over the 9 ghost slots (`GhostSlots`, `CraftingRecipeBookComponent.fillGhostRecipe`).
- Hand placement: independent of the book. Override `AbstractContainerMenu.clicked(int slot, int button, ContainerInput, Player)` for the 9 ghost slots to copy the carried stack at count 1 or clear (signature checked: `public void clicked(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player)`). Also required for quick-move to skip ghost slots.

## 6. Recommendation
Ordered viable approaches:

| # | Approach | Mixin | Client code | Cost | Risk |
|---|----------|-------|-------------|------|------|
| 1 | `RecipeBookMenu` subclass, type `CRAFTING`, vanilla `AbstractRecipeBookScreen` + `RecipeBookComponent` subclass, `handlePlacement` writes ghosts | no | yes (screen, component, client entrypoint) | small-medium | low-medium: subclassing vanilla client classes breaks at compile time on version bumps, not silently; shared `CRAFTING` open/filter state |
| 2 | Plain ghost grid only (ticket fallback, hand-place via `clicked`) | no | screen only | small | none; loses book convenience |
| 3 | Custom widget + Fabric payload, server validates `ServerRecipeBook.contains` | no | yes, large | large | UX divergence, own widget upkeep |
| 4 | Custom `RecipeBookType` (class tweaker `extend-enum` + `RecipeBookSettings` mixin) | yes | yes | large | high: settings codec/persistence, `MatchException` on unpatched switches; not recommended |

Recommendation: do approach 1, keep approach 2 as the shipped floor it already is (hand placement is needed regardless). Model tier: **Sonnet 5.5 `high`** for ticket 10, because a pure vanilla-API route exists with no mixin, no unresolved hook, and all moving parts have verified signatures. Charter effect: feature map F4 can state "Mixins: none; client code: screen + recipe-book component (vanilla subclassing)". Ticket 09 (`Item Press + Printing Platen`, `medium`) should create the menu as a `RecipeBookMenu` from the start so ticket 10 only adds `handlePlacement`, the component, and tests; otherwise ticket 10 must refactor the menu base.

Follow-up tests for the implementer:
- Game test (server, can run): pure function `recipe -> 9 ghost Holder<Item>` over vanilla shaped (1x1, 1x3, 2x2, 3x3, mirrored non-symmetric), shapeless, and a tag-alternative recipe; assert position equals `PlaceRecipeHelper` output and that picked item is one the player holds.
- Game test: with a mock `ServerPlayer`, `player.getRecipeBook().add(key)` then call `menu.handlePlacement(...)`; assert ghosts set, player inventory unchanged (count/hash equal), second call with items removed leaves grid unchanged. Locked recipe: assert the unlock gate (add your own check in a service function so it is testable; the packet-level gate lives in `ServerGamePacketListenerImpl`).
- Game test: non-`CraftingRecipe` holder (e.g. a furnace recipe) rejected; special recipe never placed.
- Unverified-in-practice, so try: driving the real packet via `player.connection.handlePlaceRecipe(new ServerboundPlaceRecipePacket(containerId, displayId, false))` from a game test (needs a mock player with a connection; may not work).
- Manual client checklist (game tests cannot cover the book UI): open Press, toggle book, click recipe with and without items, shift-click, right-click overlay with multiple alternatives, filter "craftable only", search box, book open state shared with crafting table, window too narrow mode, recipe locked then unlocked via `/recipe give`, `/reload`, dedicated-server join.
- ArchUnit: client-only classes stay out of `core`; confirm content-layer client classes do not load on a dedicated server (`@Environment(CLIENT)` boundary; the jar is `environment: "*"`).

## Unverified
- Nothing was compiled or run. A throwaway `RecipeBookMenu` subclass opening in-game, and the client component rendering, are source-read only.
- Whether a mock `ServerPlayer` in a Fabric game test can drive `handlePlaceRecipe` through a real `ServerGamePacketListenerImpl`.
- Whether tier tags (`#plausiblyvanilla:platen_tier/<tier>`) are available client-side for filtering the book by platen; server-side rejection in `handlePlacement` is authoritative either way.
- How ticket 09 will register the screen (`MenuScreens.register` is private in 26.4; Fabric menu-api class tweaker exposes it for its own use; a mod-owned class tweaker or registry path is not verified here).
- Fabric `CustomIngredient` interaction with `Ingredient.acceptsItem`: only skimmed.
- Behavior of `ServerRecipeBook.loadUntrusted` admitting special recipes into `known`: read, not exercised.
- Enum extension docs were read on `docs.fabricmc.net`; the `extend-enum` directive was not run against `RecipeBookType`.
