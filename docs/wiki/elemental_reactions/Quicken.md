---
prev:
    text: 'Elemental Reactions'
    link: '/guide/elements/Elemental_Reactions'
---

# Quicken

<Infobox imageSrc="https://static.wikia.nocookie.net/gensin-impact/images/2/24/Reaction_Catalyze.png">
	<InfoEntry type="seven-elements:description">Elements that trigger Quicken <br> (Electro and Dendro)</InfoEntry>
</Infobox>

**Quicken** is the [Elemental Reaction](../../guide/elements/Elemental%20Reactions.md) triggered when <span class="dendro">**Dendro**</span> is applied onto an entity already affected by <span class="electro">**Electro**</span> or vice versa.

Quicken by itself deals **no damage**. Instead, it applies a <span class="quicken">**Quicken**</span> aura onto the target that decays over time.

Further attacks that inflict <span class="dendro">**Dendro**</span> or <span class="electro">**Electro**</span> on a target affected by the Quicken Aura will trigger the **Spread** or **Aggravate** reaction respectively, granting the attack a Flat DMG Bonus. Dendro attacks receive a greater DMG Bonus than Electro attacks. Triggering Spread and Aggravate does not consume the Quicken Aura.

Inflicting <span class="pyro">**Pyro**</span> or <span class="hydro">**Hydro**</span> on a Quicken Aura will consume it to trigger [Burning](./Burning.md) or [Bloom](./Bloom.md) respectively.

<TableOfContents/>

## Duration

::: note
*Main page: [Elemental Gauge Theory § Quicken](../../guide/elements/Elemental%20Gauge%20Theory.md#Quicken)*
:::

$$
\text{Duration (Seconds)}_\text{Quicken Aura} = \text{Gauge}_\text{Quicken Aura} \times 5 + 6
$$

## Damage Bonus

::: note
*Main article: [Damage § Additive Damage Bonus](../misc/Damage.md#additive-damage-bonus)*
:::

::: note
*See also: [Damage § Additive Base DMG Bonus](../misc/Damage.md#additive-base-dmg-bonus)*
:::

The Spread and Aggravate reactions add an additive Base DMG Bonus to the attack that triggered the reaction.

The Base DMG Bonus is calculated as:

- For <span class="electro">**Aggravate**</span>, $1.15 \times \text{Level Multiplier}$.
- For <span class="dendro">**Spread**</span>, $1.25 \times \text{Level Multiplier}$.

The Base DMG Bonus will then be multiplied by the reaction multipliers provided by Elemental Mastery and the respective DMG Bonus% attribute of the reaction, which stack additively, before finally being inserted into the damage calculation of the attack that triggered the reaction and will be further affected by DMG Bonuses, CRIT DMG, DEF and RES.

## Preview

<custom-video src="../.media/elemental_reactions/quicken.mp4" controls />

## Data values

Reaction Coefficient (Spread): **1.25**  
Reaction Coefficient (Aggravate): **1.15**  
Reaction ID: `seven-elements:quicken`  
Reaction ID: `seven-elements:spread`  
Reaction ID: `seven-elements:aggravate`  