package io.github.xrickastley.sevenelements.util.serialization;

import com.mojang.serialization.DynamicOps;

import java.util.function.BiFunction;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.codecs.dynamic.WorldOps;

import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.dynamic.ForwardingDynamicOps;
import net.minecraft.world.World;

public final class OpsContext<C> {
	public static final OpsContext<RegistryWrapper.WrapperLookup> REGISTRY = OpsContext.of(RegistryOps::of);
	public static final OpsContext<RegistryOps.RegistryInfoGetter> REGISTRY_INFO = OpsContext.of(RegistryOps::of);
	public static final OpsContext<World> WORLD = OpsContext.of(WorldOps::of);

	private final OpsCreator<C> creator;

	public OpsContext(final OpsCreator<C> creator) {
		this.creator = creator;
	}

	public static <T extends Object, R extends ForwardingDynamicOps<T>, C> OpsContext<C> of(BiFunction<DynamicOps<T>, C, R> creator) {
		return new OpsContext<C>(new OpsCreator<C>() {
			@SuppressWarnings("unchecked")
			public <T2 extends Object, R2 extends ForwardingDynamicOps<T2>> R2 create(DynamicOps<T2> delegate, C context) {
				return (R2) creator.apply(ClassInstanceUtil.cast(delegate), context);
			}
		});
	}

	public <T extends Object, R extends ForwardingDynamicOps<T>> R create(DynamicOps<T> delegate, C context) {
		return this.creator.create(delegate, context);
	}

	public ContextedCreator contexted(final C context) {
		return new ContextedCreator(context);
	}

	interface OpsCreator<C> {
		<T extends Object, R extends ForwardingDynamicOps<T>> R create(DynamicOps<T> delegate, C context);
	}

	class ContextedCreator {
		final C context;

		public ContextedCreator(final C context) {
			this.context = context;
		}

		public <T extends Object, R extends ForwardingDynamicOps<T>> R create(DynamicOps<T> delegate) {
			return OpsContext.this.create(delegate, this.context);
		}
	}
}
