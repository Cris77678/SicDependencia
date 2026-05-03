package com.sic.music;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;

import java.util.List;
import java.util.UUID;

/**
 * Gestor de música de fondo para minijuegos — v2.1
 *
 * CARACTERÍSTICAS:
 * ─────────────────────────────────────────────────────────────────────────────
 * • Detección automática de duración: el primer tick que se reproduce una pista
 *   registra el momento; cuando pasan trackDurationTicks vuelve a enviar el sonido
 *   (loop seamless). Si trackDurationTicks es AUTO_DETECT (0), el loop nunca se
 *   dispara y la pista simplemente juega hasta que el cliente la termina.
 *
 * • FIX #4 — Fade-out simplificado:
 *   El protocolo de Minecraft no soporta control de volumen en tiempo real sobre
 *   un sonido ya reproducido. Reenviar PlaySoundS2CPacket con volumen reducido
 *   reinicia la canción desde el principio en lugar de bajarla gradualmente.
 *   stopWithFade() ahora detiene la música directamente con StopSoundS2CPacket,
 *   que es el comportamiento más limpio disponible en el protocolo vanilla.
 *   Si en el futuro se añade soporte de fade real (p.ej. via un mod cliente
 *   dedicado con canal de canal de mensajes custom), reemplazar stop() aquí.
 *
 * • Thread-safety: este objeto SOLO se llama desde el hilo del servidor
 *   (ServerTickEvents.END_SERVER_TICK). No usar desde hilos externos.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class MusicManager {

    /** Pasar como trackDurationTicks para deshabilitar el loop automático. */
    public static final int AUTO_DETECT = 0;

    // ─── Estado ───────────────────────────────────────────────────────────────

    private final SoundEvent music;
    private final int trackDurationTicks;
    private final float baseVolume;

    private enum State { IDLE, PLAYING }

    private State state       = State.IDLE;
    private int   loopCounter = 0;

    public MusicManager(SoundEvent music, int trackDurationTicks) {
        this(music, trackDurationTicks, 0.65f);
    }

    public MusicManager(SoundEvent music, int trackDurationTicks, float baseVolume) {
        this.music              = music;
        this.trackDurationTicks = trackDurationTicks;
        this.baseVolume         = baseVolume;
    }

    // ─── API pública ──────────────────────────────────────────────────────────

    /** Inicia la pista para todos los jugadores en la lista. */
    public void start(MinecraftServer server, List<UUID> playerIds) {
        state       = State.PLAYING;
        loopCounter = 0;
        SicMusicBridge.startMusic(server, playerIds, music, baseVolume);
    }

    /**
     * Inicia la pista para un jugador que se une tarde.
     * Si ya está en PLAYING no reinicia el loop global, solo le envía el sonido.
     */
    public void startFor(ServerPlayerEntity player) {
        if (state == State.PLAYING) {
            SicMusicBridge.startMusicTo(player, music, baseVolume);
        }
    }

    /**
     * Debe llamarse CADA TICK desde AbstractMinigame.onTick() mientras state==INGAME.
     * Gestiona loop automático — todo en el hilo del servidor.
     */
    public void tick(MinecraftServer server, List<UUID> playerIds) {
        if (state == State.PLAYING && trackDurationTicks > 0) {
            loopCounter++;
            if (loopCounter >= trackDurationTicks) {
                loopCounter = 0;
                SicMusicBridge.startMusic(server, playerIds, music, baseVolume);
            }
        }
    }

    /**
     * Detiene la música inmediatamente.
     */
    public void stop(MinecraftServer server, List<UUID> playerIds) {
        if (state == State.IDLE) return;
        state = State.IDLE;
        SicMusicBridge.stopMusic(server, playerIds);
    }

    /** Detiene la música para UN jugador (desconexión, salida). */
    public void stopFor(ServerPlayerEntity player) {
        SicMusicBridge.stopMusicFor(player);
    }

    /**
     * FIX #4: El protocolo vanilla no permite fade de volumen real sobre un
     * sonido activo. Este método detiene la música directamente en lugar de
     * reenviar la pista con volumen reducido (que reiniciaba la canción).
     * El nombre se mantiene para compatibilidad con AbstractMinigame.
     */
    public void stopWithFade(MinecraftServer server, List<UUID> playerIds) {
        stop(server, playerIds);
    }

    public boolean isPlaying() { return state == State.PLAYING; }
    public boolean isIdle()    { return state == State.IDLE; }

    // Mantener compatibilidad con código que consulte isFadingOut()
    public boolean isFadingOut() { return false; }
}
