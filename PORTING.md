# Fisk's Superheroes: port 1.7.10 → NeoForge 1.21.1

Mod original: **Fisk's Superheroes 2.4.0** (1.7.10), por FiskFille.
Port feito por Pedro Morales Assef, com permissão escrita do autor. Os créditos ficam na página do CurseForge.

- **Nome:** Fisk's Superheroes, igual ao original
- **Modid:** `fiskheroes`, igual ao original, para manter a compatibilidade com os heropacks
- **Alvo:** Minecraft 1.21.1, NeoForge 21.1.x, Java 21
- **Escopo:** só o núcleo. O BookAPI vem logo depois. FiskTag e Gameboii ficam fora por enquanto.

---

## Como continuar (em uma conversa nova)

Tudo o que é preciso para retomar está neste repositório; só o código original fica de fora.

**Preparar o ambiente**
1. Clonar o repositório e extrair o `fisk_src_legivel.zip` (código original decompilado, nomes MCP) em `reference/`. A pasta está no `.gitignore`: **nunca versionar**.
2. Fontes do Minecraft e da NeoForge para consulta: depois do primeiro build, estão em `build/moddev/artifacts/neoforge-21.1.268-sources.jar` (extrair numa pasta fora do repositório).
3. Se `resources.download.minecraft.net` estiver bloqueado na máquina, usar `-PofflineAssets` em todos os comandos do Gradle.

**Comandos**
- `./gradlew build test -PofflineAssets`: compila e roda os testes de unidade (rodam dentro do FML, com o mod carregado).
- `./gradlew runGameTestServer -PofflineAssets`: sobe um mundo, roda os GameTests (`src/gametest`) e sai. Tem que terminar com "All N required tests passed".
- `tools/`: os scripts de tradução e de stubs (ver `tools/README.md`).
- Os GameTests rodam num servidor dedicado: nada neles (nem a assinatura de um método da classe de teste) pode carregar classes de modelo/render do cliente (`HumanoidModel`, `ModelPart`, `PoseStack`, `HeroRenderer`, o `js.load` dos renderers). O efeito no modelo se testa nos testes de unidade (que rodam como cliente); o GameTest confere os dados com um jogador de verdade. Pelo mesmo motivo, as classes que os scripts de renderer veem (os `HeroEffect*`, os holders de recurso) não tocam em classes do cliente: o desenho fica na classe `Renderer` interna de cada efeito, que só é criada no render. Se o log do `runGameTestServer` mostrar "Attempted to load class ... for invalid dist DEDICATED_SERVER", alguma dessas classes vazou.
- Na máquina do Pedro (Windows): não há Python instalado (os scripts de `tools/` precisam dele; sem ele, editar à mão) e o git não tem nome/e-mail configurados; os commits usam `git -c user.name="Pedro Morales Assef" -c user.email="<o e-mail dos commits anteriores>"`. Copiar pastas inteiras do `reference/` para o repositório pode ser barrado pela checagem de permissões: copiar só os arquivos da camada ou pedir ao Pedro.

**Convenções**
- Mesmo pacote e mesmo nome de classe do original; nomes Mojang da 1.21.1.
- Tudo que fica para depois leva `// STUB(port): ...` dizendo o que falta e em que fase entra.
- Cada artefato do decompilador corrigido leva um comentário curto; cada mudança de comportamento por causa da 1.21 leva um comentário `Port:` e entra nas notas da camada aqui no PORTING.
- Ao terminar cada camada: `gradlew build test` (e os GameTests, quando a camada mexe em jogabilidade), depois commit e push direto no `main`, com mensagem em português, com o checklist deste arquivo atualizado no mesmo commit.
- FiskTag e Gameboii ficam de fora (stubs onde o núcleo depende deles).
- O Pedro testa no jogo pelo IntelliJ (`runClient`): ao fim de uma camada com algo visível, pedir o teste e dizer o que procurar no log. A confirmação dele entra no PORTING ("Confirmado no jogo").

**Onde parou:** Fase 5. Feitos: o traje do Flash no corpo, as animações `.fsk` do corpo em 3ª pessoa (máscara, corrida, as do `hero_basic`) e as duas propriedades que o Flash usa (tremor da câmera e o rastro `lightning_gold`, mais o "flicker" dos outros speedsters). O Flash está completo e confirmado no jogo. Depois vieram as texturas de todos os heróis (cada um com o próprio traje), as luzes dos trajes (`setLights`) e o pipeline de efeitos com os 4 efeitos que redesenham o corpo (`overlay`, `glowerlay`, `metal_heat`, `vibration`) e os ícones de cada herói no inventário, confirmados no jogo. Depois, os efeitos `shield`, `booster` e `model` e a lâmina (`ModifierBlade`); falta a confirmação no jogo, e o booster só aparece com o voo (`controlled_flight`, ainda stub). Depois, o sistema de feixes e formas e o efeito `lines`, mais o `ModifierShield`, confirmados no jogo com o escudo do Doutor Estranho. Ainda sem confirmação explícita: a lâmina do Agent Liberty (segurar C com a mão vazia) e da Arraia Negra DCEU (V) e o capacete da Arraia Negra (efeito `model`, na cabeça). Depois, os feixes contínuos (as propriedades de feixe, `EffectBeam`, `Mocap`, `Raytrace` e os modifiers de visão de calor, projeção de energia e raio carregado, com o dano em stub), confirmados no jogo. Depois, as fontes de dano do mod (Fase 4, camada 5: os 35 tipos de dano em `data/fiskheroes/damage_type`, as tags, as propriedades de dano e o `Griefing.melt`), com o dano dos feixes contínuos ligado, confirmados no jogo. Depois, o voo controlado (Fase 4, camada 6: `ModifierControlledFlight`, a física de voo pelo `MixinLivingEntity` no `travel` e a batida em paredes e mobs), que também liga os boosters, confirmado no jogo. Depois, o planar (Fase 4, camada 7: `ModifierGliding` no mesmo gancho, antes do voo, e o corpo deitado ao planar, `rotateGliding`), confirmado no jogo. Depois, as animações dos modelos do Tabula (`bindAnimation`: o capacete do mk46, a mochila da Arraia Negra, o sombrero do Señor Cactus) e o deslocamento por cubo (`getCubeOffset`, o booster da mochila); falta a confirmação no jogo. Pendente: a joia do Visão não acende no jogo ao carregar o raio (o overlay `stone`, com opacidade = `beam_charge`). Fora do jogo o caminho está certo (o teste `HeroRenderersTest.visionStoneGlowsInTheGlowPass` roda o `render()` do script, a joia entra na fila do capacete e desenha na passada de brilho com a `vision_stone.png`); falta ver no jogo o `beam_charge` do cliente na hora do render, algum erro do script ou o estado de desenho (profundidade, ordem dos buffers). Para os testes no jogo, o Pedro usa as teclas padrão (CVBFG: habilidade 1 = C ... 5 = G); ao pedir um teste, dizer o número da habilidade junto com a tecla. Próximo: os outros efeitos com modelo, as outras propriedades de `bindProperty` (a mais usada é `equipped_item`, 14), as texturas compostas (`.tx.json`, usadas pelo Homem de Ferro e outros) e as partes do rastro que ficaram em stub (partículas e o vulto do Reverse-Flash).

---

## Checklist

Legenda: [x] feito · [~] em andamento · [ ] a fazer

### Fase 0: preparação
- [x] Permissão escrita do Fisk, incluindo distribuição
- [x] Definir os créditos (página do CurseForge)
- [x] Definir o nome (igual ao original) e o modid (`fiskheroes`)
- [x] Obter o código (decompilado com Vineflower e remapeado com MCP stable_12)
- [x] Definir o escopo
- [ ] Ambiente: JDK 21 ✅, IntelliJ, projeto ModDevGradle ✅ (Parchment opcional, desligado no build.gradle)
- [x] Repositório Git privado (Pastelf/Fisk-1.21.1)

### Fase 1: mapeamento
- [x] Inventário por sistema (seção abaixo)
- [x] Tabela transformer → evento / atributo / Mixin (seção abaixo)
- [x] Levantamento da API de JS (seção abaixo)
- [x] Reescrever à mão os 2 métodos que não decompilaram (`FiskServerUtils.cycle`, `SaveHelper.toBytes`), a partir do bytecode
- [ ] Corrigir artefatos do decompilador conforme aparecerem (corrigidos: `fsk/Script.java`; casts `(T)` e boxing em `DataVar`/`DataVarInterp`/`Rule`; `this(null)` ambíguo em `DataVar`; precedência de cast nas contas do `Rule`; ordem do `++i` no `WeaponList`)
- [ ] Isolar as 31 referências do núcleo ao FiskTag (fazer stubs ou cortar)

### Fase 2: esqueleto
- [x] Projeto ModDevGradle (NeoForge 21.1.268) e `neoforge.mods.toml` com créditos — compila (`gradlew build`)
- [x] Registros com `DeferredRegister`: itens, blocos, entidades, block entities, sons, menus, partículas, efeitos, data components e as 7 abas criativas (ícones provisórios)
- [x] Config com `ModConfigSpec`: SERVER (qrSpread; sincroniza sozinho), STARTUP (jsOptimisticTypes) e CLIENT (HUD, teclas, milhas...). Lista "Unphasable Blocks" virou a tag `#fiskheroes:unphasable`
- [~] Rede: `SHNetworkManager` com `sendTo*` no lugar do `wrapper`; feitas `MessageData.Sync`/`Broadcast`, `MessageBroadcastState`, `MessageUpdateWornSuit`, `MessageInteraction`, `MessageKeyFuncPress`, `MessageOnGround`, `MessageSetTemperature` e `MessageForceSlow` (9 de 50)
- [x] Data Attachments `player_data` (copiado na morte com `copyHandler`, como o `Clone` do original) e `entity_data`; o `player_data` guarda o `DataContainer` com as DataVars
- [x] `fiskheroes.mixins.json` configurado (vazio, pacote `com.fiskmods.heroes.mixin`)

