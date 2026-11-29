package com.fiskmods.heroes.pack.accessor;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.pack.JSHero;
import com.fiskmods.heroes.pack.TestPacks;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Accessors de JS: chama todas as funções que os scripts dos 67 heróis registram (tick, damage profile, hasProperty,
 * isModifierEnabled, keyBindFuncs...) com o jogador "nulo" (JSPlayer.NULL), que responde valores padrão. Assim todo
 * método que um script chama em entity/manager/modifier precisa existir com a assinatura certa no Java, senão o
 * Nashorn acusa "has no such function" ou "is not a function".
 */
class ScriptCallsTest {
    @BeforeAll
    static void init() throws Exception {
        TestPacks.reloadDefault();
    }

    private static JSHero outer(Hero hero) throws Exception {
        Field f = hero.getClass().getDeclaredField("this$0");
        f.setAccessible(true);
        return (JSHero)f.get(hero);
    }


    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void allScriptFunctionsResolve() throws Exception {
        List<String> failures = new ArrayList<>();
        int calls = 0;
        JSModifier modifier = hero0Modifier();
        JSRule rule = JSRule.wrap((Rule<Object>)Rule.REGISTRY.iterator().next(), null);

        for (Hero hero : Hero.REGISTRY) {
            if (!(hero.getClass().getEnclosingClass() == JSHero.class)) {
                continue;
            }
            JSHero js = outer(hero);
            for (Field f : JSHero.class.getDeclaredFields()) {
                f.setAccessible(true);
                Object value = f.get(js);
                List<Object> funcs = new ArrayList<>();
                if (value instanceof Map<?, ?> map) {
                    map.values().stream().filter(t -> t instanceof Function || t instanceof BiFunction).forEach(funcs::add);
                } else if (value instanceof Function || value instanceof BiFunction) {
                    funcs.add(value);
                }
                for (Object func : funcs) {
                    calls++;
                    try {
                        if (func instanceof BiFunction bi) {
                            Object second = switch (f.getName()) {
                                case "tickHandler", "keyBindingFuncs" -> JSDataManager.INSTANCE;
                                case "isModifierEnabled" -> modifier;
                                case "ruleValueModifier" -> rule;
                                case "onToggleMask" -> Boolean.TRUE;
                                default -> "MASK_TOGGLE";
                            };
                            bi.apply(JSPlayer.NULL, second);
                        } else {
                            ((Function)func).apply(JSPlayer.NULL);
                        }
                    } catch (Throwable t) {
                        String msg = String.valueOf(t.getMessage());
                        if (msg.contains("no such function") || msg.contains("is not a function") || msg.contains("Can't find method") || msg.contains("Can not invoke method")) {
                            failures.add(hero.getName() + "." + f.getName() + ": " + msg);
                        }
                    }
                }
            }
        }

        assertTrue(calls > 100, "poucas funções encontradas: " + calls);
        assertTrue(failures.isEmpty(), String.join("\n", failures));
    }

    /** Os nomes de métodos que os scripts de dados chamam em entity/manager/hero... existem em alguma classe da API. */
    @Test
    void scriptMethodNamesExist() throws Exception {
        Set<String> api = new HashSet<>();
        for (Class<?> c : new Class<?>[]{JSHero.class, JSDataManager.class, JSItem.class, JSWorld.class, JSBlock.class, JSLocation.class,
            JSNBT.class, JSNBTList.class, JSModifier.class, JSRule.class, JSVector2.class, JSVector3.class, JSCoords.class, JSQuiver.class,
            JSDamageSource.class, JSTeam.class, JSSound.class, JSControlPoint.class, JSAttributeProfile.class, JSPower.class, JSAnimal.class,
            com.fiskmods.heroes.pack.accessor.entity.JSPlayer.class, com.fiskmods.heroes.pack.accessor.entity.JSTentacle.class,
            com.fiskmods.heroes.pack.accessor.entity.JSShadowDome.class, com.fiskmods.heroes.pack.accessor.entity.JSDisplayEntity.class,
            com.fiskmods.heroes.pack.accessor.entity.JSSheep.class, com.fiskmods.heroes.pack.accessor.entity.JSSkeleton.class,
            com.fiskmods.heroes.pack.accessor.entity.JSSlime.class, com.fiskmods.heroes.pack.accessor.entity.JSTameable.class,
            com.fiskmods.heroes.pack.accessor.entity.JSCactus.class, com.fiskmods.heroes.pack.accessor.entity.JSOwnable.class}) {
            for (Method m : c.getMethods()) {
                api.add(m.getName());
            }
        }
        // funções e propriedades do próprio JavaScript e as funções dos arquivos externos (implement)
        api.addAll(List.of("push", "forEach", "map", "filter", "indexOf", "toFixed", "floor", "ceil", "min", "max", "abs", "sin", "cos",
            "sqrt", "random", "round", "pow", "atan2", "apply", "call", "hasOwnProperty", "concat", "join", "slice", "split", "substring",
            "startsWith", "endsWith", "includes", "some", "every", "reduce", "keys", "charAt", "toLowerCase", "toUpperCase", "replace",
            "sort", "splice", "reverse", "test", "exp", "log", "sign", "trunc", "parse", "stringify", "tan", "find", "shift", "pop"));
        Path data = Path.of(System.getProperty("fiskheroes.projectDir", "."), "src/main/resources/assets/fiskheroes/data");
        Set<String> defined = new HashSet<>();
        Map<String, String> calls = new TreeMap<>();
        try (Stream<Path> files = Files.walk(data)) {
            for (Path p : files.filter(t -> t.toString().endsWith(".js")).toList()) {
                String src = Files.readString(p).replaceAll("//.*", "").replaceAll("\"(?:[^\"\\\\]|\\\\.)*\"", "\"\"");
                // funções declaradas e métodos de objetos literais ("get: (entity) => ...")
                Matcher fn = Pattern.compile("function\\s+(\\w+)|(\\w+)\\s*:\\s*(?:function|\\()").matcher(src);
                while (fn.find()) {
                    defined.add(fn.group(1) != null ? fn.group(1) : fn.group(2));
                }
                Matcher m = Pattern.compile("\\.(\\w+)\\(").matcher(src);
                while (m.find()) {
                    calls.putIfAbsent(m.group(1), data.relativize(p).toString());
                }
            }
        }
        List<String> missing = calls.entrySet().stream().filter(e -> !api.contains(e.getKey()) && !defined.contains(e.getKey()))
            .map(e -> e.getKey() + " (" + e.getValue() + ")").toList();
        assertTrue(missing.isEmpty(), "métodos chamados pelos scripts que não existem na API: " + missing);
    }

    private static JSModifier hero0Modifier() {
        for (Hero hero : Hero.REGISTRY) {
            ModifierEntry e = hero.getModifierEntries().findFirst().orElse(null);
            if (e != null) {
                return JSModifier.wrap(e);
            }
        }
        return null;
    }
}
