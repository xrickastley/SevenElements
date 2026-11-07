
import { s } from "@sapphire/shapeshift";

import LootFunction, { NumberBounds } from "../LootFunction";
import LootFunctionType from "../LootFunctionType";

class UniformLootFunction implements LootFunction {
	private constructor(data: UniformLootFunctionData) {
		this.quantity = data.quantity;
		this.lootingQuantity = data.looting_increase;
	}

	public static readonly TYPE: LootFunctionType<UniformLootFunction> = new LootFunctionType(
		s.object({
			quantity: NumberBounds.CODEC,
			looting_increase: NumberBounds.CODEC
		}).transform(value => new UniformLootFunction(value))
	);

	private readonly quantity: NumberBounds;
	private readonly lootingQuantity: NumberBounds;

	public getQuantity(looting: number = 0): NumberBounds {
		return {
			min: this.quantity.min + (this.lootingQuantity.min * looting),
			max: this.quantity.max + (this.lootingQuantity.max * looting)
		};
	}

	public getChance(looting: number = 0): number {
		const lootingQuantity = {
			min: this.lootingQuantity.min * looting,
			max: this.lootingQuantity.max * looting
		};

		let chanceOfZero = 0;
		for (let x = this.quantity.min; x <= this.quantity.max; x++)
			for (let y = lootingQuantity.min; y <= lootingQuantity.max; y++)
				if (x + y <= 0) chanceOfZero += this.triangularProbability(lootingQuantity.min, lootingQuantity.max, y) / (this.quantity.max - this.quantity.min + 1);

		return 1 - chanceOfZero;
	}

	public getAverage(looting: number = 0): number {
		const lootingQuantity = {
			min: this.lootingQuantity.min * looting,
			max: this.lootingQuantity.max * looting
		};

		return (this.quantity.min + this.quantity.max + lootingQuantity.min + lootingQuantity.max) / 2;
	}

	private triangularProbability(min: number, max: number, quantity: number) {
		if (quantity < min || quantity > max)
			return 0;

		const range = max - min + 1;
		const weight = Math.min(quantity - min + 1, max - quantity + 1);
		const total = Math.floor(((range + 1) ** 2) / 4);

		return weight / total;
	}
}

interface UniformLootFunctionData {
	quantity: NumberBounds;
	looting_increase: NumberBounds;
}

export default UniformLootFunction;