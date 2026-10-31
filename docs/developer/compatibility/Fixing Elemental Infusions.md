# Fixing Elemental Infusions

::: tip
This compatibility layer only applies to mods! If you are a data pack developer, you may freely skip this page.
:::

From [Indirect Elemental Damage](../../guide/elements/Elemental%20Combat.md#indirect-elemental-damage), you may have seen that supported items that shoot projectiles or throws itself like the [Bow](https://minecraft.wiki/w/Bow), [Crossbow](https://minecraft.wiki/w/Crossbow) and [Trident](https://minecraft.wiki/w/Trident) will have their damage be infused with the same Element as the item, or the projectile if the item is uninfused and the projectile is.

From [Direct Elemental Damage](../../guide/elements/Elemental%20Combat.md#direct-elemental-damage), you may have seen that if damage is dealt directly, it would be infused with the same Element as the item.

If your mod adds an item that does this, does "direct" *indirect* or "indirect" *direct* elemental damage, you can test this by infusing the item with an Element and dealing damage with it.

When the damage isn't of the expected Element, that means that the elemental infusion isn't properly applied.

## Fixing projectile infusions

::: tip
If your projectile extends `ProjectileEntity` and not `PersistentProjectileEntity` (added in later versions of Minecraft), proceed with this section. Otherwise, you may opt to skip to the [next section](#automatic-projectile-infusions), which is more easier to implement integration-wise.
:::

### Manual projectile infusions

When you already have a projectile that extends `ProjectileEntity`, but not `PersistentProjectileEntity`, you may find it tedious to refactor the class to instead extend `PersistentProjectileEntity` to support Seven Elements, especially since you likely never considered Seven Elements during the creation of your projectile.

Fortunately, Seven Elements accounts for this, and already provides you the method to easily integrate your projectiles with its elemental infusion system while also allowing you to keep the inheritance under `ProjectileEntity`!

<br>

To fix projectile infusions not working, simply calling `sevenelements$setProjectileStack` on the created instance of `ProjectileEntity` with the projectile stack that has to be infused in order for the projectiles to be infused as well.

If the projectile was shot using some item, you should also call `sevenelements$setOriginStack` on the same created instance of `ProjectileEntity` with the origin stack.

Seven Elements handles saving and loading the elemental infusion, so you don't need to keep track of the origin stack in-between world saves.

Of course, if you want Seven Elements to be optional, the best way to do so is a conditional mixin that performs the calls to `sevenelements$setProjectileStack`, and optionally, `sevenelements$setOriginStack` when applicable.

### Automatic projectile infusions

In versions of Seven Elements for the later Minecraft versions, this will work out of the box **if** your custom projectile is a subclass of `PersistentProjectileEntity` **and** you used either the second or third constructor overload to create the entity:

```java
public abstract class PersistentProjectileEntity extends ProjectileEntity {
	protected PersistentProjectileEntity(EntityType<? extends PersistentProjectileEntity> type, double x, double y, double z, World world, ItemStack stack, @Nullable ItemStack weapon) {
		// ...
	}

	protected PersistentProjectileEntity(EntityType<? extends PersistentProjectileEntity> type, LivingEntity owner, World world, ItemStack stack, @Nullable ItemStack shotFrom) {
		// ...
	}
}
```

For the second overload, the origin stack will originate from the `@Nullable ItemStack weapon` argument and the projectile stack will originate from the `ItemStack stack` argument.

For the third overload, the infusion will originate from the `@Nullable ItemStack shotFrom` argument and the projectile stack will originate from the `ItemStack stack` argument.

## Other methods

Damage is only considered *indirect* **if** the `source` field is not the same as the `attacker` field in a `DamageSource`. If a `source` is not needed, simply set it as the attacker and infusions should work properly, assuming the `attacker` is set properly.

Likewise, damage is only considered *direct* **if** the `source` argument is the same as the `attacker` in a `DamageSource`. If you have an ability that summons something, like a tornado, AoE damage field, magic spells or other things, it would be best if you:
- a. Use the same method as indirect elemental damage: store the item used to summon the ability and use it to create the `ElementalDamageSource`, or
- b. Consider the ability as indirect and ignore item infusions directly.

This heavily depends on your use case: **a.** is best for "closely-linked abilities" (tornados, fields, etc.), while **b.** is best for a summoning-type ability seperate from the item ("summons to fight for you" type abilities, etc.). Of course, this isn't an absolute guide; the implementation is purely up to how **you**, as the mod developer, want it to be.