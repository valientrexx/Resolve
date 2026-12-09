package com.resolve.resolve.attribute;

import com.resolve.resolve.ResolveMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, ResolveMod.MOD_ID);

    public static final RegistryObject<Attribute> DAMAGE_REDUCTION = ATTRIBUTES.register(
            "damage_reduction",
            () -> new RangedAttribute("attribute.name.resolve.damage_reduction", 0.0, 0.0, 1.0).setSyncable(true)
    );

    private ModAttributes() {
    }

    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, DAMAGE_REDUCTION.get());
    }
}
