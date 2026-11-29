package com.fiskmods.heroes.common.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Configuração. No original havia um único arquivo (SHConfig + SHClientConfig + SHWorldConfig + SyncedConfig)
 * e a parte "synced" era enviada aos clientes por pacote. Na 1.21:
 * <ul>
 *   <li>SERVER: fica salvo por mundo e é sincronizado com os clientes automaticamente (substitui o SyncedConfig);</li>
 *   <li>CLIENT: opções visuais e de HUD;</li>
 *   <li>STARTUP: lido logo na inicialização (flags do motor de JavaScript).</li>
 * </ul>
 * Saíram: os IDs de encantamento (registros não usam mais IDs numéricos), as raridades de geração de mundo
 * (viram JSON de worldgen em data/fiskheroes/worldgen) e a lista "Unphasable Blocks", que virou a tag de blocos
 * {@code #fiskheroes:unphasable} (editável por datapack).
 */
public final class SHConfig {
    public static final Server SERVER;
    public static final ModConfigSpec SERVER_SPEC;
    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Startup STARTUP;
    public static final ModConfigSpec STARTUP_SPEC;

    static {
        ModConfigSpec.Builder server = new ModConfigSpec.Builder();
        SERVER = new Server(server);
        SERVER_SPEC = server.build();

        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        CLIENT = new Client(client);
        CLIENT_SPEC = client.build();

        ModConfigSpec.Builder startup = new ModConfigSpec.Builder();
        STARTUP = new Startup(startup);
        STARTUP_SPEC = startup.build();
    }

    private SHConfig() {
    }

    /** Valor seguro mesmo fora do jogo (ex.: testes), quando a config ainda não foi carregada. */
    public static boolean jsOptimisticTypes() {
        return STARTUP_SPEC.isLoaded() && STARTUP.jsOptimisticTypes.get();
    }

    /** Opções lidas antes do mundo carregar e que exigem reiniciar o jogo. */
    public static final class Startup {
        public final ModConfigSpec.BooleanValue jsOptimisticTypes;

        Startup(ModConfigSpec.Builder b) {
            b.push("general");
            jsOptimisticTypes = b.comment("Whether or not the \"optimistic-types\" flag should be enabled for the JavaScript Nashorn engine.",
                            "Disabling it may or may not improve load times, possibly at a cost of overall performance.")
                    .translation("fiskheroes.configuration.jsOptimisticTypes")
                    .define("jsOptimisticTypes", false);
            b.pop();
        }
    }

    public static final class Server {
        public final ModConfigSpec.IntValue qrSpread;

        Server(ModConfigSpec.Builder b) {
            b.push("general");
            qrSpread = b.comment("How large of an area will players be spread out over when they first enter the Quantum Realm? (Values are entered in blocks.)")
                    .translation("fiskheroes.configuration.qrSpread")
                    .defineInRange("qrSpread", 8000, -30000000, 30000000);
            b.pop();
        }
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue useMiles;
        public final ModConfigSpec.BooleanValue showKeys;
        public final ModConfigSpec.BooleanValue databaseBranchPruning;
        public final ModConfigSpec.IntValue heroRendererTimeout;
        public final ModConfigSpec.EnumValue<ScreenCorner> hudAlign;
        public final ModConfigSpec.EnumValue<ScreenSide> quiverHotbarAlign;
        public final ModConfigSpec.EnumValue<PerspectivePredicate> oldLightning;
        public final ModConfigSpec.EnumValue<PerspectivePredicate> screenTilt;
        public final ModConfigSpec.EnumValue<KeySetup> keySetup;

        Client(ModConfigSpec.Builder b) {
            b.push("client");
            useMiles = b.comment("If enabled, speed will be displayed using miles per hour rather than kilometers per hour.")
                    .define("useMiles", false);
            showKeys = b.comment("If enabled, the keys used for the worn suit will be displayed in the top-left of the screen.")
                    .define("showKeys", true);
            databaseBranchPruning = b.comment("Whether or not branches of duplicate nodes should be hidden and displayed as a single \"branch node\" in the Suit Database.")
                    .define("pruneSuitDatabaseBranches", true);
            heroRendererTimeout = b.comment("How long (in milliseconds) loading a HeroRenderer model is allowed to take before throwing an error.")
                    .defineInRange("heroRendererTimeout", 10000, 0, 60000);
            hudAlign = b.comment("The corner of the screen with which the heads up display will be aligned.")
                    .defineEnum("hudAlign", ScreenCorner.TOP_RIGHT);
            quiverHotbarAlign = b.comment("The side of the screen with which the quiver hotbar will be aligned.")
                    .defineEnum("quiverHotbarAlign", ScreenSide.RIGHT);
            oldLightning = b.comment("The circumstances under which the old rendering for speedster lightning will be used instead.")
                    .defineEnum("oldLightningRendering", PerspectivePredicate.NEVER);
            screenTilt = b.comment("Should the screen tilt when boosting and turning with Controlled Flight?")
                    .defineEnum("controlledFlightScreenTilting", PerspectivePredicate.ALWAYS);
            keySetup = b.comment("The default keybind scheme to be used for suits.")
                    .defineEnum("keySetup", KeySetup.CVBFG);
            b.pop();
        }
    }

    public enum ScreenCorner {
        TOP_RIGHT(true, false), TOP_LEFT(true, true), BOTTOM_RIGHT(false, false), BOTTOM_LEFT(false, true);

        public final boolean top;
        public final boolean left;

        ScreenCorner(boolean top, boolean left) {
            this.top = top;
            this.left = left;
        }
    }

    public enum ScreenSide {
        RIGHT, LEFT
    }

    public enum PerspectivePredicate {
        NEVER, THIRD_PERSON_ONLY, FIRST_PERSON_ONLY, ALWAYS
    }

    /** Esquemas de teclas do original. Os números eram códigos LWJGL2; aqui ficam como letras (GLFW resolve na Fase 3). */
    public enum KeySetup {
        CVBFG("C", "V", "B", "F", "G"),
        CVBNM("C", "V", "B", "N", "M"),
        NMJKH("N", "M", "J", "K", "H"),
        XCVBN("X", "C", "V", "B", "N");

        public final List<String> keys;

        KeySetup(String... keys) {
            this.keys = List.of(keys);
        }
    }
}
