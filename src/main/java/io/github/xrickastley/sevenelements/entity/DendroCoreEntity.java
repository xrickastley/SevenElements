package io.github.xrickastley.sevenelements.entity;

import com.mojang.serialization.Codec;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction.SpecialReactionStrengthContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.entity.util.EntityUtils;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.codecs.EnumCodec;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

// Should technically extend Entity, but extends LivingEntity instead since reactions are triggerable on it.
public final class DendroCoreEntity extends SevenElementsLivingEntity {
	private static final int MAX_DURATION = 120;
	private static final double SPRAWLING_SHOT_SPEED = 0.75;
	private static final double SPRAWLING_SHOT_GRAVITY = -0.05;
	private static final double SPRAWLING_SHOT_RADIUS = 24;
	private static final int SPRAWLING_SHOT_DELAY = 6;
	private static final double DENDRO_CORES_IN_RADIUS = 64;

	private static final EntityDataAccessor<Type> TYPE = SynchedEntityData.defineId(DendroCoreEntity.class, Type.DATA_HANDLER);
	private static final EntityDataAccessor<Boolean> IS_MOONFRUIT = SynchedEntityData.defineId(DendroCoreEntity.class, EntityDataSerializers.BOOLEAN);

	private SortedSet<UUID> owners;
	private @Nullable UUID target;
	private boolean exploded = false;
	private int hyperbloomAge = 0;
	private int curTicksInHitbox = 0;
	private boolean direct = false;

	public DendroCoreEntity(EntityType<? extends LivingEntity> entityType, Level world) {
		this(entityType, world, null);
	}

	public DendroCoreEntity(EntityType<? extends LivingEntity> entityType, Level world, @Nullable LivingEntity owner) {
		super(entityType, world);

		this.owners = new ObjectLinkedOpenHashSet<>();

		if (owner != null)
			this.owners.add(owner.getUUID());
	}

	public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createDendroCoreAttributes() {
		return LivingEntity.createLivingAttributes()
			.add(Attributes.MAX_HEALTH, 1);
	}

	private boolean isDendroCoreType(DendroCoreEntity.Type type) {
		return this.getDendroCoreType() == type;
	}

	private DendroCoreEntity.Type getDendroCoreType() {
		return this.getEntityData().get(DendroCoreEntity.TYPE);
	}

	private void setDendroCoreType(DendroCoreEntity.Type type) {
		this.getEntityData().set(DendroCoreEntity.TYPE, type);
	}

	@Override
	public int getMaxDuration() {
		return DendroCoreEntity.MAX_DURATION;
	}

	public DendroCoreEntity setOwner(@Nullable LivingEntity owner) {
		this.owners = new ObjectLinkedOpenHashSet<>();

		if (owner != null)
			this.owners.add(owner.getUUID());

		return this;
	}

	public DendroCoreEntity addOwner(@Nullable LivingEntity owner) {
		if (owner != null)
			this.owners.add(owner.getUUID());

		return this;
	}

	public void setAsHyperbloom() {
		if (!this.isDendroCoreType(Type.NORMAL)) throw new IllegalStateException("This DendroCoreEntity has already been transformed! Type: " + this.getDendroCoreType());

		this.setDendroCoreType(Type.HYPERBLOOM);
		this.hyperbloomAge = this.tickCount;
		this.noPhysics = true;
		this.setNoGravity(true);

		final @Nullable LivingEntity target = ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this, DendroCoreEntity.SPRAWLING_SHOT_RADIUS)
			.onlyValid()
			.ignored(this.getRecentOwner(), this.getOwners())
			.prioritize(Comparator.comparing(e -> e.distanceToSqr(this)))
			.stream()
			.findFirst()
			.orElse(null);

		if (target == null) return;

