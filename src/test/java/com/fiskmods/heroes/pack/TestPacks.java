package com.fiskmods.heroes.pack;

import java.nio.file.Files;

/** Ajuda dos testes: refaz o reload padrão (só o heropack do mod), como o jogo faz no setup. */
public final class TestPacks {
    private TestPacks() {
    }

    public static int reloadDefault() throws Exception {
        HeroPackEngine.getWarnings().clear();
        HeroPackEngine.getNavigator().reset();
        return HeroPackLoader.INSTANCE.reload(Files.createTempDirectory("fiskheroes-packs"), true, null);
    }
}
