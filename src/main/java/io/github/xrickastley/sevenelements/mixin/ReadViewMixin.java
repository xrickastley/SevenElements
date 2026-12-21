package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsReadView;

import net.minecraft.storage.ReadView;

@Mixin(ReadView.class)
public interface ReadViewMixin extends SevenElementsReadView {}