### Fase 3: sistema de heróis
- [x] Nashorn standalone (`org.openjdk.nashorn:nashorn-core` 15.4) via jarJar; `JSExecutor`/`JSScript` portados. Testes: os 235 scripts JS do mod compilam, arrow functions convertidas e `--no-java` bloqueando acesso a Java. Confirmado no jogo (runClient, 29/11/2026: "Nashorn OK (2,4,6)")
- [x] Linguagem de animação `.fsk` (`com.fiskmods.fsk`) portada; teste compila e executa as 74 animações
- [x] Conteúdo dos heropacks copiado (`data/`, `events/`, `renderers/`, `models/mesh`, `models/animations`, `heropack.json`) e o loader (`pack/`) lendo o jar do mod e a pasta `fiskheroes/` (o reload roda no setup comum; reload listeners, `/reload` e sync com o servidor ficam pra depois)
- [x] Registro de heróis, `Power`, os 68 modifiers, power properties (camadas 2 a 7 abaixo)
- [x] Trajes: NBT vira data components. As 4 peças (`fiskheroes:superhero_helmet`, `_chestplate`, `_leggings`, `_boots`) são `ArmorItem`s de verdade, com o material `fiskheroes:superhero` (defesa vanilla 0, como no original) e os componentes `fiskheroes:hero` (era a tag `HeroType`), `upgrades`, `weapons` (era `Equipment`) e `needs_unlock` (era `NeedsUnlock`). `HeroTracker` completo e `SHPlayerData.updateWornSuit` portado: vestir as peças de um herói define o traje do jogador e manda `MessageUpdateWornSuit`. A aba "Fisk's Superheroes" lista os trajes agrupados por herói. Teste `SuitsTest`: todos os 67 heróis montam um traje que é reconhecido como vestido; conjuntos incompletos, misturados ou de sobrevivência bloqueados não contam; os componentes sobrevivem a gravar e ler. Confirmado no jogo (runClient, 29/11/2026): aba criativa, nomes traduzidos, traje vestido sem erros e mantido depois de sair e entrar no mundo.
   - A tag `Temp` do original (índice numérico, para a aba criativa sobreviver a um reload) não é mais necessária: a aba da 1.21 é montada na hora.
   - Fica para as próximas fases: modelo, textura e ícones do traje (feitos na Fase 5), redução de dano pelo atributo `DAMAGE_REDUCTION` (Fase 4), tooltip com os poderes, carga de táquions e o desbloqueio no fabricator.
- [x] Teclas de poder: as 7 teclas (`SHKeyBinds`: abrir máscara RShift, equipar arma LAlt e as 5 habilidades C V B F G) são `KeyMapping`s registradas no `RegisterKeyMappingsEvent`, na categoria "Fisk's Superheroes". O esquema padrão das habilidades vem da config CLIENT `keySetup` (CVBFG, CVBNM, NMJKH, XCVBN) e quem estava no padrão antigo acompanha a troca, como no original. `Interaction`/`InteractionBase`/`InteractionType`/`InteractionInfo` portados, as 38 interações de tecla registradas no `InteractionHandler` e o `ClientInputHandler` (parte das teclas: aperto, segurar 10 ticks, soltar, `AIMING`, bloqueio pelo veneno de tutrídio, `KeyBindTranslator`). Payloads `MessageInteraction` e `MessageKeyFuncPress` (as teclas de `hero.addKeyBindFunc`). Teste `InteractionTest`: ids das interações, ida e volta do `InteractionInfo` em bytes, número da tecla do herói → tecla (Flash: velocidade na habilidade 1, câmera lenta na 2). Confirmado no jogo (runClient, 29/11/2026): teclas apertadas e seguradas com o traje do Flash sem nenhum erro no log.
   - As interações devolviam a `KeyBinding` do cliente; agora falam em índices (`KeyIndex`) e só a `ClientProxy` olha o teclado. Assim as classes comuns não tocam em `KeyMapping` e o servidor dedicado não quebra. No singleplayer, fora da thread do cliente a resposta é sempre "solta".
   - O servidor só aceita `MessageInteraction`/`MessageKeyFuncPress` do próprio jogador da conexão (o original aceitava qualquer id).
   - Já funcionam de verdade as teclas que só mexem em DataVars (velocidade, câmera lenta, escudo, lâmina, invisibilidade, intangibilidade, forma de sombra, máscara, transformação etc.) e equipar/guardar a arma do traje. Ficam como `// STUB(port)` até a Fase 4: as que criam entidades ou efeitos (teleporte, espinhos, tentáculos, teia, cúpula de sombra, miniaturizar, recarregar), as telas (feitiços, metamorfose, menu de armas), o som "spodermen", as 15 interações de clique (`Interaction*`), a roda do mouse e os cliques do `ClientInputHandler`.

#### Ordem de trabalho da Fase 3 (por camadas de dependência)
O núcleo do original é muito entrelaçado (a classe `Hero` puxa, direta ou indiretamente, quase 1.800 classes). Então o port vai de baixo pra cima, uma camada por vez, sempre compilando:

1. [x] Utilitários e registros internos: `BackupMap`, `Navigator`, `PathJoiner`, `util/function`, `FiskRegistryEntry`, `FiskSimpleRegistry`, `FiskRegistryNumerical`, `FiskDelegate`. O `RegistrySimple` do vanilla e o `RegistryDelegate` do FML foram substituídos por implementação própria.
2. [x] Sistema de DataVars (`common/data/var`: `DataVar`, `Vars` com as 141 variáveis (189 contando as `prev_` das interpoladas), `DataContainer`, `DataSyncer`, as 28 subclasses), `DataRegistry` com variáveis dinâmicas dos heropacks, `SaveHelper` (NBT e bytes), `DimensionalCoords`, ligado ao attachment `player_data` e aos payloads `MessageData`. Teste `DataVarsTest`: IDs de rede consecutivos, tipos genéricos, flags, ida e volta em bytes e NBT, injeção e remoção de variáveis dinâmicas.
   - `Vars` depende de `Modifier`, `Hero`, `HeroIteration`, `ModifierEntry`, `SHHelper`, `SHPredicates` etc., então essas classes entraram como stubs (`// STUB(port):`) e são completadas nas camadas seguintes. `AnimationState`, `Quiver` e `WallCrawling` também são versões mínimas.
   - A dimensão do `DimensionalCoords` virou `ResourceKey<Level>` (era `int`).
   - O lado servidor do `MessageData.Sync` só aceita variáveis da entidade do próprio jogador (o original aceitava qualquer id).
3. [x] Propriedades de poder (`PowerProperty*`, `PropertyGetter`, os 14 tipos de `power/prop`, `JsonType`) + `Power`, `ModifierEntry`, `PowerHud`, `PowerRegistry`, `PowerContainer`. Junto vieram os tipos que as propriedades leem: `Rule`/`RuleSet` (regras), `DamageProfile` + `DamageType` + as 9 `DamageProperty`, `EquipmentSet`/`Equipment` + subclasses, `SpellSet`/`Spell` + os 6 feitiços, `Shield`/`Coverage`, `EffectContainer`/`StatEffect`/`StatusEffect` e o `SoundDispatcher` (só leitura). Teste `PowerPropertiesTest`: em cada um dos 97 poderes, toda propriedade de modifier existe e é lida sem aviso.
   - Comportamento (aplicar dano, lançar feitiço, disparar projétil, tocar som) ficou como `// STUB(port)`, com a parte de dados completa. Fábricas de projéteis dos equipamentos são `null` até as entidades existirem.
   - IDs numéricos de efeitos nos heropacks são os do 1.7.10 (`EffectRegistry.getLegacy`); internamente vira o ID do registro da 1.21. Nomes de efeito agora aceitam qualquer efeito registrado.
   - `DamageType` vanilla (explosão, fogo, mágico, cacto) usa as tags de `DamageType` da 1.21.
4. [x] `Modifier` (base) + `ModifierRegistry`: os 68 modifiers registrados com as propriedades deles (54 subclasses, mantidas só com construtor e `init`; o comportamento de cada uma — tick, dano, voo... — está marcado `// STUB(port)` e é portado nas Fases 4 e 5). `IBeamModifier` virou uma interface vazia por enquanto. Teste `ModifiersTest`: os 68 estão no registro, as regras das propriedades foram criadas e os 97 poderes do mod carregam (`Power.Adapter`) sem nenhum aviso.
   - Bug corrigido na camada 1: o `FiskRegistryEntry` exigia um `ResourceLocation` válido, mas os nomes das regras têm maiúsculas (`...cooldownTime`). Agora o nome em texto é a referência, como no 1.7.10.
5. [x] `Hero`, `HeroIteration`, `Tier`, `JSHero` (o builder que os scripts recebem em `init(hero)`), `HeroRegistry` (reescrito sem o `RegistrySimple`), mais `SoundOverrides`, `WeaponList`, `AttributeProfile`/`ArmorAttribute` (só nomes e funções de augment), `AugmentSet` e o `heropack.json`/`heropack.png` do pacote padrão. Teste `JSHeroTest`: os 45 heróis que não usam `implement()` rodam o `init(hero)`, viram `HeroJS` e entram no registro sem aviso.
   - `ItemHeroArmor` é um stub que só guarda o nome da peça por herói (os 4 itens de traje com data components são o item "Trajes" desta fase).
   - Os accessors de JS (`JSEntity`, `JSEntityLiving`, `JSPlayer`, `JSItem`, `JSModifier`, `JSRule`, `JSDataManager`...) são wrappers vazios por enquanto: o carregamento só precisa dos tipos; os métodos chamados em tempo de jogo vêm depois.
   - Artefato corrigido em `WeaponList` (`entries[i] = ...(++i)`).
