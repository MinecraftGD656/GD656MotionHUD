package org.mods.gd656motionhud;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Gd656motionhud.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // HUD移动配置
    private static final ForgeConfigSpec.ConfigValue<Float> MAX_OFFSET = BUILDER
            .comment("最大HUD偏移值")
            .define("maxOffset", 25.0f);

    private static final ForgeConfigSpec.ConfigValue<Float> DAMPING = BUILDER
            .comment("阻尼系数，控制回正速度")
            .define("damping", 0.25f);

    private static final ForgeConfigSpec.ConfigValue<Float> SENSITIVITY = BUILDER
            .comment("灵敏度系数，控制偏移量大小")
            .define("sensitivity", 0.1f);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    // 配置值的公开访问字段，使用默认值初始化
    public static float maxOffset = 25.0f;
    public static float damping = 0.25f;
    public static float sensitivity = 0.1f;

    // 配置加载事件处理器，同时处理Loading和Reloading事件
    @SubscribeEvent
    public static void onConfigLoad(final ModConfigEvent event) {
        // 从配置中加载值
        maxOffset = MAX_OFFSET.get();
        damping = DAMPING.get();
        sensitivity = SENSITIVITY.get();
    }

    public static void updateConfig(String option, float value) {
        switch (option.toLowerCase()) {
            case "maxoffset" -> {
                MAX_OFFSET.set(value);
                maxOffset = value;
            }
            case "damping" -> {
                DAMPING.set(value);
                damping = value;
            }
            case "sensitivity" -> {
                SENSITIVITY.set(value);
                sensitivity = value;
            }
            default -> {
            }
        }
    }

    public static void resetConfig() {
        MAX_OFFSET.set(25.0f);
        DAMPING.set(0.25f);
        SENSITIVITY.set(0.1f);
        maxOffset = 25.0f;
        damping = 0.25f;
        sensitivity = 0.1f;
    }
}
