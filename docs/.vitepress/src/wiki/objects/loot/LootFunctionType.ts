
import { BaseValidator, Result, s } from "@sapphire/shapeshift";

import LootFunction from "./LootFunction";

import Identifier from "../../util/Identifier";
import Registries from "../../registry/Registries";

class LootFunctionType<T extends LootFunction> {
	public constructor(codec: BaseValidator<T>) {
		this.codec = codec;
	}

	public static getCodec(): BaseValidator<LootFunction> {
		return s.unknown().reshape<Result<LootFunction>>(value => {
			if (value === null || value === undefined || typeof value !== "object")
				return Result.err(new TypeError(`Expected an object value!`));

			if (!("type" in value))
				return Result.err(new TypeError(`Expected a key 'type'!`));

			const idResult = Identifier.getCodec().run(value.type);

			if (idResult.isErr())
				return Result.err(idResult.error);

			try {
				const type = Registries.LOOT_FUNCTION_TYPE.getOrThrow(idResult.value as Identifier);

				return type.getCodec().run(value);
			} catch (error) {
				return Result.err(error);
			}
		});
	}

	private readonly codec: BaseValidator<T>;

	public getCodec(): BaseValidator<T> {
		return this.codec;
	}
}

export default LootFunctionType;