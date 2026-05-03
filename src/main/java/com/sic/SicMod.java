package com.sic;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entrypoint de CLIENTE para SIC.
 *
 * El registro de SoundEvents se hace en SicModInit (entrypoint "main"),
 * que se ejecuta en ambos lados ANTES de que los registros se congelen.
 *
 * Este entrypoint solo existe para futuras inicializaciones exclusivas del cliente
 * (p.ej. renderizado personalizado de música, HUD, etc.).
 */
public class SicMod implements ClientModInitializer {

    public static final String MOD_ID = "sic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        // FIX-E: el registro de SoundEvents ya fue hecho por SicModInit.onInitialize().
        // No llamar MinigameSounds.registerAll() aquí para evitar doble registro.
        LOGGER.info("[SIC] Cliente inicializado. Assets de música listos.");
    }
}
