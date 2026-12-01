package com.tacloot;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.BiomeLoadingEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(TacLootMod.MODID)
public class TacLootMod {
    public static final String MODID = "tacloot";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MODID);
    public static final RegistryObject<Feature<NoFeatureConfig>> LOOT_POINT =
            FEATURES.register("loot_point", LootPointFeature::new);

    private static ConfiguredFeature<?, ?> lootPointConfigured;

    public TacLootMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        FEATURES.register(bus);
        bus.addListener(this::commonSetup);
        bus.addListener(this::loadComplete);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TacLootConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            lootPointConfigured = LOOT_POINT.get().configured(IFeatureConfig.NONE);
            Registry.register(WorldGenRegistries.CONFIGURED_FEATURE,
                    new ResourceLocation(MODID, "loot_point"), lootPointConfigured);
        });
    }

    private void loadComplete(FMLLoadCompleteEvent event) {
        if (!ModList.get().isLoaded("tac")) {
            LOGGER.warn("TAC (modid 'tac') nao encontrado: nenhum ponto de loot sera gerado.");
        }
        event.enqueueWork(TacItems::reload);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category cat = event.getCategory();
        if (cat == Biome.Category.NETHER || cat == Biome.Category.THEEND
                || cat == Biome.Category.OCEAN || cat == Biome.Category.RIVER
                || cat == Biome.Category.NONE) {
            return;
        }
        if (lootPointConfigured != null) {
            event.getGeneration().addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, lootPointConfigured);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        LootCommand.register(event.getDispatcher());
    }
}
