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

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricTrackedDataRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

// Should technically extend Entity, but extends LivingEntity instead since reactions are triggerable on it.
public final class DendroCoreEntity extends SevenElementsLivingEntity {
	private static final int MAX_DURATION = 120;
	private static final double SPRAWLING_SHOT_SPEED = 0.75;
	private static final double SPRAWLING_SHOT_GRAVITY = -0.05;
	private static final double SPRAWLING_SHOT_RADIUS = 24;
	private static final int SPRAWLING_SHOT_DELAY = 6;
	private static final double DENDRO_CORES_IN_RADIUS = 64;

	private static final TrackedData<Type> TYPE = DataTracker.registerData(DendroCoreEntity.class, Type.DATA_HANDLER);
	private static final TrackedData<Boolean> IS_MOONFRUIT = DataTracker.registerData(DendroCoreEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private SortedSet<UUID> owners;
	private @Nullable UUID target;
	private boolean exploded = false;
	private int hyperbloomAge = 0;
	private int curTicksInHitbox = 0;
	private boolean direct = false;

	public DendroCoreEntity(EntityType<? extends LivingEntity> entityType, World world) {
		this(entityType, world, null);
	}

	public DendroCoreEntity(EntityType<? extends LivingEntity> entityType, World world, @Nullable LivingEntity owner) {
		super(entityType, world);

		this.owners = new ObjectLinkedOpenHashSet<>();

		if (owner != null)
			this.owners.add(owner.getUuid());
	}

	public static DefaultAttributeContainer.Builder createDendroCoreAttributes() {
		return LivingEntity.createLivingAttributes()
			.add(EntityAttributes.MAX_HEALTH, 1);
	}

	private boolean isDendroCoreType(DendroCoreEntity.Type type) {
		return this.getDendroCoreType() == type;
	}

	private DendroCoreEntity.Type getDendroCoreType() {
		return this.getDataTracker().get(DendroCoreEntity.TYPE);
	}

	private void setDendroCoreType(DendroCoreEntity.Type type) {
		this.getDataTracker().set(DendroCoreEntity.TYPE, type);
	}

	@Override
	public int getMaxDuration() {
		return DendroCoreEntity.MAX_DURATION;
	}

	public DendroCoreEntity setOwner(@Nullable LivingEntity owner) {
		this.owners = new ObjectLinkedOpenHashSet<>();

		if (owner != null)
			this.owners.add(owner.getUuid());

		return this;
	}

	public DendroCoreEntity addOwner(@Nullable LivingEntity owner) {
		if (owner != null)
			this.owners.add(owner.getUuid());

		return this;
	}

	public void setAsHyperbloom() {
		if (!this.isDendroCoreType(Type.NORMAL)) throw new IllegalStateException("This DendroCoreEntity has already been transformed! Type: " + this.getDendroCoreType());

		this.setDendroCoreType(Type.HYPERBLOOM);
		this.hyperbloomAge = this.age;
		this.noClip = true;
		this.setNoGravity(true);

		final @Nullable LivingEntity target = ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this, DendroCoreEntity.SPRAWLING_SHOT_RADIUS)
			.onlyValid()
			.ignored(this.getRecentOwner(), this.getOwners())
			.prioritize(Comparator.comparing(e -> e.squaredDistanceTo(this)))
			.stream()
			.findFirst()
			.orElse(null);

		if (target == null) return;

		this.target = target.getUuid();
	}

	public void setAsBurgeon() {
		if (this.getEntityWorld().isClient()) return;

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
		return this.getDataTracker().get(DendroCoreEntity.IS_MOONFRUIT);
	}

	@Override
	protected void initDataTracker(Builder builder) {
		super.initDataTracker(builder);

		builder.add(DendroCoreEntity.TYPE, Type.NORMAL);
		builder.add(DendroCoreEntity.IS_MOONFRUIT, false);
	}

	@Override
	public void writeCustomData(WriteView view) {
		super.writeCustomData(view);

		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.put("Type", this.getDendroCoreType(), Type.CODEC);
		writeView.putBoolean("Direct", this.direct);
		writeView.putNullable("Target", this.target, Uuids.INT_STREAM_CODEC);
		writeView.put("Owners", this.owners, Uuids.LINKED_SET_CODEC);
		writeView.putBoolean("IsMoonfruit", this.isMoonfruit());
	}

