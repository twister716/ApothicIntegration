<img src="src/main/resources/apothic_integration.png" alt="Apothic Integration" width="128">

# Apothic Integration

An addon for [Apotheosis](https://www.curseforge.com/minecraft/mc-mods/apotheosis) that lets you break down gear from other mods in the Salvaging Table and get its materials back.

## Features

- **Works automatically.** The material you get back is the one that repairs the gear in an anvil, so most modded gear works without any setup.
- **Balanced returns.** Tools, weapons and shields give 0-1 of the material, and armor gives 1-3. Damaged gear can give less.
- **Keeps rarity materials.** Gear with an Apotheosis rarity gives its rarity material as well.
- **JEI support.** The added recipes show up in JEI.

Vanilla gear, gear that already has a salvaging recipe, and gear that can't be repaired with a material are left unchanged.

## Requirements

| Minecraft | NeoForge | Apotheosis |
| --- | --- | --- |
| 1.21.1 | 21.1.235+ | 8.9.1+ |
| 26.1.2 | 26.1.2.114+ | 9.2.0+ |

## For modpack makers

Gear and materials in the item tag `apothic_integration:not_salvageable` don't get a salvaging recipe. To add your own, put this file in a datapack:

`data/apothic_integration/tags/item/not_salvageable.json`

```json
{
  "values": [
    "examplemod:example_sword"
  ]
}
```

## Building

```
./gradlew buildAndCollect
```

The jars for every supported version are placed in `build/libs/<version>/`.

## License

Licensed under the [MIT License](LICENSE).
