package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShanheSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ShanheConstants.MOD_ID);

    public static final RegistryObject<SoundEvent> QI_LAMP_HUM = register("qi_lamp_hum");
    public static final RegistryObject<SoundEvent> QI_LAMP_INDUCT = register("qi_lamp_induct");
    public static final RegistryObject<SoundEvent> MEDITATION_MAT_SIT = register("meditation_mat_sit");
    public static final RegistryObject<SoundEvent> SWORD_JIANQIU = register("sword_jianqiu");

    private ShanheSounds() {}

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ShanheConstants.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
