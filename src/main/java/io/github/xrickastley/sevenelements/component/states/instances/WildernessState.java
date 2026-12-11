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

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.MoonPhase;
import net.minecraft.world.World;
import net.minecraft.world.attribute.EnvironmentAttributes;

public record WildernessState() implements BaseState<LivingEntity> {
	public static final Codec<WildernessState> CODEC = MapCodec.unitCodec(WildernessState::new);
	public static final EntityAttributeModifier MAX_HEALTH_MODIFIER = new EntityAttributeModifier(SevenElements.identifier("wilderness/max_hp_increase"), 1.00, Operation.ADD_MULTIPLIED_BASE);
	public static final EntityAttributeModifier ATTACK_DAMAGE_MODIFIER = new EntityAttributeModifier(SevenElements.identifier("wilderness/attack_increase"), 0.25, Operation.ADD_MULTIPLIED_TOTAL);
	public static final EntityAttributeModifier MOVEMENT_SPEED_MODIFIER = new EntityAttributeModifier(SevenElements.identifier("wilderness/speed_decrease"), -0.25, Operation.ADD_MULTIPLIED_TOTAL);
	public static final Identifier LOOT_TABLE_ID = SevenElements.identifier("entities/special/wilderness");
	private static final double STATE_CHANCE = 0.025;
	private static final int PARTICLE_COUNT = 2;
	private static final Vec3d PARTICLE_POSITION = new Vec3d(0, 0.825, 0);
	private static final Vec3d PARTICLE_DELTA = new Vec3d(0.01, 0.50, 0.01);
	private static final double PARTICLE_SPEED = 0.00625;
	private static final Random random = Random.create();

	private static void onMobSpawn(MobEntity mob, ServerWorld world, Spawn.Context context) {
		if (
			!context.isSpawnReason(SpawnReason.NATURAL)
			|| !world.isSkyVisible(mob.getBlockPos())
			|| world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.MOON_PHASE_VISUAL) != MoonPhase.NEW_MOON
			|| !world.isNight()
			|| !mob.getType().isIn(SevenElementsEntityTypeTags.CAN_BE_WILDERNESS)
		) return;

		final double random = world.getRandom().nextDouble();

		if (random < WildernessState.STATE_CHANCE)
			mob.sevenelements$getSpecialStates().set(StateTypes.WILDERNESS, new WildernessState());
	}

	private static void modifyLootTableDrops(RegistryEntry<LootTable> entry, LootContext context, List<ItemStack> drops) {
		final Entity mob = context.get(LootContextParameters.THIS_ENTITY);

		if (mob == null || !mob.sevenelements$getSpecialStates().contains(StateTypes.WILDERNESS) || entry.matchesId(WildernessState.LOOT_TABLE_ID))
			return;

		context
			.getWorld()
			.getServer()
			.getReloadableRegistries()
			.getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, WildernessState.LOOT_TABLE_ID))
			.generateUnprocessedLoot(context, drops::add);
	}

	public boolean isTrulyDead(Entity entity) {
		return entity instanceof final LivingEntity livingEntity
			&& livingEntity.getAttributeValue(EntityAttributes.MAX_HEALTH) <= 1;
	}

	@Override
	public void onSet(LivingEntity owner) {
		final EntityAttributeInstance instance = owner.getAttributeInstance(EntityAttributes.MAX_HEALTH);

		if (instance.hasModifier(WildernessState.MAX_HEALTH_MODIFIER.id()))
			return;

		final float healthRatio = owner.getHealth() / owner.getMaxHealth();

		instance.addPersistentModifier(WildernessState.MAX_HEALTH_MODIFIER);

		owner.setHealth(healthRatio * owner.getMaxHealth());

		owner
			.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE)
			.addPersistentModifier(WildernessState.ATTACK_DAMAGE_MODIFIER);

		owner
			.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)
			.addPersistentModifier(WildernessState.MOVEMENT_SPEED_MODIFIER);
	}

	@Override
	public void onRemove(LivingEntity owner) {
		owner
			.getAttributeInstance(EntityAttributes.MAX_HEALTH)
			.removeModifier(WildernessState.MAX_HEALTH_MODIFIER);

		owner
			.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE)
			.removeModifier(WildernessState.ATTACK_DAMAGE_MODIFIER);

		owner
			.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)
			.removeModifier(WildernessState.MOVEMENT_SPEED_MODIFIER);

		owner
			.sevenelements$getSpecialStates()
			.set(StateTypes.MOONLIGHT_PURIFICATION, null);

		owner
			.getAttributeInstance(EntityAttributes.MAX_HEALTH)
			.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
	}

	@Override
	public void clientTick(LivingEntity owner) {
		final Box box = owner.getBoundingBox();
		final Vec3d pos = owner.getEntityPos().add(WildernessState.PARTICLE_POSITION.multiply(box.getLengthX(), box.getLengthY(), box.getLengthZ()));
		final World world = owner.getEntityWorld();

		for (int i = 0; i < WildernessState.PARTICLE_COUNT; ++i) {
			double randX = random.nextGaussian() * WildernessState.PARTICLE_DELTA.x;
			double randY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_DELTA.y);
			double randZ = random.nextGaussian() * WildernessState.PARTICLE_DELTA.z;
			double velX = random.nextGaussian() * WildernessState.PARTICLE_SPEED;
			double velY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_SPEED * 4);
			double velZ = random.nextGaussian() * WildernessState.PARTICLE_SPEED;

			world.addParticleClient(SevenElementsParticleTypes.WILDERNESS_FLAME.getType(), false, true, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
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
