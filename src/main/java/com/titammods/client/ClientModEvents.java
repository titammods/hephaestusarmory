package com.titammods.client;

import com.titammods.TitamMods;
import com.titammods.setup.ModFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.titammods.setup.ModBlockEntities;
import com.titammods.client.render.SmelteryTankRenderer;
import com.titammods.client.render.MelterRenderer;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.titammods.client.screen.MelterScreen;
import com.titammods.setup.ModMenus;
import net.neoforged.api.distmarker.Dist;
import com.titammods.client.render.FaucetRenderer;
import com.titammods.client.render.BasinRenderer;
import com.titammods.client.render.TableRenderer;
import com.titammods.setup.ModBlocks;
import com.titammods.registry.HephaestusFluids;
import com.titammods.titamlib.client.FluidModels;
import com.titammods.titamlib.fluid.FluidSet;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = TitamMods.MODID, value = Dist.CLIENT)
public class ClientModEvents {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientModEvents::onClientExtensions);
        modEventBus.addListener(ClientModEvents::onClientSetup);
        modEventBus.addListener(com.titammods.client.model.FluidTextureModel::onModifyBakingResult);
    }

    private static final FluidModels.Unbaked MOLTEN_METAL_MODEL = FluidModels.tinted(
            ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, "fluid/liquid/molten_metal"),
            ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, "fluid/liquid/molten_metal_flow"));

    private static void onClientExtensions(RegisterClientExtensionsEvent event) {
        for (HephaestusFluids.Material material : HephaestusFluids.Material.values()) {
            FluidSet set = HephaestusFluids.SETS.get(material);
            if (set == null) continue;
            if (material.texture != null) {
                FluidModels.register(event, set, ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, material.texture));
            } else {
                FluidModels.register(event, MOLTEN_METAL_MODEL, set);
            }
        }

        FluidModels.register(event, ModFluids.MOLTEN_COBALT,   fluidId("fluid/molten/ore/cobalt"));
        FluidModels.register(event, ModFluids.MOLTEN_QUARTZ,   fluidId("fluid/molten/ore/quartz"));
        FluidModels.register(event, ModFluids.MOLTEN_DIAMOND,  fluidId("fluid/molten/ore/diamond"));
        FluidModels.register(event, ModFluids.MOLTEN_EMERALD,  fluidId("fluid/molten/ore/emerald"));
        FluidModels.register(event, ModFluids.MOLTEN_AMETHYST, fluidId("fluid/molten/ore/amethyst"));
        FluidModels.register(event, ModFluids.MOLTEN_BLAZE,    fluidId("fluid/molten/blaze"));
    }

    private static ResourceLocation fluidId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, path);
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {

        for (HephaestusFluids.Material material : HephaestusFluids.Material.values()) {
            FluidSet set = HephaestusFluids.SETS.get(material);
            if (set == null) continue;

            ItemBlockRenderTypes.setRenderLayer(set.source.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(set.flowing.get(), RenderType.translucent());
        }

        setFluidTranslucent(ModFluids.MOLTEN_COBALT);
        setFluidTranslucent(ModFluids.MOLTEN_QUARTZ);
        setFluidTranslucent(ModFluids.MOLTEN_DIAMOND);
        setFluidTranslucent(ModFluids.MOLTEN_EMERALD);
        setFluidTranslucent(ModFluids.MOLTEN_AMETHYST);

        setFluidTranslucent(ModFluids.MOLTEN_BLAZE);

        ItemBlockRenderTypes.setRenderLayer(ModBlocks.CLEAR_GLASS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.SEARED_TINTED_GLASS.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.SEARED_GLASS.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.CLEAR_TINTED_GLASS.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.CLEAR_STAINED_GLASS.get(), RenderType.translucent());
    }

    public static void registerConflictScreen() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ClientModEvents::showErrorScreen);
    }

    public static void showErrorScreen(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.TitleScreen) {
            net.minecraft.client.Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.ConfirmScreen(
                    (clique) -> net.minecraft.client.Minecraft.getInstance().stop(),
                    net.minecraft.network.chat.Component.translatable("gui.hephaestus.conflict.title"),
                    net.minecraft.network.chat.Component.translatable("gui.hephaestus.conflict.description")
            ));
        }
    }

    @SuppressWarnings("deprecation")
    private static void setFluidTranslucent(FluidSet fluid) {
        ItemBlockRenderTypes.setRenderLayer(fluid.source.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(fluid.flowing.get(), RenderType.translucent());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        if (TitamMods.hasConflict) return;

        for (com.titammods.registry.HephaestusFluids.Material material : com.titammods.registry.HephaestusFluids.Material.values()) {
            FluidSet set = com.titammods.registry.HephaestusFluids.SETS.get(material);
            if (set == null) continue;

            event.register((stack, tintIndex) -> {
                return tintIndex == 1 ? material.tint() : 0xFFFFFFFF;
            }, set.bucket.get());
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        if (TitamMods.hasConflict) return;

        event.registerBlockEntityRenderer(ModBlockEntities.FAUCET.get(), FaucetRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SMELETRY_TANK.get(), SmelteryTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MELTER.get(), MelterRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BASIN.get(), BasinRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TABLE.get(), TableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SMELTERY_CONTROLLER.get(), com.titammods.client.render.SmelteryControllerRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        if (TitamMods.hasConflict) return;

        event.register(ModMenus.MELTER_MENU.get(), MelterScreen::new);
        event.register(com.titammods.setup.ModMenus.SMELTERY_MENU.get(), com.titammods.client.screen.SmelteryScreen::new);
    }
}