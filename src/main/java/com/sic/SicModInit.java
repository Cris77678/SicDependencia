package com.sic;

import com.sic.music.MinigameSounds;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entrypoint compartido (cliente Y servidor) de SIC.
 *
 * Registra todos los SoundEvents de CobbleGames durante la fase de inicialización
 * de mods, ANTES de que los registros de Minecraft se congelen.
 *
 * MOTIVO: Los SoundEvents deben registrarse en Registries.SOUND_EVENT durante
 * ModInitializer.onInitialize() o ClientModInitializer.onInitializeClient().
 * Si la clase MinigameSounds se cargara tarde (p.ej. al crear el primer juego),
 * el registro ya estaría congelado y lanzaría IllegalStateException.
 *
 * FIX-E: Mover el registro a este entrypoint "main" garantiza que ocurra
 * en el momento correcto tanto en cliente como en servidor dedicado.
 */
public class SicModInit implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("sic");

    @Override
    public void onInitialize() {
        LOGGER.info("[SIC] Registrando SoundEvents de CobbleGames (cliente+servidor)...");
        MinigameSounds.registerAll();
        LOGGER.info("[SIC] SoundEvents registrados ({} eventos).", 8); // MUSIC_* × 6 + COUNTDOWN + VICTORY
    }
}
