# Fisk's Superheroes — port para NeoForge 1.21.1

Port do Fisk's Superheroes 2.4.0 (Minecraft 1.7.10, por FiskFille) para NeoForge 1.21.1, feito com permissão do autor.

- Progresso e plano: [PORTING.md](PORTING.md)
- Compilar: `gradlew build` (o .jar sai em `build/libs`)
- Testar no jogo: `gradlew runClient`
- Testes automáticos: `gradlew test` (rodam dentro do FML; sem acesso aos assets da Mojang, use `gradlew test -PofflineAssets`)

Requer JDK 21.
