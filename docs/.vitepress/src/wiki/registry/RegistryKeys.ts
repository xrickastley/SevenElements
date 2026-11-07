
import { Component } from "vue";

import EntityAttribute from "../objects/EntityAttribute";
import Item from "../objects/Item";

import Identifier from "../util/Identifier";

import Registry from "./Registry";
import RegistryKey from "./RegistryKey";

import LootFunction from "../objects/loot/LootFunction";
import LootFunctionType from "../objects/loot/LootFunctionType";

namespace RegistryKeys {
	export const ROOT: Identifier = Identifier.of("root");
	export const ITEM: RegistryKey<Registry<Item>> = RegistryKey.ofRegistry<Item>(Identifier.of("item"));
	export const ATTRIBUTE: RegistryKey<Registry<EntityAttribute>> = RegistryKey.ofRegistry<EntityAttribute>(Identifier.of("attribute"));
	export const INFO_COMPONENT: RegistryKey<Registry<Component>> = RegistryKey.ofRegistry<Component>(Identifier.of("info_component"));
	export const LOOT_FUNCTION_TYPE: RegistryKey<Registry<LootFunctionType<LootFunction>>> = RegistryKey.ofRegistry<LootFunctionType<LootFunction>>(Identifier.of("loot_function"));
}

export default RegistryKeys;