
import { s } from "@sapphire/shapeshift";

import LootFunction, { NumberBounds } from "../LootFunction";
import LootFunctionType from "../LootFunctionType";

class StandardLootFunction implements LootFunction {
	private constructor(data: StandardLootFunctionData) {
		this.quantity = data.quantity;
		this.chance = data.chance;
		this.chancePerLooting = data.chance_per_looting_level;
	}

	public static readonly TYPE: LootFunctionType<StandardLootFunction> = new LootFunctionType(
		s.object({
			quantity: NumberBounds.CODEC,
			chance: s.number().greaterThan(0),
			chance_per_looting_level: s.number().greaterThanOrEqual(0).default(0)
		}).transform(value => new StandardLootFunction(value))
	);

	private readonly quantity: NumberBounds;
	private readonly chance: number;
	private readonly chancePerLooting: number;

	public getQuantity(looting: number = 0): NumberBounds {
		return {
			min: this.getChance(looting) < 1 ? 0 : this.quantity.min,
			max: this.quantity.max
		};
	}

	public getChance(looting: number = 0): number {
		const dropChance = this.chance + (this.chancePerLooting * looting);
		const itemChance = this.quantity.max / (this.quantity.max - this.quantity.min + 1);

		return dropChance * itemChance;
	}

	public getAverage(looting: number = 0): number {
		const quantity = this.getQuantity(looting);
		const dropChance = this.chance + (this.chancePerLooting * looting);
		const itemAverage = (this.quantity.max + this.quantity.min) / 2;

		return Math.min(Math.max(quantity.min, dropChance * itemAverage), quantity.max);
	}
}

interface StandardLootFunctionData {
	quantity: NumberBounds;
	chance: number;
	chance_per_looting_level: number;
}

export default StandardLootFunction;