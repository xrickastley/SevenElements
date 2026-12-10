package io.github.xrickastley.sevenelements.entity;

public sealed interface ISevenElementsEntity permits SevenElementsEntity, SevenElementsLivingEntity {
	public int getAge();

	public int getMaxDuration();
}
