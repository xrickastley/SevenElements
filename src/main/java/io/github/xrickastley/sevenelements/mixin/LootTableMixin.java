package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.events.ModifyLootTableDrops;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootDataType;
import net.minecraft.loot.LootManager;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

@Mixin(LootTable.class)
public class LootTableMixin {
	@Unique
	private @Nullable Identifier sevenelements$id;

	@WrapMethod(
		method = "generateUnprocessedLoot(Lnet/minecraft/loot/context/LootContext;Ljava/util/function/Consumer;)V"
	)
	private void modifyDrops(LootContext context, Consumer<ItemStack> lootConsumer, Operation<Void> original) {
		if (this.sevenelements$id == null) {
			final ServerWorld world = context.getWorld();

			final LootManager lootManager = world
				.getServer()
				.getLootManager();

			this.sevenelements$id = lootManager
				.getIds(LootDataType.LOOT_TABLES)
				.stream()
				.filter(Predicates.map(lootManager::getLootTable, Predicate.isEqual(this)))
				.findFirst()
				.orElse(null);
		}

		List<ItemStack> list = new ObjectArrayList<>();
		original.call(context, (Consumer<ItemStack>) list::add);
		ModifyLootTableDrops.EVENT.invoker().modifyLootTableDrops(
			this.sevenelements$id,
			context,
			list
		);

		list.forEach(lootConsumer);
	}
}
