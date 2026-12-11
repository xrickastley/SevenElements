package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.events.ModifyLootTableDrops;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

@Mixin(LootTable.class)
public class LootTableMixin {
	@Unique
	private @Nullable Holder<LootTable> sevenelements$registryEntry;

	@WrapMethod(
		method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"
	)
	private void modifyDrops(LootContext context, Consumer<ItemStack> lootConsumer, Operation<Void> original) {
		if (this.sevenelements$registryEntry == null) {
			final ServerLevel world = context.getLevel();

			final HolderGetter.Provider lookup = world
				.getServer()
				.reloadableRegistries()
				.lookup();

			if (!(lookup instanceof final net.minecraft.core.HolderLookup.Provider registryManager))
				return;

			this.sevenelements$registryEntry = registryManager
				.lookup(Registries.LOOT_TABLE)
				.orElseThrow(() -> new IllegalStateException("Failed to fetch wrapper for LootTable registry from RegistryLookup"))
				.listElements()
				.filter(e -> e.value().equals((LootTable)(Object) this))
				.findFirst()
				.map(Function.<Holder<LootTable>>identity())
				.orElseGet(() -> Holder.direct((LootTable)(Object) this));
		}

		List<ItemStack> list = new ObjectArrayList<>();
		original.call(context, (Consumer<ItemStack>) list::add);
		ModifyLootTableDrops.EVENT.invoker().modifyLootTableDrops(
			this.sevenelements$registryEntry,
			context,
			list
		);

		list.forEach(lootConsumer);
	}
}
