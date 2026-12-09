package com.resolve.resolve.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.resolve.resolve.ResolveMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModKeybinds {
    public static final String CATEGORY = "key.categories.resolve";

    public static final KeyMapping TOGGLE_VIGOR = create("toggle_vigor", GLFW.GLFW_KEY_V);
    public static final KeyMapping TOGGLE_IMPACT = create("toggle_impact", GLFW.GLFW_KEY_Z);
    public static final KeyMapping EIDOLON_RADIAL = create("eidolon_radial", GLFW.GLFW_KEY_H);
    public static final KeyMapping TOGGLE_CONDUIT = create("toggle_conduit", GLFW.GLFW_KEY_J);
    public static final KeyMapping TOGGLE_DOMAIN = create("toggle_domain", GLFW.GLFW_KEY_G);
    public static final KeyMapping NECROMANCY_ACTION = create("necromancy_action", GLFW.GLFW_KEY_K);

    private static KeyMapping create(String name, int keyCode) {
        return new KeyMapping(
                "key.resolve." + name,
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                keyCode,
                CATEGORY
        );
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_VIGOR);
        event.register(TOGGLE_IMPACT);
        event.register(EIDOLON_RADIAL);
        event.register(TOGGLE_CONDUIT);
        event.register(TOGGLE_DOMAIN);
        event.register(NECROMANCY_ACTION);
    }
}
