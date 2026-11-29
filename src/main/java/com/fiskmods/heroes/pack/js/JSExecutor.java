package com.fiskmods.heroes.pack.js;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.stream.Collectors;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

/**
 * Motor de JavaScript dos heropacks.
 * <p>
 * No 1.7.10 o Nashorn vinha dentro do Java 8 ({@code jdk.nashorn}) e era carregado por reflexão.
 * O Java 21 não traz mais o Nashorn, então o port embute o Nashorn standalone ({@code org.openjdk.nashorn}).
 * As flags são as mesmas do original: {@code --no-java} impede os scripts de acessar classes Java.
 */
public enum JSExecutor {
    INSTANCE;

    private final ScriptEngine engine;

    JSExecutor() {
        String[] args = {"--optimistic-types=" + JSEngineOptions.optimisticTypes, "--no-java"};
        this.engine = new NashornScriptEngineFactory().getScriptEngine(args, JSExecutor.class.getClassLoader());
    }

    public static ScriptEngine engine() {
        return INSTANCE.engine;
    }

    public static Bindings createBindings() {
        return INSTANCE.engine.createBindings();
    }

    public static Bindings copyBindings(Bindings b) {
        Bindings copy = INSTANCE.engine.createBindings();
        copy.putAll(b);
        return copy;
    }

    public static CompiledScript compile(String script) throws ScriptException {
        return ((Compilable) INSTANCE.engine).compile(JSArrowFuncConverter.convert(script));
    }

    public static CompiledScript compile(Reader reader) throws ScriptException, IOException {
        try (BufferedReader in = new BufferedReader(reader)) {
            return compile(in.lines().collect(Collectors.joining("\n", "", "\n")));
        }
    }
}
