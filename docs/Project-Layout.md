# Project Layout

```
common/                                  Version-independent code and assets
  src/main/java/dev/propulsionteam/computed/
    graph/                               Node API, graph model, evaluator, codec
      nodes/{constants,logic,math,displays}/   One file per built-in node
    editor/                              Skija editor (layout, rendering, input)
    ScreenMetrics.java
  src/main/resources/assets/computed/    Font, block textures, lang
versions/<mc>/                           One folder per Minecraft version
  gradle.properties                      minecraft_version, neo_version, java_version, ...
  src/main/java/.../                     Minecraft/NeoForge glue: blocks, screens, networking
gradle/neoforge-version.gradle           Shared build logic; adds common/ to every version
```

**Rule:** everything in `common/` must avoid Minecraft and NeoForge types. It may use Skija and plain Java. All node
code (the API on these pages) is in `common/`, so it is compiled unchanged into the jar of every supported
Minecraft version.

Minecraft-specific code (the `Screen` host, packets, the computer block entity that stores the graph) lives under
`versions/<mc>/`.

`gradlew build` builds one jar per version and collects them in the root `build/libs/`.
