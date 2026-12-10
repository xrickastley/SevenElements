package io.github.xrickastley.sevenelements;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.events.TickEvents;
import io.github.xrickastley.sevenelements.gui.hud.VerdantDewHudElement;
import io.github.xrickastley.sevenelements.gui.screen.ingame.ElementalInfusionScreen;
import io.github.xrickastley.sevenelements.networking.SevenElementsPacketsS2C;
import io.github.xrickastley.sevenelements.networking.SyncBossBarEntityPayloadHandler;
import io.github.xrickastley.sevenelements.particle.SevenElementsClientParticleFactory;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderer;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderers;
import io.github.xrickastley.sevenelements.renderer.WorldTextRenderer;
import io.github.xrickastley.sevenelements.renderer.entity.CrystallizeShardEntityRenderer;
import io.github.xrickastley.sevenelements.renderer.entity.DendroCoreEntityRenderer;
import io.github.xrickastley.sevenelements.renderer.entity.MoondriftFormationEntityRenderer;
import io.github.xrickastley.sevenelements.renderer.entity.MoondriftRockEntityRenderer;
import io.github.xrickastley.sevenelements.renderer.entity.model.CrystallizeShardEntityModel;
import io.github.xrickastley.sevenelements.renderer.entity.model.DendroCoreEntityModel;
import io.github.xrickastley.sevenelements.renderer.entity.model.SingleMoondriftFormationEntityModel;
import io.github.xrickastley.sevenelements.screen.SevenElementsScreenHandlers;
import io.github.xrickastley.sevenelements.util.ClientConfig;
import io.github.xrickastley.sevenelements.util.Util;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.fabricmc.fabric.api.client.rendering.v1.LayeredDrawerWrapper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.text.Text;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

public class SevenElementsClient implements ClientModInitializer {
	public static final String MOD_ID = SevenElements.MOD_ID;
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final WorldTextRenderer WORLD_TEXT_RENDERER = new WorldTextRenderer();
	public static final SyncBossBarEntityPayloadHandler SYNC_BOSS_BAR_ENTITY_HANDLER = new SyncBossBarEntityPayloadHandler();

	@Override
	public void onInitializeClient() {
		SevenElementsClient.LOGGER.info("Seven Elements (Client) Initialized!");

		SevenElementsPacketsS2C.registerHandler(SevenElementsRenderers.CHARGE_AURA_EFFECT);
		SevenElementsPacketsS2C.registerHandler(SevenElementsClient.SYNC_BOSS_BAR_ENTITY_HANDLER);

		WorldRenderEvents.END.register(SevenElementsRenderer::renderAll);
		ClientTickEvents.START_WORLD_TICK.register(SevenElementsRenderer::tickAll);

		WorldRenderEvents.END.register(SevenElementsClient.WORLD_TEXT_RENDERER::render);
		ClientTickEvents.START_WORLD_TICK.register(SevenElementsClient.WORLD_TEXT_RENDERER::tick);

		ClientEntityEvents.ENTITY_LOAD.register(SevenElementsClient.SYNC_BOSS_BAR_ENTITY_HANDLER::onClientWorldEntityLoad);

		ClientTickEvents.START_WORLD_TICK.register(TickEvents.START_WORLD_TICK.invoker()::onStartTick);
		ClientTickEvents.END_WORLD_TICK.register(TickEvents.END_WORLD_TICK.invoker()::onEndTick);

		EntityRendererRegistry.register(SevenElementsEntityType.DENDRO_CORE, DendroCoreEntityRenderer::new);
		EntityRendererRegistry.register(SevenElementsEntityType.CRYSTALLIZE_SHARD, CrystallizeShardEntityRenderer::new);
		EntityRendererRegistry.register(SevenElementsEntityType.LUNAR_THUNDERCLOUD, EmptyEntityRenderer::new);
		EntityRendererRegistry.register(SevenElementsEntityType.MOONDRIFT_FORMATION, MoondriftFormationEntityRenderer::new);
		EntityRendererRegistry.register(SevenElementsEntityType.MOONDRIFT_ROCK, MoondriftRockEntityRenderer::new);

		EntityModelLayerRegistry.registerModelLayer(DendroCoreEntityModel.MODEL_LAYER, DendroCoreEntityModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(CrystallizeShardEntityModel.MODEL_LAYER, CrystallizeShardEntityModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(SingleMoondriftFormationEntityModel.MODEL_LAYER, SingleMoondriftFormationEntityModel::getTexturedModelData);

		SevenElementsPacketsS2C.register();
		SevenElementsClientParticleFactory.register();
		SevenElementsRenderers.register();

		AutoConfig.register(ClientConfig.class, GsonConfigSerializer::new);

		HandledScreens.register(SevenElementsScreenHandlers.ELEMENTAL_INFUSION_SCREEN_HANDLER, ElementalInfusionScreen::new);

		HudLayerRegistrationCallback.EVENT.register(this::onHudLayerRegistration);

		this.overrideSidedImpl();
	}

	private void onHudLayerRegistration(LayeredDrawerWrapper layeredDrawer) {
		Util.pass(new VerdantDewHudElement(),
			layer -> layeredDrawer.attachLayerAfter(IdentifiedLayer.MISC_OVERLAYS, VerdantDewHudElement.DRAW_LAYER, layer),
			ClientTickEvents.START_WORLD_TICK::register
		);
	}

	private void overrideSidedImpl() {
		SevenElementsSidedImpl.WRAP_LINES = (text, width) -> {
			final TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

			return textRenderer.wrapLines(text, width)
				.stream()
				.<Text>map(SevenElementsClientUtil.TextRebuilder::rebuild)
				.toList();
		};
	}
}
