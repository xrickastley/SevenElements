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

import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

@Mixin(LootTable.class)
public class LootTableMixin {
	@Unique
	private @Nullable RegistryEntry<LootTable> sevenelements$registryEntry;

	@WrapMethod(
		method = "generateUnprocessedLoot(Lnet/minecraft/loot/context/LootContext;Ljava/util/function/Consumer;)V"
	)
	private void modifyDrops(LootContext context, Consumer<ItemStack> lootConsumer, Operation<Void> original) {
		if (this.sevenelements$registryEntry == null) {
			final ServerWorld world = context.getWorld();

			final RegistryEntryLookup.RegistryLookup lookup = world
				.getServer()
				.getReloadableRegistries()
				.createRegistryLookup();

			if (!(lookup instanceof final RegistryWrapper.WrapperLookup registryManager))
				return;

			this.sevenelements$registryEntry = registryManager
				.getOptional(RegistryKeys.LOOT_TABLE)
				.orElseThrow(() -> new IllegalStateException("Failed to fetch wrapper for LootTable registry from RegistryLookup"))
				.streamEntries()
				.filter(e -> e.value().equals((LootTable)(Object) this))
				.findFirst()
				.map(Function.<RegistryEntry<LootTable>>identity())
				.orElseGet(() -> RegistryEntry.of((LootTable)(Object) this));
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