6. [x] Carregamento: `ReloadContainer`, `ExternalFile(Map)`, `PackLoader`, os loaders (`HeroPackHeroLoader`, `HeroPackObjectLoader`, `HeroPackExtLoader`), `HeroPack`/`HeroPackInfo` lendo do jar do mod e da pasta `fiskheroes/`. Fica pra depois: marketplace, download de sons e sync de heropacks com o servidor
   - `HeroPack`/`HeroPackInfo` reescritos sobre `java.nio.file.Path`: pasta, `.zip`/`.jar` (aberto como FileSystem) e o jar do mod passam pelo mesmo caminho. Os `@HeroSupplier` vêm do scan do FML (`ModList.getAllScanData()`), no lugar do ASMDataTable.
   - Os loaders do fabricator (nós e receitas) e do FiskTag não rodam ainda (posições 5 a 8 da tabela `LOADERS`).
   - Bug corrigido: o reset do `HeroRegistry` agora limpa o registro de peças do `ItemHeroArmor`, como no original (sem isso, um segundo reload deixava os trajes sem assinatura de armadura).
7. [x] **Meta da fase:** `HeroPackLoadTest` faz o reload completo e carrega, do jar do mod, os 67 heróis e os 97 poderes com zero avisos (inclui os 22 heróis que usam `implement()` e as variáveis dinâmicas do `heropack.json`). O mesmo reload roda no setup do mod. Confirmado no jogo (runClient, 29/11/2026): o log mostra "Successfully loaded 1 HeroPack(s)! (67 heroes and 97 powers)", sem avisos nem erros de rede ao entrar num mundo.

Testes: rodam dentro do FML (`unitTest` do MDG), com o jogo inicializado e o mod carregado. Em ambiente sem acesso a `resources.download.minecraft.net`, usar `gradlew test -PofflineAssets`.

Convenções do port:
- Copiar o arquivo decompilado (do `fisk_src_legivel.zip`), manter pacote e nome da classe e trocar só o necessário pelos nomes Mojang da 1.21.1.
- Classes que ainda dependem de algo não portado ganham uma versão mínima marcada com `// STUB(port):`, pra ser completada depois.
- Artefatos do decompilador corrigidos à mão levam um comentário curto explicando.
- Cada camada termina com `gradlew build test` passando, e vira um commit.

### Fase 4: primeiro marco jogável
- [x] Um herói completo funcionando (Flash: supervelocidade + traje renderizado): completo com a Fase 5 (traje, animações, rastro e tremor), confirmado no jogo em 30/11/2026.

#### Ordem de trabalho da Fase 4
1. [x] Accessors de JS (`pack/accessor`): `JSEntity`, `JSEntityGeneric`, `JSEntityLiving`, `JSPlayer` e os tipos de entidade (`AccessorType`, animal, ovelha, esqueleto, slime, domesticável...), `JSDataManager`, `JSWorld`, `JSBlock`, `JSLocation`, `JSItem`, `JSNBT`/`JSNBTList`, `JSDamageSource`, `JSTeam`, `JSPower`, mais `DisplayEntity`. Sem isso o tick e as funções dos scripts (por exemplo o `speedster_base.tick` do Flash) não rodam. Teste `ScriptCallsTest`: chama as 194 funções que os scripts dos 67 heróis registram, e confere que todo método que os scripts de dados chamam existe na API.
   - Mudanças da 1.21 que aparecem para os scripts: ids numéricos de dimensão, efeito e encantamento continuam valendo (traduzidos pelos da 1.7.10); `getEntityName` e o nome do bioma passam a ser ids (`minecraft:zombie`, `minecraft:plains`); metadata de bloco/item é sempre 0 (o dano do item continua); o NBT do item é o componente `minecraft:custom_data`.
   - Ficam como `// STUB(port)`: `hurt`/`hurtByAttacker` (dano, camada 3), aljava e tipos de flecha, armas (`isGun`, `isRifle`...), estruturas do mod, sons em movimento (`JSSound`), tentáculo, cúpula de sombra e cacto (entidades da Fase 6) e o FiskTag (`JSControlPoint`, pontos de controle).
2. [x] Tick do traje, atributos e supervelocidade: `proxy.tickSuitEntity` no começo e no fim do tick do jogador, `CommonSuitHandler.tick` (timers, máscara, tamanho, `hero.onUpdate` com o tick handler do script, cooldowns, troca de traje), `SuitMovementHandler` (`MOVING`), `SHAttributes`/`ArmorAttribute`/`AttributeWrapper` (velocidade do speedster, passo, vida, `BASE_SPEED`, `SPRINT_SPEED`), `SpeedsterHelper` (barras de velocidade, velocidade máxima), `TemperatureHelper`, `ModifierSuperSpeed` (roda do mouse, desvio de golpes), `ModifierSlowMotion`, a roda do mouse no `ClientInputHandler` e o FOV com supervelocidade (`ComputeFovModifierEvent`, no lugar do gancho em `getFOVMultiplier`). Payloads novos: `MessageOnGround`, `MessageSetTemperature`.
   - Os UUIDs dos modificadores de atributo viraram ResourceLocations (`fiskheroes:speedster` etc.), e as operações 0/1/2 viraram `ADD_VALUE`/`ADD_MULTIPLIED_BASE`/`ADD_MULTIPLIED_TOTAL`. O passo (`entity.stepHeight` na 1.7.10) virou modificador no atributo `STEP_HEIGHT`: as contas do original continuam sobre o 0,5 antigo e só a diferença entra (o `MessageUpdateStepHeight` não é mais preciso).
   - O `SHNetworkManager` agora só manda pacote para quem tem o canal do mod (o `PacketDistributor` lança exceção; o wrapper do 1.7.10 ignorava).
   - **GameTests**: source set `src/gametest` (fora do jar) e `./gradlew runGameTestServer`, que sobe um mundo, roda os testes e sai. `FlashGameTests`: vestir o traje dá o Flash com nível de velocidade 4; ligar a supervelocidade põe o modificador certo na velocidade (0,0049468 × (200 − 20)) e sobe o passo em 0,5; desligar ou tirar o traje tira tudo. Confirmado no jogo (runClient, 29/11/2026): supervelocidade, troca de nível pela roda do mouse e passo de 1 bloco.
   - Ficam como `// STUB(port)`: táquions e esteira (Fase 6), conquistas, sons de corrida, rastro, Reino Quântico, escudo empunhado, o "grudar no chão" na descida (`moveEntityStepDown`, vira Mixin) e o lado cliente do tick do traje (`ClientSuitHandler`, só render).
3. [x] Dano, pulo e queda: os eventos do `CommonSuitHandler` (`LivingAttackEvent` e `LivingHurtEvent` viraram três handlers do `LivingIncomingDamageEvent`, na mesma ordem por prioridade; `LivingJumpEvent` com `JUMP_HEIGHT` e salto; `LivingFallEvent` com `FALL_RESISTANCE`), redução de dano do traje (`SHHelper.getDamageMult`/`SHAttributes.getArmorProtection`), soco com `PUNCH_DAMAGE`/`WEAPON_DAMAGE` e empurrão com `KNOCKBACK` (mais o nível de velocidade, correndo). Modifiers: `potion_immunity`, `arrow_catching` e `regeneration` (primeiro Mixin do port: `MixinFoodData`, no lugar do gancho `getHealRate`). `SHPredicates` com os predicados de poder que estavam em stub. `FlashCombatGameTests`: queda de 10 blocos tira 3 em vez de 7, soco do Flash tira 5,5, imunidade a veneno e cura 4× mais rápida. Confirmado no jogo (runClient, 29/11/2026): queda, soco e o resto sem erros no log.
   - O dano do golpe: o original trocava o valor do vanilla pelo dele (e refazia o crítico). Na 1.21 o golpe já vem com recarga do ataque, crítico e varredura; aqui o valor do vanilla é multiplicado pela razão entre o dano do traje e o normal, para essas mecânicas continuarem valendo. Força e Fraqueza entram somadas, como no vanilla da 1.21 (no original eram multiplicadores).
   - A regeneração por saturação da 1.21 (a cada 10 ticks) também usa o fator; ela não existia na 1.7.10.
   - Ficam como `// STUB(port)`: mobs com traje (`attackEntityMelee`), gancho preso no alvo, pulo durante o balanço na teia, flechas especiais e projéteis do mod. Os DamageSources do mod entraram na camada 5.
4. [x] Câmera lenta e o resto do que o Flash usa: `TickrateHandler` (com todos os jogadores em câmera lenta, ou com o `/forceslow`, o jogo roda a 4 ticks por segundo, nas mesmas contas do original), `MessageForceSlow` (no login e no comando), o comando `/forceslow` (Brigadier, nível 3), o `forceSlow` gravado no mundo (`SHServerData`, `data/fiskheroes.dat`), o tom dos sons proporcional ao ritmo e a janela da roda do mouse no cliente (`ClientEventHandler`), e o speedster "grudando" no chão ao descer degraus e rampas (`ModifierSuperSpeed.moveEntityStepDown`, Mixin `MixinEntity` no fim de `Entity.collide`). O FOV com supervelocidade já tinha entrado na camada 2. `FlashSlowMotionGameTests`: o `/forceslow` dá 4, 12, 2 e 20 ticks/s; a câmera lenta liga com o traje e desliga sem ele; correndo, o Flash desce 2 blocos junto com o chão, e andando não. Confirmado no jogo (runClient, 30/11/2026): câmera lenta, `/forceslow` (mantido depois de sair e entrar) e a descida correndo, sem erros no log.
   - Port: o tick rate é o nativo da 1.21 (`ServerTickRateManager`), no lugar do coremod no `MinecraftServer.run` e do `Timer` do cliente por reflexão. O servidor manda o ritmo para os clientes e o timer do cliente segue o do mundo, então o cliente não calcula mais o próprio ritmo; o `clientTickrate` só espelha o do mundo. O handler só mexe no ritmo quando o valor calculado muda, para um `/tick rate` do vanilla continuar valendo enquanto ninguém usa a câmera lenta.
   - Port: com o servidor vazio, o original também entrava em câmera lenta (ninguém "fora" dela); aqui precisa de pelo menos um jogador.
   - Port: o original recriava o som com o tom multiplicado (`SoundSH`); na 1.21 o tom final só existe depois do `resolve`, então o som é embrulhado e só o `getPitch` muda.
   - Os sons do Flash (corrida, câmera lenta, máscara) **não podem ser portados com o que temos**: o `fisk_src_legivel.zip` não traz a pasta `sounds/` nem o `sounds.json`. Precisam vir do jar original do 2.4.0 (Fase 6, assets), junto com o `SoundDispatcher` que toca os sons dos heropacks.
   - Ficam como `// STUB(port)`: o resto do `ClientEventHandler` (telas, sons na Lua, o som "bAtFiSh"), os outros 7 comandos, `LegacyHeroManager` e `RuleHandler` no `SHServerData`, o anel do Flash (`flash_ring`, itens da Fase 6) e o resto do `CTEntity` (o phasing, `noClipCollide`).
