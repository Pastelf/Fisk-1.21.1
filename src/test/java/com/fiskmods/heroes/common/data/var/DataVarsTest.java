package com.fiskmods.heroes.common.data.var;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.pack.ReloadContainer;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.pack.TestPacks;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Sistema de DataVars (camada 2): registro, IDs de rede e serialização, sem precisar do jogo rodando. */
@SuppressWarnings({"rawtypes", "unchecked"})
class DataVarsTest {
    private static int staticCount;

    @BeforeAll
    static void init() {
        DataVar.init();
        new CommonProxy().registerAdapters();
        // o mod já carregou os heropacks no setup; as variáveis dinâmicas do heropack.json ficam de fora da conta
        DataVar.REGISTRY.inject(new ReloadContainer());
        staticCount = DataVar.REGISTRY.size();
    }

    @AfterAll
    static void restorePacks() throws Exception {
        TestPacks.reloadDefault(); // devolve os registros ao estado do jogo para os outros testes
    }

    private static int expectedStaticCount() {
        int n = 0;
        for (Field field : Vars.class.getFields()) {
            if (DataVar.class.isAssignableFrom(field.getType())) {
                n += DataVarInterp.class.isAssignableFrom(field.getType()) ? 2 : 1; // as interpoladas registram também a prev_
            }
        }
        return n;
    }

    @Test
    void registersEveryVarWithConsecutiveIds() {
        assertEquals(expectedStaticCount(), staticCount);
        int i = 0;
        for (DataVar<?> var : DataVar.REGISTRY) {
            assertEquals(i++, DataVar.REGISTRY.getIDForObject(var));
            assertNotNull(var.getTypeClass(), var.toString());
        }
        assertSame(Vars.SPEED, DataVar.getDataFromName("fiskheroes:speed"));
        assertSame(Vars.HEAT_VISION_LENGTH.getPrevData(), DataVar.getDataFromName("fiskheroes:prev_heat_vision_length"));
        assertEquals("fiskheroes:flying", Vars.FLYING.toString());
    }

    @Test
    void resolvesGenericTypes() {
        assertEquals(Byte.class, Vars.SPEED.getTypeClass().getType());
        assertEquals(List.class, Vars.TENTACLES.getTypeClass().getType());
        assertEquals(Integer.class, Vars.TENTACLES.getTypeClass().getParam().getType());
        assertEquals(Double.class, Vars.HEAT_VISION_LENGTH.getPrevData().getTypeClass().getType());
        assertEquals(DimensionalCoords.class, Vars.QR_ORIGIN.getTypeClass().getType());
    }

    @Test
    void flagsMatchOriginal() {
        assertTrue(Vars.SPEED.shouldSaveNBT() && Vars.SPEED.shouldSyncBytes() && Vars.SPEED.shouldResetOnDeath());
        assertFalse(Vars.SHIELD_COOLDOWN.shouldSaveNBT());
        assertTrue(Vars.FLYING.shouldResetWithoutSuit() && Vars.FLYING.shouldResetWithoutPredicate());
        assertFalse(Vars.SUPERHERO_LANDING.hasPerms(net.neoforged.fml.LogicalSide.CLIENT));
        assertFalse(Vars.SPODERMEN.hasPerms(net.neoforged.fml.LogicalSide.CLIENT));
        assertTrue(Vars.SPODERMEN.hasPerms(net.neoforged.fml.LogicalSide.SERVER));
    }

    private static <T> T roundTrip(Object value, ClassType<T> type) {
        ByteBuf buf = Unpooled.buffer();
        SaveHelper.toBytes(buf, value);
        T result = SaveHelper.fromBytes(buf, type);
        assertEquals(0, buf.readableBytes(), "sobrou byte na leitura de " + value);
        return result;
    }

