package com.fiskmods.heroes.pack.js;

/**
 * Opções do motor de JavaScript. Ficam separadas do {@link JSExecutor} para serem definidas
 * (a partir da config STARTUP) antes de o motor ser criado, sem depender do NeoForge.
 */
public final class JSEngineOptions {
    public static volatile boolean optimisticTypes = false;

    private JSEngineOptions() {
    }
}
