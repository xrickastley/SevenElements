package io.github.xrickastley.sevenelements.component.states.instances;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import java.util.List;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateTypes;
import io.github.xrickastley.sevenelements.events.ModifyLootTableDrops;
import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents.Spawn;
import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record WildernessState() implements BaseState<LivingEntity> {
	public static final Codec<WildernessState> CODEC = MapCodec.unitCodec(WildernessState::new);
	public static final AttributeModifier MAX_HEALTH_MODIFIER = new AttributeModifier(SevenElements.identifier("wilderness/max_hp_increase"), 1.00, Operation.ADD_MULTIPLIED_BASE);
	public static final AttributeModifier ATTACK_DAMAGE_MODIFIER = new AttributeModifier(SevenElements.identifier("wilderness/attack_increase"), 0.25, Operation.ADD_MULTIPLIED_TOTAL);
	public static final AttributeModifier MOVEMENT_SPEED_MODIFIER = new AttributeModifier(SevenElements.identifier("wilderness/speed_decrease"), -0.25, Operation.ADD_MULTIPLIED_TOTAL);
	public static final Identifier LOOT_TABLE_ID = SevenElements.identifier("entities/special/wilderness");
	private static final double STATE_CHANCE = 0.025;
	private static final int PARTICLE_COUNT = 2;
	private static final Vec3 PARTICLE_POSITION = new Vec3(0, 0.825, 0);
	private static final Vec3 PARTICLE_DELTA = new Vec3(0.01, 0.50, 0.01);
	private static final double PARTICLE_SPEED = 0.00625;
	private static final RandomSource random = RandomSource.create();

	private static void onMobSpawn(Mob mob, ServerLevel world, Spawn.Context context) {
		if (
			!context.isSpawnReason(EntitySpawnReason.NATURAL)
			|| !world.canSeeSky(mob.blockPosition())
			|| world.environmentAttributes().getDimensionValue(EnvironmentAttributes.MOON_PHASE) != MoonPhase.NEW_MOON
			|| !world.isDarkOutside()
			|| !mob.getType().is(SevenElementsEntityTypeTags.CAN_BE_WILDERNESS)
		) return;

		final double random = world.getRandom().nextDouble();

		if (random < WildernessState.STATE_CHANCE)
			mob.sevenelements$getSpecialStates().set(StateTypes.WILDERNESS, new WildernessState());
	}

	private static void modifyLootTableDrops(Holder<LootTable> entry, LootContext context, List<ItemStack> drops) {
		final Entity mob = context.getOptionalParameter(LootContextParams.THIS_ENTITY);

		if (mob == null || !mob.sevenelements$getSpecialStates().contains(StateTypes.WILDERNESS) || entry.is(WildernessState.LOOT_TABLE_ID))
			return;

		context
			.getLevel()
			.getServer()
			.reloadableRegistries()
			.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, WildernessState.LOOT_TABLE_ID))
			.getRandomItemsRaw(context, drops::add);
	}

	public boolean isTrulyDead(Entity entity) {
		return entity instanceof final LivingEntity livingEntity
			&& livingEntity.getAttributeValue(Attributes.MAX_HEALTH) <= 1;
	}

	@Override
	public void onSet(LivingEntity owner) {
		final AttributeInstance instance = owner.getAttribute(Attributes.MAX_HEALTH);

		if (instance.hasModifier(WildernessState.MAX_HEALTH_MODIFIER.id()))
			return;

		final float healthRatio = owner.getHealth() / owner.getMaxHealth();

		instance.addPermanentModifier(WildernessState.MAX_HEALTH_MODIFIER);

		owner.setHealth(healthRatio * owner.getMaxHealth());

		owner
			.getAttribute(Attributes.ATTACK_DAMAGE)
			.addPermanentModifier(WildernessState.ATTACK_DAMAGE_MODIFIER);

		owner
			.getAttribute(Attributes.MOVEMENT_SPEED)
			.addPermanentModifier(WildernessState.MOVEMENT_SPEED_MODIFIER);
	}

	@Override
	public void onRemove(LivingEntity owner) {
		owner
			.getAttribute(Attributes.MAX_HEALTH)
			.removeModifier(WildernessState.MAX_HEALTH_MODIFIER);

		owner
			.getAttribute(Attributes.ATTACK_DAMAGE)
			.removeModifier(WildernessState.ATTACK_DAMAGE_MODIFIER);

		owner
			.getAttribute(Attributes.MOVEMENT_SPEED)
			.removeModifier(WildernessState.MOVEMENT_SPEED_MODIFIER);

		owner
			.sevenelements$getSpecialStates()
			.set(StateTypes.MOONLIGHT_PURIFICATION, null);

		owner
			.getAttribute(Attributes.MAX_HEALTH)
			.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
	}

	@Override
	public void clientTick(LivingEntity owner) {
		final AABB box = owner.getBoundingBox();
		final Vec3 pos = owner.position().add(WildernessState.PARTICLE_POSITION.multiply(box.getXsize(), box.getYsize(), box.getZsize()));
		final Level world = owner.level();

		for (int i = 0; i < WildernessState.PARTICLE_COUNT; ++i) {
			double randX = random.nextGaussian() * WildernessState.PARTICLE_DELTA.x;
			double randY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_DELTA.y);
			double randZ = random.nextGaussian() * WildernessState.PARTICLE_DELTA.z;
			double velX = random.nextGaussian() * WildernessState.PARTICLE_SPEED;
			double velY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_SPEED * 4);
			double velZ = random.nextGaussian() * WildernessState.PARTICLE_SPEED;

			world.addParticle(SevenElementsParticleTypes.WILDERNESS_FLAME.getType(), false, true, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
		}
	}

	@Override
	public void serverTick(LivingEntity owner) {
		if (
			owner.getHealth() <= 0
			&& !owner.sevenelements$getSpecialStates().contains(StateTypes.MOONLIGHT_PURIFICATION)
		) {
			MoonlightPurificationState.apply(owner, false);
		}
	}

	static {
		ServerMobEntityEvents.SPAWN.register(WildernessState::onMobSpawn);
		ModifyLootTableDrops.EVENT.register(WildernessState::modifyLootTableDrops);
	}
}