	@Override
	public void readCustomData(ReadView view) {
		super.readCustomData(view);

		final DataReadView readView = DataReadView.wrap(view);

		readView.overwrite("Type", Type.CODEC, this.getDataTracker(), DendroCoreEntity.TYPE);
		readView.overwrite("IsMoonfruit", Codec.BOOL, this.getDataTracker(), DendroCoreEntity.IS_MOONFRUIT);
		this.direct = readView.getBoolean("Direct");
		this.target = readView.getNullable("Target", Uuids.INT_STREAM_CODEC);
		this.owners = readView.getOptional("Owners", Uuids.LINKED_SET_CODEC).<SortedSet<UUID>>map(ObjectLinkedOpenHashSet::new).orElse(this.owners);
	}

	private void doHyperbloom() {
		if (!(this.getEntityWorld() instanceof final ServerWorld world))
			return;

		final int hyperbloomTick = this.age - this.hyperbloomAge;

		if (EntityUtils.getEntityFromUuid(this.getEntityWorld(), this.target) instanceof final LivingEntity target) {
			final Vec3d targetPos = target.getEyePos().subtract(this.getEntityPos());
			final double distance = Math.sqrt(targetPos.x * targetPos.x + targetPos.z * targetPos.z);
			final int ticks = Math.max(1, (int) (distance / DendroCoreEntity.SPRAWLING_SHOT_SPEED));

			if (ticks <= 5) this.direct = true;

			// y value is derived from y(t) = y_0 + v_yt + \frac{1}{2}ay \times t^2
			final Vec3d velocity = new Vec3d(
				targetPos.x / ticks,
				direct
					? targetPos.y / ticks
					: (targetPos.y - 0.5 * DendroCoreEntity.SPRAWLING_SHOT_GRAVITY * ticks * ticks) / ticks,
				targetPos.z / ticks
			);

			super.setVelocity(velocity);

			final Box boundingBox = target.getBoundingBox();

			if (!boundingBox.contains(this.getEntityPos())) return;

			this.curTicksInHitbox++;

			if (this.curTicksInHitbox < DendroCoreEntity.SPRAWLING_SHOT_DELAY) return;

			for (
				final LivingEntity target2 : ElementalReaction
					.createAoEContext(LivingEntity.class)
					.of(target, 1.0)
			) this.damageTarget(world, target2, ElementalReactions.HYPERBLOOM);

			this.remove(RemovalReason.KILLED);

			this.getEntityWorld()
				.playSound(null, this.getBlockPos(), SevenElementsSoundEvents.SPRAWLING_SHOT_HIT, SoundCategory.PLAYERS, 0.5f, 1.0f);
		} else {
			super.setVelocity(new Vec3d(0, 0.5, 0));

			if (hyperbloomTick >= 40) this.remove(RemovalReason.KILLED);
		}
	}