5. [x] Fontes de dano do mod: `ModDamageSources`, `DamageSourceSH`, `EntityDamageSourceSH`, `EntityDamageSourceIndirectSH`, `CustomDamageSourceSH`, `CustomEntityDamageSourceSH`, `IExtendedDamage`/`ExtendedDamage` completos, as 8 propriedades de dano que faltavam (`COOK_ENTITY`, `HIT_COOLDOWN`, `DAMAGE_DROPOFF`, `HEAT_TRANSFER`, `IGNITE`, `ADD_KNOCKBACK`, `REDUCE_KNOCKBACK`, `LIGHTNING_STRIKE`), `FiskServerUtils.isMeleeDamage`/`isProjectileDamage`/`isMagicDamage` com o `ExtendedDamage`, o `hurt`/`hurtByAttacker` dos scripts, `ModifierMetalSkin.applyHeat`, `SHHelper.ignite`/`getSmeltingResult` e o `Griefing.melt`. Com isso, os feixes contínuos (visão de calor, projeção de energia, raio carregado) passam a ferir e a derreter blocos.
   - Port: na 1.21 os tipos de dano são data-driven. Cada nome do original virou um tipo em `data/fiskheroes/damage_type/<nome em snake_case>.json` (35: `burn`, `fly_into_player`, `freeze_player`, `explosion_player`, `custom`...; `ModDamageSources.key` faz a conversão), com o mesmo `message_id` (`fiskheroes.burn`), então as mensagens de morte do `en_us.json` continuam valendo, inclusive as `.player`. A escala com a dificuldade é a do 1.7.10 (só quando quem causa é um mob, `when_caused_by_living_non_player`). A exaustão era 0,3 (0 nos que ignoram a armadura); ficou 0,1 e 0, como os tipos equivalentes do vanilla da 1.21.
   - Port: as flags que eram da instância viraram tags. Os tipos têm as tags fixas de cada um (em `data/minecraft/tags/damage_type`: `is_projectile`, `is_fire`, `is_explosion`, `bypasses_armor`, `bypasses_shield`, `bypasses_effects`, `bypasses_invulnerability`, `witch_resistant_to`), e as fontes do mod sobrescrevem o `DamageSource.is(TagKey)`: fogo, explosão e mágico (`witch_resistant_to`) seguem a fração do `ExtendedDamage` (≥ 0,5, como os `isFireDamage`/`isExplosion`/`isMagicDamage` sobrescritos do original; o chicote e a magia têm o mesmo tipo `magic`, mas só o chicote é fogo), e as outras somam as do tipo com as ligadas na instância (`setProjectile`, `setDamageBypassesArmor` → armadura e escudo, `setDamageIsAbsolute` → `bypasses_effects`, que ignora a Resistência e os encantamentos como o "absolute" da 1.7.10, `setDamageAllowedInCreativeMode` → `bypasses_invulnerability`).
   - Port: as fontes sem entidade (`SUFFOCATE`, `BLACK_HOLE`, `BULLET_PRESS`...) eram campos estáticos; como o tipo de dano vem do mundo, viraram fábricas (`ModDamageSources.SUFFOCATE.apply(level)`). As fábricas dos projéteis recebem `Entity` até as entidades existirem (Fase 6); `causeFreezeExplosionDamage` e `causeGrenadeExplosionDamage` recebem o mundo/a granada e quem a pôs. O `maxHurtResistantTime` sumiu: o `HIT_COOLDOWN` e o `DAMAGE_DROPOFF` contam com os 20 ticks da 1.21. O `LIGHTNING_STRIKE` só cai no servidor (o `thunderHit` pede o `ServerLevel`). O `isMeleeDamage` também exige que quem bateu seja quem causou o dano (há fontes indiretas do vanilla que não são projétil nem fogo). Sem atacante, o `hurtByAttacker` dos scripts usa a fonte sem entidade.
   - Testes: GameTests `DamageGameTests` (as fontes usam os tipos registrados, com as tags fixas e as da instância; mensagens de morte do tipo e do script; a visão de calor do Caçador de Marte fere um zumbi com o `fiskheroes.burn`, apaga o fogo do `COOK_ENTITY` e transforma a areia do chão em vidro). Confirmado no jogo (runClient, 01/12/2026): os feixes da visão de calor, da projeção de energia e do raio carregado ferem os mobs e derretem blocos, sem erros no log.
   - STUB(port): o `DamageSourceProjectile` e o `causeBulletDamage` dos projéteis simulados (armas, Fase 6); no `Griefing.melt`, a camada de gelo e o gelo rachado (blocos do mod, Fase 6); o esfriar e esquentar do Metal Skin no tick (`onUpdateGlobal`); o `SHHelper.ignite` na flecha-gancho.
6. [x] Voo controlado: `ModifierControlledFlight` (pular duas vezes liga e desliga o voo; parado, o herói paira; correndo, dispara na direção do olhar, com o giro ao tocar duas vezes para o lado e o mergulho ao desligar o voo correndo), a física de voo (`handleHovering`, `handleBoost`), a batida em paredes e mobs (`SHHelper.doFlightCollision`) e os timers `flight_timer`, `flight_boost_timer` e `barrel_roll_timer`, que ligam as animações de voo e os boosters dos renderers.
   - Port: o gancho no começo do `EntityLivingBase.moveEntityWithHeading` virou o `MixinLivingEntity`, no começo do `LivingEntity.travel` (o `Player.travel` chama este depois do ajuste de nado e do voo do criativo); o strafe e o forward são o x e o z do vetor do `travel`, e o `isServerWorld` virou o `isControlledByLocalInstance`. O `moveFlying` é o `moveRelative`, que faz a mesma conta, e o balanço dos membros é o `calculateEntityAnimation(false)` da 1.21, que também é igual ao do original. A gravidade do voo (`WorldHelper.getGravityFactor` × `SHMapData.getGravity`) virou a razão entre o atributo `GRAVITY` e 0,08, então outros mods que mexem na gravidade também valem. A tecla de correr do cliente (`keyBindSprint`) virou o `KeyIndex.SPRINT`.
   - Atenção (servidor dedicado, Fase 9): como no original, o `allow-flight` do `server.properties` tem que estar ligado, senão o vanilla expulsa quem paira no ar.
   - Testes: GameTest `FlightGameTests` (o Caçador de Marte voando paira meio bloco acima do chão por 10 ticks, sem queda, com o `flight_timer` em 1; correndo, o impulso dá 0,25 × escala^0,25 × 0,99 para a frente e sobe o `flight_boost_timer`; sem o voo, cai). Confirmado no jogo (runClient, 03/12/2026): o voo do Caçador de Marte (pairar e disparar correndo), sem erros no log.
   - STUB(port): as animações do mergulho (`FLIGHT_DIVE`, `FLIGHT_DIVE_ROLL`, com as animações de evento); o escalar paredes (`ModifierWallCrawling`), que usam o mesmo gancho; a gravidade própria da Lua, do Reino Quântico e do poder de gravidade (`SHMapData`); os sons do voo (o `SoundDispatcher` ainda não toca nada).
   - STUB(port): a caixa de colisão menor durante o voo correndo (`PlayerSize`, com o `FLIGHT_BOOST_TIMER`), junto com a do planar.
7. [x] Planar: `ModifierGliding` (no ar: caindo, pular liga o planar se o poder tem `canJumpActivate`, e pular duas vezes seguidas liga e desliga; desliga no chão, agachando, montado, no voo do criativo e, sem propulsão, na água; com `isPowered`, correndo acelera na direção do olhar; com `isControlled`, paira parado e sobe segurando o pulo, o `JETPACKING`), a física do planar (sustentação, estol, mergulho ao olhar para baixo, batida em paredes e mobs com o `doFlightCollision`), os timers `gliding_timer`, `wing_animation_timer` e `jetpacking_timer`, e o corpo deitado na direção do olhar, virado para onde o herói vai (`ModelHelper.rotateGliding`, no `MixinPlayerRenderer`). Usam: o Batman DCEU (`batsuit`), o Homem-Aranha (`web_wings`, pela tecla das asas de teia) e os poderes `gliding`/`gliding_flight` dos heropacks.
   - Port: o gancho é o mesmo `MixinLivingEntity` do voo; o `ASMHooks.moveEntityWithHeading` tenta o planar antes do voo, como o original. O `handleLavaMovement` virou o `isInLava`; o `moveForward` virou o `zza`; o `keyBindSprint` virou o `KeyIndex.SPRINT`. A gravidade base do planar continua 0,08 (o original não usava o `getGravityFactor` aqui).
   - Testes: GameTest `GlidingGameTests` (o Batman DCEU planando olhando para a frente cai entre 0,5 e 3 blocos em 20 ticks, com a descida perto de -0,15 por tick, anda para a frente, zera a queda e abre o `gliding_timer` e o `wing_animation_timer`; olhando 45° para baixo, ganha velocidade; sem o planar, cai). Confirmado no jogo (runClient, 03/12/2026): o planar do Batman DCEU (pulo no ar) e as asas de teia do Homem-Aranha (habilidade 5, G), com o corpo deitado, sem erros no log.
   - STUB(port): o Reino Quântico (desliga o planar no original); a caixa de colisão a 1/3 da altura ao planar (`PlayerSize`, para o corpo deitado caber em túneis de 1 bloco) e a câmera em 3ª pessoa que acompanha o planar (`PlayerPerspective`); os efeitos de asa e capa dos renderers (`wings`, `cape`, `wingsuit`, ainda `StubResource`), então o Batman plana sem a capa aberta.

