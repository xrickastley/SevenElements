
import { BaseValidator, Result, s } from "@sapphire/shapeshift";

interface LootFunction {
	getQuantity(looting?: number): NumberBounds;
	getChance(looting?: number): number;
	getAverage(looting?: number): number;
}

export interface NumberBounds {
	min: number;
	max: number;
}

export namespace NumberBounds {
	export const CODEC: BaseValidator<NumberBounds> = s.union([
		s.number().greaterThanOrEqual(1).transform(max => ({ min: max, max })),
		s.object({
			min: s.number().greaterThanOrEqual(0).default(0),
			max: s.number().greaterThanOrEqual(1)
		}).reshape(({ min, max }) => (min > max ? Result.err(new RangeError(`${min} must be lesser than ${max}!`)) : Result.ok({ min, max }))),
		s.array(s.number())
			.lengthRangeInclusive(1, 2)
			.reshape(array => (array.length === 2 && array[0] > array[1] ? Result.err(new RangeError(`${array[0]} must be lesser than ${array[1]}!`)) : Result.ok(array)))
			.transform(array => ({ min: array[0], max: array[1] ?? array[0] }))
	]);
}

export default LootFunction;