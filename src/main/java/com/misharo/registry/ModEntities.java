package com.misharo.registry;

import com.misharo.MiSharoMod;
import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Entity registration (Chapter 12 — Entity System).
 */
public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MiSharoMod.MOD_ID);

    public static final RegistryObject<EntityType<MiSharoEntity>> MI_SHARO = ENTITIES.register("misharo",
            () -> EntityType.Builder.of(MiSharoEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.75F)          // width x height (Chapter 1 — الشكل)
                    .clientTrackingRange(10)
                    .build("misharo"));

    private ModEntities() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(MI_SHARO.get(), MiSharoEntity.createAttributes().build());
    }
}