### Fase 5: renderização
- [~] Traje no player: todos os heróis com o traje próprio (as texturas de `textures/heroes` que os renderers carregam, mais as das texturas compostas, de `arrow/`, `quiver/` e `xor/`: 508 arquivos), e as luzes do traje (`setLights`) com luz cheia. Sem textura, a peça ainda cai no modelo e na textura da armadura vanilla.
   - Renderers em JS: `JSClass`/`JSClassReader` (sobre o `ResourceProvider` da 1.21), `JSRendererClass`, `JSHeroRenderer` (a API do `init(renderer)`: `setTexture`, `setLights`, `showModel`, `fixHatLayer`, `setItemIcon(s)`, `createResource`, `createEffect`, `bindProperty`, animações), `HeroRenderer`/`HeroRendererJS`, `HeroRendererLoader` (todas as iterações, a cada reload de recursos e depois de carregar os heropacks), `ResourceMap`/`ResourceVar`/`TexturePath`, `BodyPart`, `DefaultAnimation`.
   - `ModelBipedMultiLayer` virou um `HumanoidModel` 64x64 (`LayerDefinition`) com a segunda camada de cada parte como filha da parte de base (sem o `sync()`). O traje é desenhado pelo `HumanoidArmorLayer` do vanilla: o item ganha uma extensão de cliente (`HeroArmorClientExtensions.getGenericArmorModel`, no lugar do `getArmorModel`) e a textura vem do script (`ItemHeroArmor.getArmorTexture` → `ClientProxy`). As partes de cada peça seguem o `showModel` do renderer, e o `render()` do script roda a cada peça desenhada.
   - Texturas: todas as `layer1`/`layer2` são 64x64, como a do Flash (as de 64x32 e menores são capas, escudos e acessórios dos efeitos). O teste `HeroRenderersTest.allSuitTexturesExist` confere que toda textura do `loadTextures` existe e que o `setTexture` de cada herói acha uma textura para cada peça (os scripts que olham o equipamento do jogador ficam de fora, porque o teste não tem um jogador de verdade). A máscara aberta (`mask_open_timer2` > 0,35) troca o capacete para a `layer2`, pelo próprio script.
   - Ícones no inventário: os 405 ícones de `textures/items/heroes` (agora `textures/item/heroes`, a pasta que o atlas de itens da 1.21 lê; os 4 do Savitar RGB são animados, com `.mcmeta`), cada um com um modelo `item/generated` em `models/item/heroes`. `HeroArmorItemModel`: os modelos dos ícones são carregados à parte (`ModelEvent.RegisterAdditional`) e o modelo das 4 peças escolhe, pelo herói do item, o ícone do `setItemIcons` do renderer (`ItemOverrides.resolve`). Port: no 1.7.10 era um `IIcon` por iteração num atlas próprio (`HeroTextureMap`, `ItemHeroArmor.registerIcons`/`getIconIndex`). Teste `HeroRenderersTest.allItemIconsExist`: toda peça que o herói tem acha a textura e o modelo do ícone.
   - Confirmado no jogo (runClient, 30/11/2026): os heróis com o traje próprio, as luzes, os efeitos (overlay, metal_heat) e os ícones no inventário, sem erros no log.
   - Port: as skins da 1.8+ têm jaqueta, mangas e calça a 0,25 de inflação, por fora da base do traje (0,05), e essas camadas não existiam no 1.7.10. Cada parte coberta pelo traje esconde a camada da skin correspondente (`ClientRenderHandler.onRenderPlayerPre`), e o `fixHatLayer` esconde o chapéu da skin (no original ele era achatado).
   - STUB(port): efeitos, propriedades, recursos e animações dos renderers ainda são um objeto neutro (`StubResource`) que aceita qualquer chamada, para os 130 scripts rodarem sem erro; cada tipo é portado nas próximas camadas. Também ficam para depois: opacidade, o braço em 1ª pessoa, texturas compostas (`.tx.json`), os renderers dos heropacks da pasta `fiskheroes/` (precisam do resource pack próprio), o Caçador de Marte e o tempo limite por renderer.
   - Testes: `HeroRenderersTest` (os renderers de todas as iterações carregam; o Flash escolhe `layer1` no capacete, peitoral e botas e `layer2` na calça, com as partes do `hero_basic`) e o GameTest `HeroRendererGameTests` (o `render()` e as texturas de todos os renderers rodam com um jogador de verdade vestido). Confirmado no jogo (runClient, 30/11/2026): traje do Flash no corpo, máscara abrindo, skin escondida sob o traje e os outros heróis com a armadura vanilla, sem erros no log.
- [~] Animações `.fsk` aplicadas no modelo: feitas as animações do corpo que os renderers ligam com `addCustomAnimation` (as do Flash: `remove_cowl`, `speedster_sprint` e as do `hero_basic`), em 3ª pessoa.
   - `client/animation/fsk` (`FskAnimation`, `BodyAnimation`, `IAnimation`, `AnimationType`, `ModelAnimationType` só com o `BIPED`), `client/animation/json` (`.anim.json`: `JsonAnimation`, `AnimationInput`, `AnimationSequence`, que os voos dos outros heróis usam), `GLProxy`, os recursos de JS `AnimationHolder`/`DataLoader`/`ResourceHolder`/`HolderAccess`/`ResourceType` (o `createResource("ANIMATION", ...)` agora devolve um `AnimationHolder` de verdade, com as filas de init/load/tick do `JSRendererClass`), `PrioritizedExecutor`, `FloatArray`, `DoubleIterator`, `HeroRendererJS.collectAnimations`/`applyAngles`/`applyRotations` e o `ModelHelper` (parte de `setRotationAngles` e `rotateCorpse`).
   - Mixins de cliente: `MixinHumanoidModel` (fim do `setupAnim`: as variáveis `{parte_rotX}`/`{parte_posY}` mexem nas partes; o `PlayerModel` copia para mangas/jaqueta/calça e o traje copia do modelo do jogador) e `MixinPlayerRenderer` (fim do `setupRotations`: as saídas `rotate`/`translate`/`pivot` giram o corpo inteiro; e o `renderHand` desliga as animações do corpo no braço em 1ª pessoa).
   - Port: o `GLProxy.RENDER` mexia na matriz global do OpenGL; agora é `GLProxy.render(PoseStack)`. As posições que o original zerava a cada quadro (`body.y`, braços em y = 2) já são reiniciadas pelo vanilla da 1.21, que as muda ao agachar; o `ModelHelper` só volta ao padrão o que o vanilla não reinicia, com as pernas em x = ±1,9 (eram ±2).
   - Port: um erro numa animação para o renderer e aparece no chat, como um erro no `render()`.
   - Testes: `HeroRenderersTest` (todas as 500+ animações dos renderers carregam; a máscara do Flash pela metade põe a cabeça a 30° e os braços a -210°; a corrida baixa a cabeça 10°, gira o corpo e inclina o corpo inteiro com `translate (0, 0, 0,1)` e `rotate (-10°, X)`; os Mixins se aplicam) e o GameTest `flashAnimationsReadThePlayerData` (com um Flash de verdade, as animações recebem o `mask_open_timer2` e o `speed_sprint_timer`). Os GameTests não carregam mais as animações (`js.load`): o servidor dedicado recusa as classes de modelo do cliente. Confirmado no jogo (runClient, 30/11/2026): máscara e corrida do Flash em 3ª pessoa, sem erros no log.
   - STUB(port): animações de evento (`addAnimationEvent`, `AnimationEventHolder`/`AnimationEntry`, as da teia), em 1ª pessoa (`applyFirstPerson`), o soco e o arco reposicionados (`reprioritizeDefaultAnimation`, usado por 4 renderers), animações de itens (`IAnimatedItem`), asas (`WingAnimation`; as dos modelos `.tbl`, `ModelAnimation`, entraram com o efeito `model`), balanço na teia (`rotateWebSwing`; o `rotateGliding` entrou com o planar, Fase 4, camada 7), esteira, holograma e "lights out".