    @Test
    void bytesRoundTrip() {
        assertEquals((byte)7, roundTrip((byte)7, new ClassType<>(Byte.class)));
        assertEquals((short)-3, roundTrip((short)-3, new ClassType<>(Short.class)));
        assertEquals(1.5F, roundTrip(1.5F, new ClassType<>(Float.class)));
        assertEquals(true, roundTrip(true, new ClassType<>(Boolean.class)));
        assertEquals("açaí", roundTrip("açaí", new ClassType<>(String.class)));
        assertNull(roundTrip(null, new ClassType<>(String.class)));
        assertEquals(List.of(1, 2, 3), roundTrip(new ArrayList<>(List.of(1, 2, 3)), Vars.TENTACLES.getTypeClass()));

        DimensionalCoords coords = new DimensionalCoords(1, 64, -5, Level.NETHER);
        assertEquals(coords, roundTrip(coords, new ClassType<>(DimensionalCoords.class)));
        assertNotNull(roundTrip(new CooldownContainer(), new ClassType<>(CooldownContainer.class)));
    }

    @Test
    void nbtRoundTrip() {
        DimensionalCoords coords = new DimensionalCoords(10, 20, 30, Level.END);
        Tag tag = SaveHelper.writeToNBT(coords);
        assertEquals(coords, SaveHelper.readFromNBT(tag, new ClassType<>(DimensionalCoords.class)));
        assertEquals((byte)4, SaveHelper.readFromNBT(SaveHelper.writeToNBT((byte)4), new ClassType<>(Byte.class)));
        assertEquals(true, SaveHelper.readFromNBT(SaveHelper.writeToNBT(true), new ClassType<>(Boolean.class)));
        assertEquals(List.of(4, 5), SaveHelper.readFromNBT(SaveHelper.writeToNBT(List.of(4, 5)), Vars.TENTACLES.getTypeClass()));
    }

    @Test
    void containerRoundTrip() {
        Map<DataVar, Object> data = new HashMap<>();
        data.put(Vars.SPEED, (byte)9);
        data.put(Vars.FLYING, true);
        data.put(Vars.DISGUISE, "batman");
        data.put(Vars.HEAT_VISION_LENGTH, 3.25);

        ByteBuf buf = Unpooled.buffer();
        DataContainer.toBytes(buf, data);
        Map<DataVar, Object> read = new HashMap<>();
        DataContainer.fromBytes(buf, read);
        assertEquals(0, buf.readableBytes());
        assertEquals(data, read);

        DataContainer container = new DataContainer(DataSyncer.NONE);
        data.forEach(container::put);
        CompoundTag nbt = container.writeToNBT(new CompoundTag(), null);
        DataContainer loaded = new DataContainer(DataSyncer.NONE);
        loaded.readFromNBT(nbt, null);
        assertEquals((byte)9, loaded.get(Vars.SPEED));
        assertEquals("batman", loaded.get(Vars.DISGUISE));
        assertEquals(Vars.HEAT_VISION_LENGTH.getDefault(), loaded.get(Vars.HEAT_VISION_LENGTH)); // só sync, não vai pro NBT
    }

    @Test
    void dynamicVarsAreInjectedAndRemoved() {
        ReloadContainer reload = new ReloadContainer();
        Map<String, Object> vars = new LinkedHashMap<>();
        vars.put("test_timer", "FLOAT_INTERP");
        vars.put("test_flag", Map.of("type", "BOOLEAN", "default", true, "resetWithoutSuit", "true"));
        reload.processDataVars(vars, "fiskheroes");
        DataVar.REGISTRY.inject(reload);

        DataVar flag = DataVar.getDataFromName("fiskheroes:dyn/test_flag");
        DataVar timer = DataVar.getDataFromName("fiskheroes:dyn/test_timer");
        assertNotNull(flag);
        assertNotNull(timer);
        assertTrue(DataVar.REGISTRY.getIDForObject(flag) >= staticCount);
        assertEquals(true, flag.getDefault());
        assertTrue(flag.shouldResetWithoutSuit() && flag.shouldSyncBytes() && !flag.shouldSaveNBT());
        assertEquals(Float.class, timer.getTypeClass().getType());

        DataVar.REGISTRY.inject(new ReloadContainer()); // reload sem as variáveis: elas somem e os IDs continuam consecutivos
        assertNull(DataVar.getDataFromName("fiskheroes:dyn/test_flag"));
        assertEquals(staticCount, DataVar.REGISTRY.size());
        int i = 0;
        for (DataVar<?> var : DataVar.REGISTRY) {
            assertEquals(i++, DataVar.REGISTRY.getIDForObject(var));
        }
    }
}
