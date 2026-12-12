package io.github.xrickastley.sevenelements.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.block.SevenElementsBlocks;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.util.Consumers;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutputAll;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

public class SevenElementsItems {
	public static final Item INFUSION_TABLE = register(SevenElementsBlocks.INFUSION_TABLE, DoubleHighBlockItem::new);

	public static final Item ELEMENTAL_RUNE = register("elemental_rune");
	public static final Item ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE = register("elemental_attunement_smithing_template", ElementalAttunementSmithingTemplateItem::new, settings -> settings.rarity(Rarity.RARE));
	public static final Item PYRO_ATTUNEMENT_SMITHING_TEMPLATE = register("pyro_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.PYRO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item HYDRO_ATTUNEMENT_SMITHING_TEMPLATE = register("hydro_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.HYDRO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item ANEMO_ATTUNEMENT_SMITHING_TEMPLATE = register("anemo_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.ANEMO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item ELECTRO_ATTUNEMENT_SMITHING_TEMPLATE = register("electro_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.ELECTRO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item DENDRO_ATTUNEMENT_SMITHING_TEMPLATE = register("dendro_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.DENDRO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item CRYO_ATTUNEMENT_SMITHING_TEMPLATE = register("cryo_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.CRYO, settings), settings -> settings.rarity(Rarity.RARE));
	public static final Item GEO_ATTUNEMENT_SMITHING_TEMPLATE = register("geo_attunement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttunement(Element.GEO, settings), settings -> settings.rarity(Rarity.RARE));

	public static final Item TEARDROP_OF_THE_MOON = register("teardrop_of_the_moon", Item::new, settings -> settings.rarity(Rarity.RARE));
	public static final Item MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE = register("moonsign_enhancement_smithing_template", settings -> SevenElementsSmithingTemplateItem.ofAttribute(ElementalAttributes.MOONSIGN, SevenElementsSmithingTemplateItem.EMPTY_SLOT_TEARDROP_TEXTURE, settings), settings -> settings.rarity(Rarity.RARE));

	public static void register() {
		registerLootTableModifications();

		ModifyEntryHandler.addAfter(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CRAFTING_TABLE, SevenElementsItems.INFUSION_TABLE);
		ModifyEntryHandler.addAllAfter(CreativeModeTabs.INGREDIENTS, Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE,
			SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.PYRO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.HYDRO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.ANEMO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.ELECTRO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.DENDRO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.CRYO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.GEO_ATTUNEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE,
			SevenElementsItems.ELEMENTAL_RUNE,
			SevenElementsItems.TEARDROP_OF_THE_MOON
		);
	}

	public static Item register(Block block) {
		return register(block, BlockItem::new);
	}

	@SuppressWarnings("deprecation")
	public static Item register(Block block, BiFunction<Block, Item.Properties, Item> factory) {
		return register(block.builtInRegistryHolder().key().identifier(), settings -> factory.apply(block, settings), UnaryOperator.identity());
	}

	public static Item register(String id) {
		return register(SevenElements.identifier(id), Item::new, UnaryOperator.identity());
	}

	public static Item register(String id, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> settingsOperator) {
		return register(SevenElements.identifier(id), factory, settingsOperator);
	}

	public static Item register(Identifier id, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> settingsOperator) {
		final ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);

		return register(
			key,
			factory.apply(settingsOperator.apply(new Item.Properties().setId(key)))
		);
	}

	public static Item register(ResourceKey<Item> key, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static void registerLootTableModifications() {
		ElementalAttunementSmithingTemplateItem.registerLootTableModifications();
	}

	public static class ModifyEntryHandler implements ModifyOutputAll {
		private static final ModifyEntryHandler INSTANCE = new ModifyEntryHandler();
		private static final Multimap<ResourceKey<CreativeModeTab>, Entry> ENTRIES = HashMultimap.create();

		public static void prepend(ResourceKey<CreativeModeTab> group, Item item) {
			ENTRIES.get(group).add(new Entry(item, EntryType.PREPEND, null));
		}

		public static void prependAll(ResourceKey<CreativeModeTab> group, Item... items) {
			ENTRIES.get(group).add(new Entry(List.of(items), EntryType.PREPEND, null));
		}

		public static void add(ResourceKey<CreativeModeTab> group, Item item) {
			ENTRIES.get(group).add(new Entry(item, EntryType.ADD, null));
		}

		public static void addAll(ResourceKey<CreativeModeTab> group, Item... items) {
			ENTRIES.get(group).add(new Entry(List.of(items), EntryType.ADD, null));
		}

		public static void addBefore(ResourceKey<CreativeModeTab> group, Item before, Item item) {
			ENTRIES.get(group).add(new Entry(item, EntryType.ADD_BEFORE, before));
		}

		public static void addAllBefore(ResourceKey<CreativeModeTab> group, Item before, Item... items) {
			ENTRIES.get(group).add(new Entry(List.of(items), EntryType.ADD_BEFORE, before));
		}

		public static void addAfter(ResourceKey<CreativeModeTab> group, Item after, Item item) {
			ENTRIES.get(group).add(new Entry(item, EntryType.ADD_AFTER, after));
		}

		public static void addAllAfter(ResourceKey<CreativeModeTab> group, Item after, Item... items) {
			ENTRIES.get(group).add(new Entry(List.of(items), EntryType.ADD_AFTER, after));
		}

		@Override
		public void modifyOutput(CreativeModeTab group, FabricCreativeModeTabOutput entries) {
			ModifyEntryHandler.ENTRIES
				.get(BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(group).orElseThrow())
				.forEach(Consumers.with(Entry::add, entries));
		}
	}

	private static class Entry {
		final List<Item> items;
		final EntryType type;
		final @Nullable Item relativeItem;

		Entry(Item item, EntryType type, @Nullable Item relativeItem) {
			this(List.of(item), type, relativeItem);
		}

		Entry(List<Item> items, EntryType type, @Nullable Item relativeItem) {
			this.items = items;
			this.type = type;
			this.relativeItem = relativeItem;
		}

		private void add(FabricCreativeModeTabOutput entries) {
			this.type.add(this, entries);
		}

		private List<ItemStack> getItems() {
			return this.items
				.stream()
				.map(ItemStack::new)
				.toList();
		}
	}

	private static enum EntryType {
		PREPEND {
			@Override
			void add(Entry entry, FabricCreativeModeTabOutput entries) {
				entry.items.forEach(entries::prepend);
			}
		},
		ADD {
			@Override
			void add(Entry entry, FabricCreativeModeTabOutput entries) {
				entries.acceptAll(entry.getItems());
			}
		},
		ADD_AFTER {
			@Override
			void add(Entry entry, FabricCreativeModeTabOutput entries) {
				entries.insertAfter(entry.relativeItem, entry.getItems());
			}
		},
		ADD_BEFORE {
			@Override
			void add(Entry entry, FabricCreativeModeTabOutput entries) {
				entries.insertBefore(entry.relativeItem, entry.getItems());
			}
		};

		private EntryType() {}

		abstract void add(Entry entry, FabricCreativeModeTabOutput entries);
	}

	static {
		CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register(ModifyEntryHandler.INSTANCE);
	}
}