- [~] Propriedades dos renderers (`HeroRenderProp`, `renderer.bindProperty`): feitas as duas que o Flash usa, o tremor da câmera (`camera_shake`) e o rastro (`trail`), e as 9 de feixe e cor (`heat_vision`, `energy_projection`, `charged_beam`, `cold_gun`, `energy_blast`, `energy_manipulation`, `lightning_cast`, `repulsor_blast`, `energy_bolt`). As outras 16 continuam `StubResource`.
   - `HeroRenderProp` (registro com fábrica, condição), `RenderProps`, `PropAccess`, `RenderPropCameraShake`, `RenderPropTrail`; `HeroRenderer.getProp`/`getProps`/`getAnyProp`/`getPropStream` e `onClientTick`; o `ClientSuitHandler.tick` (o lado cliente do tick do traje, chamado pela `ClientProxy.tickSuitEntity`) e o recurso `TRAIL` (`TrailHolder`).
   - Tremor da câmera: `CameraHandler` no `ViewportEvent.ComputeCameraAngles` (Port: os três `glRotate` em Z, Y e X viraram somas no roll, yaw e pitch) e o `RandFunc`.
   - Rastro: os 17 rastros de `models/trails` (copiados, mais a textura `zoom_pink_heart`), `JsonTrail` com herança por `parent` e constantes `@NOME` (`JsonConstant`, `JsonConstantContainer`, `ITrailAspect` com a cor do Velocity 9, `JsonTrailLightning`, `JsonTrailFlicker`, `JsonTrailParticles`, `JsonTrailBlur`), `SHResourceHandler.getV9Trail` (o rastro padrão, recarregado com os renderers), `SpeedsterHelper.getJsonTrail`, `TrailHandler`, `EntitySpeedBlur`, `Lightning`/`LightningData`/`SHHelper.createLightning` e o desenho: `EffectTrail` (raios entre os pontos do rastro e o "flicker" em volta), `SHRenderHooks.drawLightningLine`/`renderLightning`/`doLightningAura` e os `RenderType`s dos raios (`SHRenderTypes`, mistura aditiva como o original).
   - Port: o `EntitySpeedBlur` era uma `EntityLivingBase` só do cliente posta no mundo; na 1.21 isso pediria um `EntityType` registrado, então virou um objeto simples, tickado pelo `TrailHandler.onClientTick` (fim do tick do cliente). Os mapas do `TrailHandler` são `WeakHashMap` e limpam ao sair do mundo. O `EffectTrail` desenha no `RenderLevelStageEvent` (depois das partículas) em coordenadas do mundo, com as alturas contadas dos pés (no 1.7.10 a posição do jogador era a dos olhos) e a mesma folga de 0,21 em 3ª pessoa. O `ambientOcclusion` (0 a 2 no 1.7.10) virou ligado = 2 camadas a mais de brilho. O ponto do rastro usa o rastro que o `TrailHandler.tick` recebe (dá no mesmo que o `getJsonTrail` do original, sem consultar o renderer).
   - Testes: `TrailsTest` (os 15 rastros que não são base carregam; o `lightning_gold` herda o `fade` 10 do `lightning_base` e resolve `@COLOR` = 0xFF4D00; o `lightning_zoom_pink` acha a textura; o Velocity 9 é 0x0059FF; o tremor é zero parado e fica no limite do original), `HeroRenderersTest.flashBindsCameraShakeAndTrail` (o Flash liga o tremor com intensidade 0,05 e o rastro `lightning_gold`) e o GameTest `FlashTrailGameTests` (um ponto por passo maior que 0,66 bloco, na posição anterior, no máximo 10, e todos somem em 10 ticks). Confirmado no jogo (runClient, 30/11/2026): rastro de raios dourados e tremor da câmera correndo com o Flash, sem erros no log.
   - STUB(port): as partículas do rastro e o vulto (`RenderSpeedBlur`, usado pelo `blur_red` do Reverse-Flash) — os dados já são lidos; o `JsonTrailRGB` (`builtin/lightning_rgb_*`, cai no Velocity 9); o modo antigo dos raios (`oldLightning`, linhas de GL); os raios na esteira; as outras câmeras do `CameraHandler` (voo, recuo de arma, parede, teia); a capa no `ClientSuitHandler`.
   - Feixes contínuos (visão de calor, projeção de energia, raio carregado): as propriedades (`AbstractRenderPropColor`, `AbstractRenderPropBeam`, `BeamRenderData` e as 9 classes), o recurso `BEAM_CONSTELLATION` (`BeamConstlnHolder`: de onde sai cada feixe, com `offset`, `firstPerson`, `size`, `anchor` e `seed`), os efeitos no mundo (`Effect`, `EffectRenderHandler`, `EffectBeam`), o `Mocap` (onde fica no mundo um ponto preso a uma parte do corpo) e a `Matrix`; do lado comum, o `Raytrace` e os modifiers `heat_vision`, `energy_projection` e `charged_beam` (`IBeamModifier.shoot`: o raio sai dos olhos, acha o bloco ou a entidade e guarda o comprimento em `HEAT_VISION_LENGTH`; os timers ligam o desenho; o raio carregado carrega, dispara por `duration` e empurra os alvos).
   - Port: o `EffectRenderHandler` desenha no `RenderLevelStageEvent` (depois das partículas, como o rastro); a origem do feixe é a altura dos olhos (`getEyeHeight`; no 1.7.10 a posição do jogador no cliente já era a dos olhos). O `ModelHelper.getModel` (o modelo de cada entidade para os efeitos) guarda só a pose das partes (`PartPose`) do modelo do jogador, no fim do `setupAnim`. As alturas do `Mocap` são as do jogador em pé (a caixa da 1.21 encolhe ao agachar; o original já tratava o agachar à parte). O `renderArmPitch/Yaw` virou o `xBob/yBob`; em 1ª pessoa, o feixe gira com o tremor da câmera (`CameraHandler.getShake`). O `Raytrace` devolve o `HitResult` (o "não acertou" continua `null`) e a distância vem do ponto do acerto (`Raytrace.distance`, no lugar do `hitInfo`). Os modifiers pedem o efeito pelo proxy (`addPersistentEffect`), e o `getRenderProp` saiu da `IBeamModifier`. A `Matrix` usa o JOML.
   - Confirmado no jogo (runClient, 30/11/2026): a visão de calor do Caçador de Marte, a projeção de energia do Harbinger e o raio carregado do Visão, sem erros no log.
   - Testes: `HeroRenderersTest.beamPropertyBindsTheConstellation` (o raio carregado do Visão: um feixe na testa, a cor da joia, o feixe `charged_beam`, preso na cabeça) e `matrixMatchesPoseStack`; GameTest `BeamGameTests` (a visão de calor do Caçador de Marte liga o timer em 4 ticks; o raio para na parede da frente e, olhando para baixo, no chão, à altura dos olhos).
   - O dano dos feixes e o derretimento de blocos (`onShoot`) entraram com as fontes de dano do mod (Fase 4, camada 5). STUB(port): as partículas no impacto (`setParticles`/`doParticles`, com as partículas dos heropacks); o `COLD_BEAM` (arma de gelo, Fase 6); a teia e o planar no `Mocap.setup`; as propriedades `energy_blast`, `lightning_cast`, `energy_manipulation`, `repulsor_blast` e `energy_bolt` já guardam os dados, mas os efeitos que as usam (rajadas, raios lançados, projéteis) entram com os seus sistemas. Os renderers do Caçador de Marte continuam stub, então a visão de calor dele usa o feixe padrão (dois feixes vermelhos nos olhos, iguais aos do script).
