package com.realms.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import java.util.Map;

public final class RealmsVisuals implements ClientModInitializer {
    private record Theme(int id, ParticleEffect particle, String a, String b, String ult) {}
    private static final Map<Integer, Theme> THEMES = Map.of(
        7101, new Theme(7101, ParticleTypes.FLAME, "Flame Dash", "Fire Ring", "Inferno"),
        7102, new Theme(7102, ParticleTypes.SNOWFLAKE, "Ice Wall", "Frost Pulse", "Blizzard"),
        7103, new Theme(7103, ParticleTypes.PORTAL, "Shadow Step", "Void Mark", "Rift"),
        7104, new Theme(7104, ParticleTypes.ELECTRIC_SPARK, "Thunder Dash", "Chain Spark", "Thunderstorm"),
        7105, new Theme(7105, ParticleTypes.HAPPY_VILLAGER, "Root Trap", "Nature Shield", "Ancient Roots"),
        7106, new Theme(7106, ParticleTypes.END_ROD, "Radiant Guard", "Light Burst", "Divine Sanctuary"));
    private Theme effect;
    private Vec3d origin;
    private Object world;
    private int frame, frames;
    private boolean ultimate;
    @Override public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (overlay || c.player == null || c.world == null) return;
            var tag = c.player.getMainHandStack().getNbt();
            if (tag == null) return;
            Theme t = THEMES.get(tag.getInt("CustomModelData"));
            if (t == null) return;
            String s = message.getString();
            boolean u = s.equals("ULTIMATE: " + t.ult() + "!");
            if (!u && !s.equals(t.a() + " activated.") && !s.equals(t.b() + " activated.")) return;
            effect = t; origin = c.player.getPos(); world = c.world;
            frame = 0; frames = u ? 6 : 3; ultimate = u;
        });
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (effect == null) return;
            if (c.world == null || c.player == null || c.world != world) { effect = null; world = null; return; }
            // One short effect at a time; no packets, entities or combat changes.
            int count = ultimate ? 6 : 4;
            double radius = .45 + frame * (ultimate ? .36 : .25);
            for (int i = 0; i < count; i++) {
                double angle = i * Math.PI * 2 / count + frame * .35;
                c.world.addParticle(effect.particle(), origin.x + Math.cos(angle)*radius,
                    origin.y + .18, origin.z + Math.sin(angle)*radius, 0, .015, 0);
            }
            if (++frame >= frames) { effect = null; world = null; }
        });
    }
}
