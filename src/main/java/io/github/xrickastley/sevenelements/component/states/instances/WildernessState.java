package io.github.xrickastley.sevenelements.component.states.instances;

import java.util.List;

import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateTypes;
import io.github.xrickastley.sevenelements.events.ModifyLootTableDrops;
import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents;
import io.github.xrickastley.sevenelements.events.ServerMobEntityEvents.Spawn;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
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
import net.minecraft.world.World;

public record WildernessState() implements BaseState<LivingEntity> {
	public static final Codec<WildernessState> CODEC = Codec.unit(WildernessState::new);
	public static final double MAX_HP_INCREASE = 1.00;
	public static final double ATTACK_INCREASE = 0.25;
	public static final double SPEED_DECREASE = -0.25;
	public static final Identifier MAX_HEALTH_MODIFIER_ID = SevenElements.identifier("wilderness/max_hp_increase");
	public static final Identifier ATTACK_DAMAGE_MODIFIER_ID = SevenElements.identifier("wilderness/attack_increase");
	public static final Identifier MOVEMENT_SPEED_MODIFIER_ID = SevenElements.identifier("wilderness/speed_decrease");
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
			|| world.getMoonPhase() != 0 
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
			.getRegistryManager()
			.getOptionalWrapper(RegistryKeys.LOOT_TABLE)
			.flatMap(wrapper -> wrapper.getOptional(RegistryKey.of(RegistryKeys.LOOT_TABLE, WildernessState.LOOT_TABLE_ID)))
			.map(RegistryEntry::value)
			.ifPresent(lootTable -> lootTable.generateUnprocessedLoot(context, drops::add));
	}

	public boolean isTrulyDead(Entity entity) {
		return entity instanceof final LivingEntity livingEntity
			&& livingEntity.getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH) <= 1;
	}

	@Override
	public void onSet(LivingEntity owner) {
		final EntityAttributeInstance instance = owner.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);

		if (instance.hasModifier(WildernessState.MAX_HEALTH_MODIFIER_ID))
			return;

		final float healthRatio = owner.getHealth() / owner.getMaxHealth();

		instance.addPersistentModifier(
			new EntityAttributeModifier(WildernessState.MAX_HEALTH_MODIFIER_ID, WildernessState.MAX_HP_INCREASE, Operation.ADD_MULTIPLIED_BASE)
		);

		owner.setHealth(healthRatio * owner.getMaxHealth());

		owner
			.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE)
			.addPersistentModifier(new EntityAttributeModifier(WildernessState.ATTACK_DAMAGE_MODIFIER_ID, WildernessState.ATTACK_INCREASE, Operation.ADD_MULTIPLIED_TOTAL));

		owner
			.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)
			.addPersistentModifier(new EntityAttributeModifier(WildernessState.MOVEMENT_SPEED_MODIFIER_ID, WildernessState.SPEED_DECREASE, Operation.ADD_MULTIPLIED_TOTAL));
	}

	@Override
	public void onRemove(LivingEntity owner) {
		owner
			.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
			.removeModifier(WildernessState.MAX_HEALTH_MODIFIER_ID);

		owner
			.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE)
			.removeModifier(WildernessState.ATTACK_DAMAGE_MODIFIER_ID);

		owner
			.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)
			.removeModifier(WildernessState.MOVEMENT_SPEED_MODIFIER_ID);

		owner
			.sevenelements$getSpecialStates()
			.set(StateTypes.MOONLIGHT_PURIFICATION, null);

		owner
			.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
			.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
	}

	@Override
	public void clientTick(LivingEntity owner) {
		final Box box = owner.getBoundingBox();
		final Vec3d pos = owner.getPos().add(WildernessState.PARTICLE_POSITION.multiply(box.getLengthX(), box.getLengthY(), box.getLengthZ()));
		final World world = owner.getWorld();

		for (int i = 0; i < WildernessState.PARTICLE_COUNT; ++i) {
			double randX = random.nextGaussian() * WildernessState.PARTICLE_DELTA.x;
			double randY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_DELTA.y);
			double randZ = random.nextGaussian() * WildernessState.PARTICLE_DELTA.z;
			double velX = random.nextGaussian() * WildernessState.PARTICLE_SPEED;
			double velY = Math.abs(random.nextGaussian() * WildernessState.PARTICLE_SPEED * 4);
			double velZ = random.nextGaussian() * WildernessState.PARTICLE_SPEED;

			world.addParticle(SevenElementsParticleTypes.WILDERNESS_FLAME.getType(), false, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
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