- [~] Efeitos de render via JS (`client/render/hero/effect/js`, `renderer.createEffect`): feitos o pipeline e 8 efeitos: os 4 que redesenham o corpo, `overlay` (12 usos), `metal_heat` (6), `vibration` (2) e `glowerlay` (1), os mais usados com modelo próprio, `shield` (17), `booster` (13) e `model` (12), e o `lines` (12). Os outros 8 continuam `StubResource`.
   - `lines` e o sistema de feixes e formas: o leitor genérico de JSON dos heropacks (`HPObjectReader`, `IHPObject`, `JsonObjectReader`, `IJsonObject`: cache, herança por `parent`, `init`/`postInit`), os feixes (`pack/json/beam`: `JsonBeam`, `BeamAspect`, `BeamRenderType`, `IBeamRenderer`, `BeamRendererLaser`, `BeamRendererLightning`, `BeamRendererLine`, `Bloom`, `CoreRender`, `Pulse`), as formas (`pack/json/shape`: `JsonShape`, `ShapeEntry`, `ShapeDataFormat`, `IShapeFormat` e os formatos `CIRCLES`, `LINES` e `WIREFRAME`), os recursos `BEAM_RENDERER` (`BeamRendererHolder`) e `SHAPE` (`ShapeHolder`, com o `bindLine`), os 14 arquivos de `models/beams`, os 6 de `models/shapes`, a textura `textures/entity/beam.png` e os 6 feixes padrão dos poderes no `SHResourceHandler` (o `heat_vision` é o padrão do `lines` sem feixe; recarregados com os renderers, com o feixe reserva do original se o arquivo faltar). Usos: as mandalas e a espada do Doutor Estranho, os glifos do Mystério, as linhas de luz e os propulsores do Átomo.
   - Port: o desenho dos feixes recebe a `PoseStack` e o `MultiBufferSource`; o estado de GL de cada camada (mistura aditiva com `GL_ONE_MINUS_CONSTANT_ALPHA`, que é aditiva com a constante 0; núcleo com mistura normal; máscara de profundidade só no núcleo; textura do feixe ou nenhuma; luz cheia) vira o `SHRenderTypes.heroEffect` na passada de brilho, com cull. O `BeamTessellator` imita o `Tessellator` (a cor vale até a próxima troca) e guarda os vértices até o `draw`, porque o estado que valia era o da hora do draw. O `BeamRendererLine` (o `glLineWidth` do GL antigo) virou o shader de linhas da 1.21 (`SHRenderTypes.beamLine`, largura em pixels arredondada a 1/4); a largura é a do fim da linha (o GL só usava a última que o original passava). O `pré/pós-render` só mexe na `PoseStack` (o espelho -1 do raio). O `Vec3` da 1.21 é imutável: os `rotateAround*` viraram `xRot`/`yRot`/`zRot`. O `render` direto das formas (só o `HeroEffectSpell`, do formato antigo em JSON) virou um padrão do `IShapeFormat` que entrega os segmentos. O `OBJtoShapeConverter` (ferramenta do autor, com o carregador de OBJ do Forge antigo) ficou de fora.
   - Mantidos como no original: o `segments` numérico do raio é ignorado (sempre 3); um `ShapeEntry` em objeto sem `rotation` quebra o formato `CIRCLES`; o `dataFormat` só vale para as formas que vêm depois dele no arquivo.
   - `ModifierShield` portado (o `shield_timer` em 10 ticks e o `shield_blocking_timer` em 5, com o botão de usar item, `KeyIndex.USE`), para as mandalas do escudo do Doutor Estranho aparecerem; STUB(port): o bloqueio em si (dano e projéteis contra o escudo).
   - Confirmado no jogo (runClient, 30/11/2026): as mandalas do escudo do Doutor Estranho (no braço com C, grande na frente com o botão direito), sem erros no log.
   - Testes: `HeroRenderersTest.allBeamsAndShapesLoad` (os 14 feixes e as 6 formas carregam; o glifo do Mystério tem laser e raio; a mandala tem 11 círculos), `linesEffectDrawsTheShapeWithTheBeam` (a mandala do Doutor Estranho desenha só na passada de brilho as 290 linhas de 1,5 pixel, aditivas, nos dois braços), `laserBeamDrawsTheBloomLayers` (as linhas do peito do Átomo: 25 camadas de brilho com a textura do feixe, sem escrever profundidade) e `lightningBeamDrawsWholeQuads`, e o GameTest `ShieldGameTests` (os timers do escudo abrem e fecham).
   - As propriedades de feixe do `bindProperty` entraram na camada seguinte (ver as propriedades dos renderers, acima). STUB(port): os feixes dos projéteis.
   - `shield` e `booster`: `AbstractHeroEffectPositioned` (âncora numa parte do corpo, deslocamento, rotação XYZ/ZYX, escala e espelho), `AnchorHolder`, o escudo retrátil (`ModelRetractableShield`, sobre `ShapeRenderer`/`DrawnShape` portados para a `PoseStack`), o recurso `ICON` (`IconHolder`, os 24 arquivos de `textures/icons`) e o fogo cruzado do booster (`SHRenderHooks.renderFire`).
   - Port: os ícones iam para um atlas próprio (`IconTextureMap`); agora entram no atlas de blocos da 1.21 com o prefixo `icons/` (`assets/minecraft/atlases/blocks.json`), e sem o ícone o booster usa o fogo do vanilla, como o original. O `IconHolder` guarda só os nomes dos sprites (quem procura no atlas é o `Renderer` do booster). O `Point3f`/`Point2f` viraram `Vector3f`/`Vector2f` do JOML.
   - Teste `HeroRenderersTest.shieldRendersOnTheAnchorPart`: a lâmina do Agent Liberty desenha os 240 vértices do escudo pequeno com a textura `blade` e cull, encolhe quando está aberta pela metade e não desenha com o braço direito escondido.
   - O que liga os dois efeitos no jogo: a lâmina segue o `blade_timer`, que o `ModifierBlade` conta (portado aqui; o GameTest `BladeGameTests` confere que abre em 8 ticks e fecha). O booster segue o `dyn/booster_timer`, que os scripts contam só enquanto o herói voa (`fiskheroes:flying`, do `controlled_flight`); o voo entrou na Fase 4, camada 6.
   - `model` (12 usos): o recurso `MODEL` (`ModelHolder`) e os modelos do Tabula (`pack/json/model`: `JsonModel`, `TblModel`, `TblCube`, `TblModelBase`, `AbstractTblModelRenderer`, `TblModelRenderer`), os 13 `.tbl` de `models/tabula`. Port: o `ModelRenderer` do 1.7.10 virou uma parte própria que guarda `ModelPart.Cube`s (o mesmo layout de UV do `ModelBox`) e faz o render com a `PoseStack` (ponto de rotação, Z, Y, X, cubos, filhos; a escala do cubo em volta do ponto de rotação, antes da rotação, como no original). Teste `HeroRenderersTest.modelEffectRendersTheTabulaModel`: o capacete da Arraia Negra desenha os 2 cubos na cabeça, com `helmet` na passada normal e `helmet_lights` na de brilho, e nada com a cabeça escondida. STUB(port): o formato 5 do Tabula (`Tbl5Model`, só o afro do Deadpool Bob Ross).
   - Animações dos modelos: `ModelAnimationHolder` (`model.bindAnimation(...).setData(...)`), `ModelAnimation` e o tipo `TBL` (`ModelAnimationType.TblAnimationType`): a cada desenho, o modelo volta à pose do `.tbl` e as variáveis `{cubo_rotX}`, `{cubo_posY}`... do `.fsk` mexem nos cubos, com os mesmos dados de entrada das animações do corpo. E o deslocamento por cubo (`getCubeOffset`, `CubeOffset`, `anchor.set(parte, offset)`): um efeito preso numa parte do corpo segue a cadeia de cubos do modelo, já animado (o booster da mochila da Arraia Negra sai dos bocais `shape10`/`shape13`). Usos: o capacete que se monta do mk46 (Homem de Ferro), a mochila da Arraia Negra DCEU (abre voando correndo), o sombrero do Señor Cactus (tira o chapéu quando o jogador escreve "m'lady" no chat: o `onServerChat` do `CommonEventHandler`, portado junto) e a garra do Dr. Octopus (só com os tentáculos, `RenderPropTentacles`, ainda stub).
   - Port: o `ModelAnimationType` virou genérico no tipo da parte (`ModelPart` no corpo, a parte própria do port nos modelos do Tabula). O `postRender` do `CubeOffset` (as contas de GL) foi para o `AbstractHeroEffectPositioned.Renderer`, com a `PoseStack`; o `CubeOffset` e o `ModelAnimationHolder` guardam só os dados, porque os scripts os veem também no servidor dos GameTests. Sem `setData`, os dados ficam em zero (o original quebrava).
   - Testes: `HeroRenderersTest.modelAnimationsFindTheirCubes` (as 4 animações de modelo carregam e cada variável de cubo acha o cubo no `.tbl`) e `modelAnimationMovesTheCubes` (o mk46 todo aberto gira a placa do queixo 90° e a desloca 1,6 e 3,5 pixels, e volta à pose do `.tbl` depois do desenho; o deslocamento da mochila acha `shape10` e `shape13`).
   - `HeroEffectJS` (registro com fábricas no lugar do `newInstance`), `HeroEffects`, `EffectAccess`, `HeroEffectPipeline`, `HeroEffectRenderer`, `AbstractHeroEffectOverlay` (com `includeEffects`), `MultiTexture`, `CachedColor`; `HeroRenderer.Pass` e `bindTexture`/`bindDefaultTexture`/`isPassTextured`/`getDefaultTexture`; `HeroRendererJS.commitEffect`/`renderEffects` (era o `postRenderBody`).
   - Port: no original o `ModelBipedMultiLayer.render` desenhava, para cada peça, o corpo, os efeitos, as luzes e os efeitos de novo na passada de brilho. Na 1.21 o `HumanoidArmorLayer` desenha só o corpo; o resto vai para uma camada nova do jogador logo depois da armadura (`HeroEffectLayer`, posta nos dois modelos de skin pelo `EntityRenderersEvent.AddLayers`). O `render()` do script (chamado pela armadura) põe os efeitos na fila da peça, e a fila só existe entre o `RenderPlayerEvent.Pre` e o `Post`.
   - Port: o estado de GL que os efeitos mexiam (textura ligada, cor, máscara e teste de profundidade, mistura aditiva, cull, textura desligada) virou o `EffectRenderState`, e cada combinação vira um `RenderType` (`SHRenderTypes.heroEffect`): a passada normal usa o shader de entidade translúcida, a de brilho o dos olhos (sem lightmap nem sombreado, como o `GL_LIGHTING` desligado com luz cheia). A textura desligada (`glowerlay`) usa uma textura branca 1x1 criada na hora. O `glBlendFunc(SRC_ALPHA, ONE_MINUS_CONSTANT_ALPHA)` do `metal_heat` é aditivo (a constante do GL é 0).
   - Port: o `glowerlay` também cobre a pele do jogador, mas sem a jaqueta, as mangas e a calça da skin da 1.8+.
   - Teste `HeroRenderersTest.effectsQueueAndRenderWithTheirState`: o visor do Raio Negro entra na fila do capacete só com a fila aberta; o `metal_heat` do Cidadão de Aço não desenha na passada normal e, na de brilho, pede o `RenderType` da textura `metal` aditiva com profundidade igual e sem escrever, na cor 0xFFBF7F com metade da opacidade, e devolve o estado.
   - STUB(port): `cape`, `chest`, `wings`, `ears`, `antennae`, `opening_mask`, `arm_overlay`, `wingsuit` (precisam de modelos próprios ou do recurso `CAPE_PHYSICS`); os efeitos no braço em 1ª pessoa (`postRenderArm`); as passadas de encantamento e de dano e o veneno de tutrídio; mobs e mannequins vestidos (só o jogador abre a fila de efeitos); os efeitos do formato antigo em JSON (`HeroEffectJson` e os `HeroEffect*` de `client/render/hero/effect`, que nenhum herói do mod usa).
- [ ] Partículas (34 classes) → `ParticleType` + providers
- [ ] Shaders → core shaders / `RenderType`
- [ ] HUD → `RegisterGuiLayersEvent`
- [ ] Modelos de itens/armas (31 classes, cerca de 7 mil linhas) e modelos `.tbl` (Techne)

### Fase 6: conteúdo
- [ ] Blocos (45) e tile entities (17) → `BlockEntity`; blockstates, loot tables e receitas em JSON
- [ ] GUIs (29) e containers (18) → `Menu`/`Screen`, incluindo o fabricator
- [ ] Receitas customizadas (15) → `RecipeType`/`RecipeSerializer`
- [ ] Projéteis (28), flechas (26), armas (25)
- [ ] Poções → `MobEffect`; spells (11); comandos (8) → Brigadier (feito: `/forceslow`)
- [ ] Assets: `sounds.json`, pastas de textura no padrão 1.21 (`.lang` → JSON já feito: en_us, zh_cn, zh_tw; chaves dos itens ainda no formato antigo)
- [ ] Conquistas → advancements

### Fase 7: compatibilidade
- [ ] NEI (10 classes) → JEI ou EMI
- [ ] Cortar o marketplace do Curse (API antiga) e a compat com Battlegear2

### Fase 8: BookAPI
- [ ] Portar o BookAPI (18 classes, cerca de 800 linhas) e os livros de `assets/fiskheroes/books`

### Fase 9: testes e lançamento
- [ ] Servidor dedicado (separação cliente/servidor)
- [ ] Heropacks da comunidade
- [ ] Junto com os mods do Lunchtime
- [ ] Mostrar ao Fisk antes de publicar; página do CurseForge com os créditos

---

## Inventário

