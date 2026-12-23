# Seven Elements Changelog

This page serves as the changelog for Seven Elements, to be mainly used by addon developers or for reference, as the formatting for the changelog on Modrinth is quite ambigious and sometimes, hard to follow considering the multiple versions uploaded.

When referring to changes made to specific version or version ranges of Minecraft, they will follow Fabric's [Semantic Versioning](https://docs.fabricmc.net/develop/loader/fabric-mod-json#semantic-versioning) format, which is prepended to the change in question.

::: tip
A version number: `x.y.z`, will be inclusive of its LTS version number: `x.y.z+1-LTS.v`, unless said LTS version number exists as a separate version number listed in this changelog.
:::

## Version 2.0 - Song of the Welkin Moon: Lunar Reaction Update

::: warning
Multiple deprecations and breaking changes to Elemental Reactions and the general Seven Elements public API have been made in this version.

For a more in-depth developer changelog to this version of Seven Elements, refer to [this page](./changelog/Version%202.0.md).
:::

### Version 2.0.1

::: shift
#### Fixes
- Fixed Elements Reborn advancement triggering abnormally.

#### Changes
- [**≥26.4**] Frostbites can now be Wilderness mobs
- [**≥26.4**] Frostbites now do Cryo DMG.
- [**≥26.4**] Ice Balls now have innate Cryo infusion.
:::

### Version 2.0.0

::: shift
#### Additions
- Added Lunar Reactions.
	- Lunar-Charged
	- Lunar-Bloom
	- Lunar-Crystallize
- Added Elemental Attributes.
	- `seven-elements:moonsign`
- Added Moonfruit Core.
- Added Moondrift Formation entity.
- Added Moondrift Rock entity.
- Added Reaction DMG Bonus% and Elevation attributes.
	- `seven-elements:melt_dmg_bonus`
	- `seven-elements:vaporize_dmg_bonus`
	- `seven-elements:electro-charged_dmg_bonus`
	- `seven-elements:overloaded_dmg_bonus`
	- `seven-elements:superconduct_dmg_bonus`
	- `seven-elements:shatter_dmg_bonus`
	- `seven-elements:spread_dmg_bonus`
	- `seven-elements:aggravate_dmg_bonus`
	- `seven-elements:burning_dmg_bonus`
	- `seven-elements:bloom_dmg_bonus`
	- `seven-elements:swirl_dmg_bonus`
	- `seven-elements:hyperbloom_dmg_bonus`
	- `seven-elements:burgeon_dmg_bonus`
	- `seven-elements:lunar_reaction_dmg_bonus`
	- `seven-elements:lunar-charged_dmg_bonus`
	- `seven-elements:lunar-bloom_dmg_bonus`
	- `seven-elements:lunar-crystallize_dmg_bonus`
	- `seven-elements:elevation`
