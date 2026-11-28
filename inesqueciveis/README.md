# Inesquecíveis

**Modpack:** Bleach Kaisen Bizarre Adventure  
**Minecraft:** Java 1.20.1  
**Loader:** Forge 47.4.28  
**Java:** 17  
**Versão:** 0.1.0-alpha

Mod independente para guardar uma crônica persistente da jornada de cada jogador.

## Registros automáticos
- Primeira entrada do jogador no mundo.
- Viagens entre dimensões.
- Mortes do jogador.
- Derrotas de Ender Dragon, Wither, Warden e Elder Guardian quando o golpe final é atribuído diretamente a um jogador.
- Avanços com apresentação visível, inclusive de outros mods; avanços internos/ocultos são ignorados.

Também permite registrar lembranças personalizadas. Cada entrada guarda dia do mundo, dimensão e coordenadas. Os dados são gravados em `data/inesqueciveis_chronicle.dat` no Overworld e limitados por jogador (128 por padrão).

## Comandos
- `/inesqueciveis ajuda`
- `/inesqueciveis diario [pagina]`
- `/inesqueciveis ultimo`
- `/inesqueciveis marcar <texto>`

## Configuração
`serverconfig/inesqueciveis-server.toml` permite ligar/desligar categorias e ajustar `max_entries_per_player` (32–512).

## Compatibilidade
Não tem dependências obrigatórias de JCraft, Jujutsu Craft ou Kimetsu no Yaiba. Pode funcionar em single-player e servidor dedicado. Não modifica JARs de terceiros.

## Build
Com JDK 17 e Gradle 8.8: `gradle build --no-daemon`. O artefato sai em `build/libs/inesqueciveis-0.1.0-alpha.jar`.

## Estado
Alpha. Exige compilação CI e testes de carregamento, persistência e jogo antes de entrar no perfil principal.