| Módulo | Arquivos .java | Linhas | No port? |
|---|---|---|---|
| `heroes` (núcleo) | 1.588 | ~155.700 | sim |
| `fisktag` | 190 | ~19.900 | não, por enquanto (o núcleo o referencia em 31 arquivos) |
| `gameboii` | 75 | ~4.800 | não (o núcleo o referencia em 13 arquivos: item, rede, conquistas) |
| `fsk` (linguagem de animação) | 14 | ~1.400 | sim, o núcleo depende dele |
| `bookapi` | 18 | ~800 | sim, logo depois do núcleo |

Assets: cerca de 1.570 texturas, 871 JSONs, 267 scripts JS, 81 animações `.fsk`, 28 modelos `.tbl` e 4 shaders.

Maiores sistemas do núcleo, por linhas:

| Sistema | Pacote | Linhas |
|---|---|---|
| Modelos de itens | `client/model/item` | 6.990 |
| Blocos | `common/block` | 5.227 |
| Modifiers de poder | `common/hero/modifier` | 4.621 |
| GUIs | `client/gui` (+ `nodes`, `heropacks`) | ~8.400 |
| Projéteis + flechas | `common/entity/projectile`, `arrow` | ~6.950 |
| Heropacks + API JS | `pack`, `pack/accessor` | ~8.050 |
| Coremod | `asm` | ~4.700 |
| Rede | `common/network` | 3.184 |
| Itens + armas | `common/item`, `item/weapon` | ~5.400 |

---

## Coremod: o que cada transformer vira

Legenda: **A** = atributo nativo da 1.21; **E** = evento do NeoForge; **M** = Mixin; **X** = cortar

A 1.21 trouxe atributos que resolvem vários hacks do original sem Mixin nenhum: `minecraft:scale`, `gravity`, `step_height`, `entity_interaction_range`, `block_interaction_range`, `safe_fall_distance` e `jump_strength`. O controle de tick rate também agora é nativo, via `ServerTickRateManager`.

| Original | O que faz | 1.21.1 | Como |
|---|---|---|---|
| `getModifiedEntityScale`, `getStrengthScale` (Entity, OtherPlayerMP) | Tamanho (Homem-Formiga, Átomo) | **A** | `Attributes.SCALE` |
| `getEntityGravity`, `applyEntityGravity` (Entity, Arrow, Throwable, Gravity) | Gravidade custom | **A** + **M** | `Attributes.GRAVITY` nos vivos; Mixin em `Entity.getGravity()` nos projéteis |
| `getStepDistance` | Altura do passo | **A** | `Attributes.STEP_HEIGHT` |
| `getReachDistanceSq` (NetHandlerPlayServer) | Alcance | **A** | `ENTITY_INTERACTION_RANGE` |
| `TickrateHandler` (MinecraftServer.run) | Câmera lenta / tick rate | **E** | `ServerTickRateManager` |
| `attackEntityFrom` (EntityPlayer) | Dano de soco com força | **E** | `LivingIncomingDamageEvent` / `AttackEntityEvent` |
| `getClosestVulnerablePlayer` (World) | Mobs ignorando invisíveis | **E** | `LivingEvent.LivingVisibilityEvent` |
| `targetableEntitiesWithinAABB` (NearestAttackableAI) | Escolha de alvo | **E** | `LivingChangeTargetEvent` |
| `getHealRate` (FoodStats) | Fator de cura | **E**/**M** | `LivingHealEvent` ou Mixin em `FoodData.tick` |
| `onEntityRemoved` | Limpeza | **E** | `EntityLeaveLevelEvent` |
| `getDrawbackTime` (ItemBow) | Arco mais rápido | **E** | `ArrowLooseEvent` |
| `getBowIconTime` | Animação do arco | **E** | `ItemProperties` (pull) |
| `onClientTick`, `onRenderTick` | Ticks do cliente | **E** | `ClientTickEvent`, `RenderFrameEvent` |
| `getFOVMultiplier` (PlayerSP) | FOV com supervelocidade | **E** | `ComputeFovModifierEvent` |
| `updatePlayerMovementInput`, `disableSprinting` | Controle de movimento | **E** | `MovementInputUpdateEvent` |
| `orientCameraPre/Post`, `setupCameraTransform` | Câmera (voo, tamanho) | **E** + **M** | `ViewportEvent.ComputeCameraAngles` + Mixin em `Camera.setup` |
| `getViewBobbing`, `getDistanceWalked` | Balanço da câmera | **M** | `GameRenderer.bobView` |
| `getNightVision*`, `updateLightmap` | Visão noturna dos trajes | **M** | `GameRenderer.getNightVisionScale`, `LightTexture` |
| `disableLeftClick`, `getRightClickDelay`, `get*ClickKey`, `onPickBlock` | Cliques remapeados para poderes | **E** | `InputEvent.InteractionKeyMappingTriggered` |
| `disableBlockDestruction` (PlayerControllerMP) | Não quebrar blocos | **E** | `PlayerInteractEvent.LeftClickBlock` |
| `applyPlayerRenderTranslation`, `rotateCorpse`, `renderLivingAt` (RenderPlayer) | Pose de voo / rotação | **M** | `LivingEntityRenderer.setupRotations` |
| `ModelBiped.render/setRotationAngles` | Animações do herói | **M** | `HumanoidModel.setupAnim` (TAIL) |
| `RenderBiped/RendererLivingEntity.doRender` | Render do traje | **E** | `RenderLivingEvent` / `RenderPlayerEvent` + `RenderLayer` |
| `renderFirstPersonArm(Post)` | Braço em 1ª pessoa | **E** | `RenderArmEvent` |
| `getFPSwingProgress`, `getFPHeldItem`, `renderItemInFirstPerson` | Item em 1ª pessoa | **E**/**M** | `RenderHandEvent` + Mixin em `ItemInHandRenderer` |
| `getCurrentItem` (InventoryPlayer) | Arma "invocada" na mão | **M** | `Inventory.getSelected` |
| `getArmSwingAnimationEnd` | Velocidade do soco | **M** | `LivingEntity.getCurrentSwingDuration` |
| `noClipCollide`, `getCollidingBoundingBoxes`, `moveEntityStepDown` (Entity.moveEntity) | Atravessar paredes (phasing) | **M** | `Entity.collide` / `noPhysics` |
| Colisão de líquido, folhas, cama, painel, cerca, bloco (`add*CollisionBoxes`) | Correr na água, atravessar blocos | **M** | `BlockBehaviour.getCollisionShape` com `EntityCollisionContext` |
| `moveEntityWithHeading` (EntityLivingBase) | Física de voo | **M** | `LivingEntity.travel` |
| `updatePotionEffects`, `getPotionParticleName/Scale` | Partículas de efeito | **M** | `LivingEntity.tickEffects` |
| `shouldProduceSprintParticles`, `hasStepParticles`, `playStepSound` | Partículas e som de passo | **M** | `Entity.canSpawnSprintParticle`, `playStepSound` |
| Pressure plate / button (`getPlateState`, `isButtonPressed`…) | Acionamento por projéteis/heróis | **M** | `BasePressurePlateBlock`, `ButtonBlock` |
| `getIndirectPowerLevelTo`, `isBlockIndirectlyGettingPowered` | Redstone por poderes | **M** | `Level.getSignal` |
| `skipSetBlock`, `replaceSetBlock`, `skipWeatherTick` (World) | Proteção de blocos / clima | **M** | `Level.setBlock`, `ServerLevel.advanceWeatherCycle` |
| `getEntityTrackingRange` (EntityTracker) | Alcance de rastreio | **M** | `ChunkMap` / `EntityType` |
| `getBrightnessY`, `getSkyBlockTypeBrightness` (Entity, ChunkCache, World) | Brilho de entidades luminosas | **M** | `EntityRenderer.getBlockLightLevel` |
| `getShadowHeight` | Sombra com escala | **X** | A escala nativa já resolve |
| `getInventoryPlayer*` (GuiInventory) | Player escalado no inventário | **X** | O vanilla 1.21 já trata a escala |
| `getSoundRange`, `SoundManager.playSound` | Alcance de sons | **M** | `SoundEngine` / `PlaySoundEvent` |
| `EffectRenderer` (partículas) | Camadas de partícula próprias | **E** | `ParticleRenderType` customizado |
| `handleCreativeTabScroll` (GuiContainerCreative) | Scroll das abas | **X** | O sistema de abas da 1.21 é outro |
| `readFromNBT` (ItemStack) | Conversão de itens antigos | **X** | Não há migração de mundos 1.7.10 |
| `CTBowRenderer` (Battlegear2) | Compat | **X** | — |

Resumo: 4 casos resolvidos com atributos nativos, cerca de 18 com eventos, cerca de 17 com Mixins (mais alguns híbridos evento + Mixin) e 5 cortados.

---

## API de JS (contrato a preservar)

Os scripts dos heróis veem estas classes (`pack/accessor`), com cerca de 490 métodos públicos no total. Manter os mesmos nomes e assinaturas é o que deixa os 267 scripts e os heropacks da comunidade funcionando sem alteração.

| Classe | Métodos | Classe | Métodos |
|---|---|---|---|
| JSEntity | 70 | JSControlPoint | 12 |
| JSEntityLiving | 65 | JSSound | 11 |
| JSEntityGeneric | 39 | JSQuiver | 11 |
| JSDataManager | 31 | JSBlock | 11 |
| JSVector3 | 27 | JSNBTList | 10 |
| JSNBT | 22 | JSDisplayEntity | 10 |
| JSItem | 22 | JSTentacle | 9 |
| JSWorld | 17 | JSShadowDome | 9 |
| JSVector2 | 17 | PackLoader | 8 |
| JSPlayer | 17 | JSTeam, JSRule, JSLocation, JSCoords | 8 cada |
| JSDamageSource | 17 | demais (Modifier, Tameable, Sheep…) | 4–7 |

Atenção especial a `JSNBT`/`JSNBTList`: os scripts esperam NBT, mas na 1.21 os itens usam data components. Os itens vão precisar de um componente "custom data" que finja ser NBT para os scripts.

`JSRule` e `JSTeam` têm ligação com o FiskTag e precisam de stubs.