- Added innate infusions via item tags ([#18](https://github.com/xrickastley/SevenElements/issues/18))
- Added support for teammates and scoreboard teams.

#### Fixes
- Fixed `/tick freeze` not working for world text.
- Fixed DMG dealt by the Superconduct Elemental Reaction.
- Fixed instances where, under certain circumstances, Shatter would trigger abnormally.
- Fixed instances where, under certain circumstances, Spread and Aggravate would not trigger.
- Fixed Critical DMG applying before Base Phase `DamageModifyingReaction`s.
- Fixed critical arrows not displaying critical damage.
- Fixed boss bars not retaining their entities.
- Fixed targetting radius for the Superconduct Elemental Reaction.
- Fixed desynced state for client-sided Dendro Cores.
- Fixed infused Crossbows not applying infusions to shot Firework Rockets.
- [**≤1.20.1**] Fixed elemental infusion screen background being translucent.
- [**≤1.21.4**] Fixed element rendering.
- [**≥1.21.2**] Fixed Frozen removing the underlying Freeze effect when using a Totem of Undying.
- [**≥1.21.4**] Fixed abnormal texturing of elemental glints.

#### Changes
- Renamed various registry tags
	- Damage type tags
		- `seven-elements:has_pyro_infusion` -> `seven-elements:elemental_damage/pyro`
		- `seven-elements:has_hydro_infusion` -> `seven-elements:elemental_damage/hydro`
		- `seven-elements:has_anemo_infusion` -> `seven-elements:elemental_damage/anemo`
		- `seven-elements:has_electro_infusion` -> `seven-elements:elemental_damage/electro`
		- `seven-elements:has_dendro_infusion` -> `seven-elements:elemental_damage/dendro`
		- `seven-elements:has_cryo_infusion` -> `seven-elements:elemental_damage/cryo`
		- `seven-elements:has_geo_infusion` -> `seven-elements:elemental_damage/geo`
	- Entity type tags
		- `seven-elements:deals_pyro_damage` -> `seven-elements:deals_elemental_damage/pyro`
		- `seven-elements:deals_hydro_damage` -> `seven-elements:deals_elemental_damage/hydro`
		- `seven-elements:deals_anemo_damage` -> `seven-elements:deals_elemental_damage/anemo`
		- `seven-elements:deals_electro_damage` -> `seven-elements:deals_elemental_damage/electro`
		- `seven-elements:deals_dendro_damage` -> `seven-elements:deals_elemental_damage/dendro`
		- `seven-elements:deals_cryo_damage` -> `seven-elements:deals_elemental_damage/cryo`
		- `seven-elements:deals_geo_damage` -> `seven-elements:deals_elemental_damage/geo`
- Renamed Elemental Reaction IDs
	- `seven-elements:melt_cryo` -> `seven-elements:melt/cryo`
	- `seven-elements:melt_pyro-cryo` -> `seven-elements:melt/pyro/cryo`
	- `seven-elements:melt_pyro-frozen` -> `seven-elements:melt/pyro/frozen`
	- `seven-elements:vaporize_hydro` -> `seven-elements:vaporize/hydro`
	- `seven-elements:vaporize_pyro` -> `seven-elements:vaporize/pyro`
	- `seven-elements:superconduct_frozen` -> `seven-elements:superconduct/frozen`
	- `seven-elements:shatter_geo` -> `seven-elements:shatter/geo`
	- `seven-elements:shatter_heavy` -> `seven-elements:shatter/heavy`
	- `seven-elements:burning_quicken` -> `seven-elements:burning/quicken`
	- `seven-elements:bloom_dendro` -> `seven-elements:bloom/dendro`
	- `seven-elements:bloom_hydro` -> `seven-elements:bloom/hydro`
	- `seven-elements:bloom_quicken` -> `seven-elements:bloom/quicken`
	- `seven-elements:swirl_pyro` -> `seven-elements:swirl/pyro`
	- `seven-elements:swirl_hydro` -> `seven-elements:swirl/hydro`
	- `seven-elements:swirl_electro` -> `seven-elements:swirl/electro`
	- `seven-elements:swirl_cryo` -> `seven-elements:swirl/cryo`
	- `seven-elements:swirl_frozen` -> `seven-elements:swirl/frozen`
	- `seven-elements:crystallize_pyro` -> `seven-elements:crystallize/pyro`
	- `seven-elements:crystallize_hydro` -> `seven-elements:crystallize/hydro`
	- `seven-elements:crystallize_electro` -> `seven-elements:crystallize/electro`
	- `seven-elements:crystallize_cryo` -> `seven-elements:crystallize/cryo`
	- `seven-elements:crystallize_frozen` -> `seven-elements:crystallize/frozen`
- Changed text rendering for Elemental Reactions and DMG.
- Modified initial Dendro Core rendering.
- Improved implementation for `InfusableProjectile` ([#18](https://github.com/xrickastley/SevenElements/issues/18))
- Reorganized order for damage modifiers.
- Shatter can now be triggered by blunt damage sources.
- Added `seven-elements` identifier to entity subcommands of `/bossbar`.
- DMG dealt by Arrow-induced TNT Minecart explosions can now display critical damage.
- Reorganized recipe advancements.
- Updated command syntax for `/element`.
- Updated format translation keys.
- Changed textures for Element-specific enchantment glints.
- Changed default config values for text-related settings.
- Removed LTS system.
:::

## Version 1.1: Attunement Update

::: warning
With the introduction of the Elemental Mastery attribute, `SevenElements.getLevelMultiplier()` and `ElementalReaction.getLevelMultiplier()` are both deprecated. You will now need an instance of `ElementalReaction` to properly calculate reaction damage, done via `ElementalReaction#getReactionStrength()`.

For a more in-depth developer changelog to this version of Seven Elements, refer to [this page](./changelog/Version%201.1.md).
:::

### Version 1.1.0

::: shift
#### Additions
- Added elemental attunement.
- Added new items.
	- `seven-elements:elemental_rune`
	- `seven-elements:elemental_attunement_smithing_template`
	- `seven-elements:pyro_attunement_smithing_template`
	- `seven-elements:hydro_attunement_smithing_template`
	- `seven-elements:anemo_attunement_smithing_template`
	- `seven-elements:electro_attunement_smithing_template`
	- `seven-elements:dendro_attunement_smithing_template`
	- `seven-elements:cryo_attunement_smithing_template`
	- `seven-elements:geo_attunement_smithing_template`
- Added advancement criterions.
	- `seven-elements:reaction_triggered`
	- `seven-elements:perform_attunement`
- Added new attributes.
	- `seven-elements:elemental_mastery`
	- `seven-elements:critical_rate`
	- `seven-elements:critical_damage`
	- `seven-elements:shield_strength`
- Added new recipes and recipe advancements.
- Added new advancements.
- Added subtitles.
- Added new game rule.
	- `pyroDoesFireEffects` / `seven-elements:pyro_does_fire_effects`
- Added uninfusing to the Infusion Table. ([#8](https://github.com/xrickastley/SevenElements/issues/8))

#### Fixes
- Fixed `electroFromLightning` gamerule implementation ([#11](https://github.com/xrickastley/SevenElements/issues/11))
- Fixed `pyroFromFire` gamerule implementation ([#13](https://github.com/xrickastley/SevenElements/issues/13))
- Fixed `seven-elements:elemental_infusion` advancement criterion.
- Fixed not being able to hit entities that take 0 DMG.
- Fixed Elemental DMG Bonus attributes applying.
- Fixed invalid elements being able to be applied as attunements.
- Fixed damage origin for Electro-Charged and Burning ticks.
- Fixed Frozen Crystallize not giving the Cryo Crystallize Shield.
- Fixed command errors and message formatting for `/element`.
- Fixed modifying item name via Anvil for infused items.
- Fixed elemental infusion screen background being too dark.
- [**~1.20**] Fixed thrown Tridents not applying their elemental infusions on hit.
- [**≥1.21.5**] Fixed element rendering.
- [**≥1.21.5**] Fixed possible error when upgrading a world from previous Minecraft versions.

#### Changes
- Enhanced various advancements.
- Increased minimum and maximum values for Elemental DMG Bonus% and RES% attributes.
- Changed DMG calculations for Elemental Reactions due to Elemental Mastery.
- Enhanced elemental infusion screen.
- Pyro-infused Projectiles can now apply Fire effects.
- Frozen is now stricter with disabling actions.
- Shot projectiles can use their infusion when possible.
- Infused items now display a static glint of their element.
:::

## Version 1.0: Release

### Version 1.0.6

::: shift
#### Additions
- Added `/element infusion apply <target> random command`. ([#10](https://github.com/xrickastley/SevenElements/issues/10))
- Added a game rule for the Overloaded Elemental Reaction creating Fire. ([#12](https://github.com/xrickastley/SevenElements/issues/12))
- Added initial groundwork for the Attunement system. (coming in a future update...)
- Added ZH-CN localization for all versions of Seven Elements.

#### Fixes
- Fixed Elemental DMG Bonus attributes applying.

#### Changes
- [**≥1.21**] Breezes now deal Anemo DMG
:::

### Version 1.0.5

:::shift
#### Additions
- [**26.1+patch.1**] Added ZH-CN localization.

#### Fixes
- Fixed Sprawling Shots visually disappearing client-side.
- Fixed Sprawling Shots targetting Creative Mode players.
- Fixed elements and ICDs persisting after death.
- [**~1.20**] Fixed data pack folder names. ([#6](https://github.com/xrickastley/SevenElements/issues/6))
- [**≥1.21.5**] Fixed possible memory leaks caused by repeated/unclosed BufferAllocator instances.
- [**1.21.11+patch.1**] Fixed crash upon attempting to pierce with a Spear without an elemental infusion.

#### Changes
- Optimized Sprawling Shot homing trajectory when close to the target.
- Rephrased death messages.
- Changed `overloadedBlockDestruction` to have a default value of `false`.
:::

### Version 1.0.4

::: shift
#### Fixes
- Fixed crits possibly not being registered visually.
- Fixed Swirl (Frozen) triggering abnormally.
- Fixed command message errors and argument parsing.

#### Changes
- Removed `.sevenelements` from the maven_group.
:::

### Version 1.0.3

::: shift
#### Fixes
- Fixed crash when spawning Ender Dragon in a non-end dimension. ([#4](https://github.com/xrickastley/SevenElements/issues/4))
- [**≥1.21.5**] Fixed Hydro applying abnormally in comparison to previous versions.
- [**≥1.21.9**] Fixed element icons rendering through blocks.
:::

### Version 1.0.3-LTS.1

::: shift
#### Additions
- Added compatibility with Spell Power and More RPG Classes. ([#2](https://github.com/xrickastley/SevenElements/issues/2))
- [**1.20.1**] Added Sinytra Connector compatibility. ([#3](https://github.com/xrickastley/SevenElements/issues/3))
:::

### Version 1.0.2

::: shift
#### Fixes
- Fixed issue when trying to summon Crystallize Shards via the `/summon` command.
- Fixed broken contact links in `fabric.mod.json`.

#### Additions
- Added item tag translations.
:::

### Version 1.0.1

::: shift
#### Fixes
- Fixed entity context in `/element infuse` command.
:::