package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.FiskHeroes;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Data Attachments: substituem o IExtendedEntityProperties da 1.7.10. */
public final class SHAttachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTER = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, FiskHeroes.MODID);

    /**
     * Na morte o original copiava o objeto inteiro (PlayerEvent.Clone), inclusive variáveis que não vão pro NBT;
     * o copyHandler faz o mesmo, em vez do padrão (gravar e ler de novo).
     */
    public static final Supplier<AttachmentType<SHPlayerData>> PLAYER_DATA = REGISTER.register("player_data",
            () -> AttachmentType.serializable(SHPlayerData::new).copyOnDeath().copyHandler((data, holder, provider) -> {
                SHPlayerData copy = new SHPlayerData(holder);
                copy.copy(data);
                return copy;
            }).build());

    public static final Supplier<AttachmentType<SHEntityData>> ENTITY_DATA = REGISTER.register("entity_data",
            () -> AttachmentType.serializable(SHEntityData::new).build());

    private SHAttachments() {
    }
}
