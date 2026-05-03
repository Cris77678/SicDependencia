package com.sic.music;

import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

import java.util.List;
import java.util.UUID;

/**
 * Puente de música entre SIC y CobbleGames.
 *
 * Envía paquetes de sonido (PlaySoundS2CPacket / StopSoundS2CPacket) a los
 * clientes desde el hilo del servidor. No requiere código de cliente en el
 * servidor — los paquetes son parte del protocolo estándar de Minecraft.
 *
 * CobbleGames llama a esta clase a través de MusicManager; nunca directamente.
 */
public final class SicMusicBridge {

    private SicMusicBridge() {}

    // ─── Música — acepta SoundEvent directo ──────────────────────────────────

    public static void startMusic(MinecraftServer server, List<UUID> playerIds,
                                  SoundEvent sound, float volume) {
        startMusic(server, playerIds, RegistryEntry.of(sound), volume);
    }

    public static void startMusicTo(ServerPlayerEntity player, SoundEvent sound, float volume) {
        playSoundToPlayer(player, RegistryEntry.of(sound), SoundCategory.MUSIC, volume, 1.0f);
    }

    // ─── Música — acepta RegistryEntry<SoundEvent> ───────────────────────────

    public static void startMusic(MinecraftServer server, List<UUID> playerIds,
                                  RegistryEntry<SoundEvent> sound, float volume) {
        for (UUID uuid : playerIds) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(uuid);
            if (p != null) playSoundToPlayer(p, sound, SoundCategory.MUSIC, volume, 1.0f);
        }
    }

    public static void startMusicTo(ServerPlayerEntity player,
                                    RegistryEntry<SoundEvent> sound, float volume) {
        playSoundToPlayer(player, sound, SoundCategory.MUSIC, volume, 1.0f);
    }

    public static void stopMusic(MinecraftServer server, List<UUID> playerIds) {
        for (UUID uuid : playerIds) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(uuid);
            if (p != null) stopMusicFor(p);
        }
    }

    public static void stopMusicFor(ServerPlayerEntity player) {
        player.networkHandler.sendPacket(new StopSoundS2CPacket(null, SoundCategory.MUSIC));
    }

    // ─── Privado ──────────────────────────────────────────────────────────────

    private static void playSoundToPlayer(ServerPlayerEntity player,
                                          RegistryEntry<SoundEvent> sound,
                                          SoundCategory category,
                                          float volume, float pitch) {
        player.networkHandler.sendPacket(new PlaySoundS2CPacket(
            sound, category,
            player.getX(), player.getY(), player.getZ(),
            volume, pitch,
            player.getRandom().nextLong()
        ));
    }
}