	@Override
	public void kill(ServerWorld world) {
		this.explode(ElementalReactions.DENDRO_BLOOM);
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		if (source.getAttacker() instanceof final LivingEntity attacker && source.isDirect() && ElementalAttributeComponent.hasAttribute(attacker.getWeaponStack(), ElementalAttributes.MOONSIGN) && !this.isMoonfruit()) {
			final boolean consumeVerdantDew = ElementComponent.KEY.get(attacker).getVerdantDew().consume();

			this.getDataTracker().set(DendroCoreEntity.IS_MOONFRUIT, consumeVerdantDew);

			if (consumeVerdantDew) {
				world.playSound(null, this.getBlockPos(), SevenElementsSoundEvents.MOONFRUIT_CORE_TRANSFORM, SoundCategory.PLAYERS, 1.0f, 1.0f);

				for (int i = 0; i < 25; i++)
					world.spawnParticles(SevenElementsParticleTypes.MOONFRUIT_INFUSION, this.getX(), this.getBodyY(0.5), this.getZ(), 0, this.getId(), 0f, 0f, 1f);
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

		reaction.trigger(this, ClassInstanceUtil.castOrNull(source.getAttacker(), LivingEntity.class));

		return true;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.getEntityWorld().isClient())
			return;

		if (this.age == 1) this.removeOldDendroCores();

		if (this.isDendroCoreType(Type.HYPERBLOOM))
			this.doHyperbloom();

		if (this.age == 1)
			this.removeOldDendroCores();

		if (this.age >= 120 && !this.isDendroCoreType(Type.HYPERBLOOM)) {
			this.explode(ElementalReactions.DENDRO_BLOOM);
			this.remove(RemovalReason.KILLED);
		}
	}

	private void removeOldDendroCores() {
		if (!(this.getEntityWorld() instanceof final ServerWorld world)) return;

		final Box box = Box.of(this.getLerpedPos(1f), DendroCoreEntity.DENDRO_CORES_IN_RADIUS, DendroCoreEntity.DENDRO_CORES_IN_RADIUS, DendroCoreEntity.DENDRO_CORES_IN_RADIUS);
		final List<DendroCoreEntity> dendroCores = this.getEntityWorld().getEntitiesByClass(DendroCoreEntity.class, box, dc -> true);

		if (dendroCores.size() <= 5) return;

		dendroCores.sort(Comparator.comparing(DendroCoreEntity::getAge).reversed());

		final Queue<DendroCoreEntity> queue = new LinkedList<>(dendroCores);

		while (queue.peek() != null && queue.size() > 5) queue.remove().kill(world);
	}

	private boolean explode(final ElementalReaction asReaction) {
		if (!(this.getEntityWorld() instanceof final ServerWorld world)) return false;

		if (this.exploded)
			return false;

		this.exploded = true;
		this.age = 117;

		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(this, 5.0)
				.onlyValid()
		) this.damageTarget(world, target, asReaction);

		this.getEntityWorld()
			.playSound(null, this.getBlockPos(), SevenElementsSoundEvents.DENDRO_CORE_EXPLOSION, SoundCategory.PLAYERS, 0.5f, 1.0f);

		return true;
	}

	private void damageTarget(ServerWorld world, LivingEntity target, ElementalReaction mainReaction) {
		final @Nullable LivingEntity recentOwner = this.getRecentOwner();

		final ElementalDamageSource source = this.createDamageSource(target, recentOwner);
		final SpecialReactionStrengthContext damageContext = this.isMoonfruit()
			? ElementalReaction.getIndirectSpecialMultiReactionStrength(this.getOwners(), this.getEntityWorld(), mainReaction, ElementalReactions.LUNAR_DENDRO_BLOOM)
			: new SpecialReactionStrengthContext(mainReaction.getReactionStrength(this.getEntityWorld(), recentOwner), false);

		final float damageMultiplier = this.owners.contains(target.getUuid()) || ClassInstanceUtil.compute(this.getRecentOwner(), Functions.with(Entity::isTeammate, target), false)
			? 0.02f
			: 1f;

		source.sevenelements$isCrit(damageContext.isCrit());

		target.damage(world, source, damageContext.strength() * damageMultiplier);
	}

	private @Nullable LivingEntity getRecentOwner() {
		return !owners.isEmpty() && this.getEntityWorld() instanceof final ServerWorld world
			? owners
				.stream()
				.<LivingEntity>mapMulti((e, consumer) -> ClassInstanceUtil.ifInstanceOf(world.getEntity(e), LivingEntity.class, consumer))
				.reduce((a, b) -> b)
				.orElse(null)
			: null;
	}

	private Set<LivingEntity> getOwners() {
		return !owners.isEmpty() && this.getEntityWorld() instanceof final ServerWorld world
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
			this.getEntityWorld()
				.getDamageSources()
				.create(SevenElementsDamageTypes.DENDRO_CORE, this, recentOwner),
			app,
			InternalCooldownContext.ofNone(recentOwner)
		).disableModifierTypes(ModifierType.DMG_BONUS, ModifierType.REACTION_DMG_BONUS);
	}

	static {
		FabricTrackedDataRegistry.register(SevenElements.identifier("dendro_core/type"), Type.DATA_HANDLER);
	}

	private static enum Type {
		NORMAL, HYPERBLOOM, BURGEON;

		private static final Codec<Type> CODEC = EnumCodec.byConstant(Type.class);
		private static final PacketCodec<ByteBuf, Type> PACKET_CODEC = PacketCodecs.codec(Type.CODEC);
		private static final TrackedDataHandler<Type> DATA_HANDLER = TrackedDataHandler.create(Type.PACKET_CODEC);
	}
}