		this.target = target.getUUID();
	}

	public void setAsBurgeon() {
		if (this.level().isClientSide()) return;

		if (!this.isDendroCoreType(Type.NORMAL)) throw new IllegalStateException("This DendroCoreEntity has already been transformed! Type: " + this.getDendroCoreType());

		this.setDendroCoreType(Type.BURGEON);
		this.explode(ElementalReactions.BURGEON);
	}

	public boolean isNormal() {
		return this.isDendroCoreType(Type.NORMAL);
	}

	public boolean isHyperbloom() {
		return this.isDendroCoreType(Type.HYPERBLOOM);
	}

	public boolean isBurgeon() {
		return this.isDendroCoreType(Type.BURGEON);
	}

	public boolean isMoonfruit() {
		return this.getEntityData().get(DendroCoreEntity.IS_MOONFRUIT);
	}

	@Override
	protected void defineSynchedData(Builder builder) {
		super.defineSynchedData(builder);

		builder.define(DendroCoreEntity.TYPE, Type.NORMAL);
		builder.define(DendroCoreEntity.IS_MOONFRUIT, false);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput view) {
		super.addAdditionalSaveData(view);

		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.put("Type", this.getDendroCoreType(), Type.CODEC);
		writeView.putBoolean("Direct", this.direct);
		writeView.putNullable("Target", this.target, UUIDUtil.CODEC);
		writeView.put("Owners", this.owners, UUIDUtil.CODEC_LINKED_SET);
		writeView.putBoolean("IsMoonfruit", this.isMoonfruit());
	}

	@Override
	public void readAdditionalSaveData(ValueInput view) {
		super.readAdditionalSaveData(view);

		final DataReadView readView = DataReadView.wrap(view);

		readView.overwrite("Type", Type.CODEC, this.getEntityData(), DendroCoreEntity.TYPE);
		readView.overwrite("IsMoonfruit", Codec.BOOL, this.getEntityData(), DendroCoreEntity.IS_MOONFRUIT);
		this.direct = readView.getBoolean("Direct");
		this.target = readView.getNullable("Target", UUIDUtil.CODEC);
		this.owners = readView.getOptional("Owners", UUIDUtil.CODEC_LINKED_SET).<SortedSet<UUID>>map(ObjectLinkedOpenHashSet::new).orElse(this.owners);
	}

	private void doHyperbloom() {
		if (!(this.level() instanceof final ServerLevel world))
			return;

		final int hyperbloomTick = this.tickCount - this.hyperbloomAge;

		if (EntityUtils.getEntityFromUuid(this.level(), this.target) instanceof final LivingEntity target) {
			final Vec3 targetPos = target.getEyePosition().subtract(this.position());
			final double distance = Math.sqrt(targetPos.x * targetPos.x + targetPos.z * targetPos.z);
			final int ticks = Math.max(1, (int) (distance / DendroCoreEntity.SPRAWLING_SHOT_SPEED));

			if (ticks <= 5) this.direct = true;

			// y value is derived from y(t) = y_0 + v_yt + \frac{1}{2}ay \times t^2
			final Vec3 velocity = new Vec3(
				targetPos.x / ticks,
				direct
					? targetPos.y / ticks
					: (targetPos.y - 0.5 * DendroCoreEntity.SPRAWLING_SHOT_GRAVITY * ticks * ticks) / ticks,
				targetPos.z / ticks
			);

			super.setDeltaMovement(velocity);

			final AABB boundingBox = target.getBoundingBox();

			if (!boundingBox.contains(this.position())) return;

			this.curTicksInHitbox++;

			if (this.curTicksInHitbox < DendroCoreEntity.SPRAWLING_SHOT_DELAY) return;

			for (
				final LivingEntity target2 : ElementalReaction
					.createAoEContext(LivingEntity.class)
					.of(target, 1.0)
			) this.damageTarget(world, target2, ElementalReactions.HYPERBLOOM);

			this.remove(RemovalReason.KILLED);

			this.level()
				.playSound(null, this.blockPosition(), SevenElementsSoundEvents.SPRAWLING_SHOT_HIT, SoundSource.PLAYERS, 0.5f, 1.0f);
		} else {
			super.setDeltaMovement(new Vec3(0, 0.5, 0));

			if (hyperbloomTick >= 40) this.remove(RemovalReason.KILLED);
		}
	}

	@Override
	public void kill(ServerLevel world) {
		this.explode(ElementalReactions.DENDRO_BLOOM);
	}

	@Override
	public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
		if (source.getEntity() instanceof final LivingEntity attacker && source.isDirect() && ElementalAttributeComponent.hasAttribute(attacker.getWeaponItem(), ElementalAttributes.MOONSIGN) && !this.isMoonfruit()) {
			final boolean consumeVerdantDew = ElementComponent.KEY.get(attacker).getVerdantDew().consume();

			this.getEntityData().set(DendroCoreEntity.IS_MOONFRUIT, consumeVerdantDew);

			if (consumeVerdantDew) {
				world.playSound(null, this.blockPosition(), SevenElementsSoundEvents.MOONFRUIT_CORE_TRANSFORM, SoundSource.PLAYERS, 1.0f, 1.0f);

				for (int i = 0; i < 25; i++)
					world.sendParticles(SevenElementsParticleTypes.MOONFRUIT_INFUSION, this.getX(), this.getY(0.5), this.getZ(), 0, this.getId(), 0f, 0f, 1f);
			}

			this.addOwner(attacker);
		}

		source = ElementComponent.applyElementalInfusions(source);

		if (!(source instanceof final ElementalDamageSource eds) || !this.isNormal()) return false;

		final Element element = eds.getElementalApplication().getElement();

		if (element != Element.PYRO && element != Element.ELECTRO) return false;

		final ElementalReaction reaction = element == Element.PYRO
			? ElementalReactions.BURGEON
			: ElementalReactions.HYPERBLOOM;

		reaction.trigger(this, ClassInstanceUtil.castOrNull(source.getEntity(), LivingEntity.class));

		return true;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.level().isClientSide())
			return;

		if (this.tickCount == 1) this.removeOldDendroCores();

		if (this.isDendroCoreType(Type.HYPERBLOOM))
			this.doHyperbloom();

		if (this.tickCount == 1)
			this.removeOldDendroCores();

		if (this.tickCount >= 120 && !this.isDendroCoreType(Type.HYPERBLOOM)) {
			this.explode(ElementalReactions.DENDRO_BLOOM);
			this.remove(RemovalReason.KILLED);
		}
	}

	private void removeOldDendroCores() {
		if (!(this.level() instanceof final ServerLevel world)) return;

		final AABB box = AABB.ofSize(this.getPosition(1f), DendroCoreEntity.DENDRO_CORES_IN_RADIUS, DendroCoreEntity.DENDRO_CORES_IN_RADIUS, DendroCoreEntity.DENDRO_CORES_IN_RADIUS);
		final List<DendroCoreEntity> dendroCores = this.level().getEntitiesOfClass(DendroCoreEntity.class, box, dc -> true);

		if (dendroCores.size() <= 5) return;

		dendroCores.sort(Comparator.comparing(DendroCoreEntity::getAge).reversed());

		final Queue<DendroCoreEntity> queue = new LinkedList<>(dendroCores);

		while (queue.peek() != null && queue.size() > 5) queue.remove().kill(world);
	}

	private boolean explode(final ElementalReaction asReaction) {
		if (!(this.level() instanceof final ServerLevel world)) return false;

		if (this.exploded)
			return false;

		this.exploded = true;
		this.tickCount = 117;

		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(this, 5.0)
				.onlyValid()
		) this.damageTarget(world, target, asReaction);

		this.level()
			.playSound(null, this.blockPosition(), SevenElementsSoundEvents.DENDRO_CORE_EXPLOSION, SoundSource.PLAYERS, 0.5f, 1.0f);

		return true;
	}

	private void damageTarget(ServerLevel world, LivingEntity target, ElementalReaction mainReaction) {
		final @Nullable LivingEntity recentOwner = this.getRecentOwner();

		final ElementalDamageSource source = this.createDamageSource(target, recentOwner);
		final SpecialReactionStrengthContext damageContext = this.isMoonfruit()
			? ElementalReaction.getIndirectSpecialMultiReactionStrength(this.getOwners(), this.level(), mainReaction, ElementalReactions.LUNAR_DENDRO_BLOOM)
			: new SpecialReactionStrengthContext(mainReaction.getReactionStrength(this.level(), recentOwner), false);

		final float damageMultiplier = this.owners.contains(target.getUUID()) || ClassInstanceUtil.compute(this.getRecentOwner(), Functions.with(Entity::isAlliedTo, target), false)
			? 0.02f
			: 1f;

		source.sevenelements$isCrit(damageContext.isCrit());

		target.hurtServer(world, source, damageContext.strength() * damageMultiplier);
	}

	private @Nullable LivingEntity getRecentOwner() {
		return !owners.isEmpty() && this.level() instanceof final ServerLevel world
			? owners
				.stream()
				.<LivingEntity>mapMulti((e, consumer) -> ClassInstanceUtil.ifInstanceOf(world.getEntity(e), LivingEntity.class, consumer))
				.reduce((a, b) -> b)
				.orElse(null)
			: null;
	}

	private Set<LivingEntity> getOwners() {
		return !owners.isEmpty() && this.level() instanceof final ServerLevel world
			? this.owners
				.stream()
				.<LivingEntity>mapMulti((e, consumer) -> ClassInstanceUtil.ifInstanceOf(world.getEntity(e), LivingEntity.class, consumer))
				.collect(Collectors.toUnmodifiableSet())
			: Set.of();
	}

	private ElementalDamageSource createDamageSource(final LivingEntity target, final LivingEntity recentOwner) {
		final ElementalApplication.Builder app = ElementalApplication.builder()
			.element(Element.DENDRO)
			.gaugeUnits(0.0);

		if (this.isMoonfruit())
			app.attributes(ElementalAttributes.MOONSIGN);

		return new ElementalDamageSource(
			this.level()
				.damageSources()
				.source(SevenElementsDamageTypes.DENDRO_CORE, this, recentOwner),
			app,
			InternalCooldownContext.ofNone(recentOwner)
		).disableModifierTypes(ModifierType.DMG_BONUS, ModifierType.REACTION_DMG_BONUS);
	}

	static {
		FabricEntityDataRegistry.register(SevenElements.identifier("dendro_core/type"), Type.DATA_HANDLER);
	}

	private static enum Type {
		NORMAL, HYPERBLOOM, BURGEON;

		private static final Codec<Type> CODEC = EnumCodec.byConstant(Type.class);
		private static final StreamCodec<ByteBuf, Type> PACKET_CODEC = ByteBufCodecs.enumCodec(Type.class, Type::ordinal);
		private static final EntityDataSerializer<Type> DATA_HANDLER = EntityDataSerializer.forValueType(Type.PACKET_CODEC);
	}
}
