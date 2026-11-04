//package com.lum.extractionlooter.datagen;
//
//import com.lum.extractionlooter.worldgen.ExtractionLooterWorldgenProvider;
//import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
//import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
//import net.minecraft.core.RegistrySetBuilder;
//import net.minecraft.core.registries.Registries;
//
//public class ExtractionLooterDataGenerator implements DataGeneratorEntrypoint {
//    @Override
//    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
//        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
//        pack.addProvider(ExtractionLooterWorldgenProvider::new);
//    }
//
//    @Override
//    public void buildRegistry(RegistrySetBuilder registryBuilder) {
//        DataGeneratorEntrypoint.super.buildRegistry(registryBuilder);
//
//        registryBuilder.add(Registries.FEATURE, ExampleModWorldConfiguredFeatures::configure);
//        registryBuilder.add(Registries.PLACED_FEATURE, ExampleModWorldPlacedFeatures::configure);
//    }
//}
