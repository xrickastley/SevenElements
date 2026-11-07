
import DescriptionEntry from "../../../theme/components/info/types/DescriptionEntry.vue";
import IngredientsEntry from "../../../theme/components/info/types/IngredientsEntry.vue";
import RarityEntry from "../../../theme/components/info/types/RarityEntry.vue";

import StandardLootFunction from "../objects/loot/functions/StandardLootFunction.ts";
import UniformLootFunction from "../objects/loot/functions/UniformLootFunction.ts";

import Identifier from "../util/Identifier";

import Registries from "./Registries";
import Registry from "./Registry";

namespace RegisterRegistries {
	export function bootstrap(): void {
		Registry.register(Registries.INFO_COMPONENT, id(`rarity`), RarityEntry);
		Registry.register(Registries.INFO_COMPONENT, id(`ingredients`), IngredientsEntry);
		Registry.register(Registries.INFO_COMPONENT, id(`description`), DescriptionEntry);

		Registry.register(Registries.LOOT_FUNCTION_TYPE, id(`standard`), StandardLootFunction.TYPE);
		Registry.register(Registries.LOOT_FUNCTION_TYPE, id(`uniform`), UniformLootFunction.TYPE);
	}

	function id(path: string): Identifier {
		return Identifier.of(`seven-elements`, path);
	}
}

export default RegisterRegistries;