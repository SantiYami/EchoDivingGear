<div align="center">

<img src="src/main/resources/icon.png" width="128" alt="Echo Diving Gear icon">

# Echo Diving Gear

**Deep Dark gave netherite an Echo upgrade. Your diving suit deserves one too.**

A small addon between [Create](https://github.com/Creators-of-Create/Create) and [Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark).

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=for-the-badge)](https://www.minecraft.net)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1-E0732C?style=for-the-badge)](https://neoforged.net)
[![For Create + Deep Dark](https://img.shields.io/badge/For-Create_%2B_Deep_Dark-1FA2B5?style=for-the-badge)](#-installation)
<br>
[![Release](https://img.shields.io/github/v/release/SantiYami/EchoDivingGear?style=flat-square)](https://github.com/SantiYami/EchoDivingGear/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/SantiYami/EchoDivingGear/total?style=flat-square)](https://github.com/SantiYami/EchoDivingGear/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)

**[⬇ Download the latest release](https://github.com/SantiYami/EchoDivingGear/releases/latest)**

<img src="docs/hero.png" width="760" alt="A player in the full Echo diving suit in a sculk room, with trimmed suits on armor stands behind">

</div>

---

## 🌊 Why

Create: Deep Dark adds **Echo armor**, the step after netherite: same defense, more knockback resistance, and **Resistance and Strength** while you wear the full set.

Create's **netherite diving gear** stops at netherite. So you had to pick: swim through lava, or wear the Echo armor. Now you can have both.

## ✨ What it adds

| Item | Made from | Keeps from Create | Gets from Echo |
|---|---|---|---|
| **Echo Diving Helmet** | Netherite Diving Helmet | Underwater breathing, lava immunity and lava vision with the full set | Echo armor stats, counts as an Echo Helmet |
| **Echo Backtank** | Netherite Backtank | Stores pressurized air, can be placed and refilled with rotation | Echo armor stats, counts as an Echo Chestplate |
| **Echo Diving Boots** | Netherite Diving Boots | Fast sinking, walking underwater, ignores belts | Echo armor stats, counts as Echo Boots |

All three are made on a **smithing table**, the same way Deep Dark upgrades netherite:

> Echo Upgrade Smithing Template + netherite diving piece + Echo Ingot

They keep the air, enchantments and name of the piece you upgrade.

Already have Deep Dark's Echo armor? Like Create does for netherite, you can turn it into diving gear instead:

> Echo Upgrade Smithing Template + Echo armor piece + copper diving piece

This route costs more (the Echo armor piece already used an Echo template and an Echo Ingot), so it's a conversion, not a shortcut. The result keeps the enchantments and name of the Echo armor piece, and the backtank starts empty.

<p align="center"><img src="docs/recipe.png" width="420" alt="JEI: Echo Upgrade Smithing Template + Netherite Diving Helmet + Echo Ingot gives the Echo Diving Helmet"></p>

### 🔱 Echo Spear (with VanillaBackport)

If [VanillaBackport](https://modrinth.com/mod/vanillabackport) is installed, which backports the spears, you also get the **Echo Spear**: its netherite spear upgraded like Deep Dark's Echo Sword.

> Echo Upgrade Smithing Template + Netherite Spear + Echo Ingot

- It's a full VanillaBackport spear: jab, charged lunge, animations and spear enchantments all work, and mobs that use spears use it too.
- It hits like the netherite spear and has the Echo Sword's durability (2124) and enchantability. It is fire resistant and is repaired with Echo Ingots.
- Like the Echo Sword, every hit inflicts **Weakness and Darkness for 5 seconds**: level II with Deep Dark's `strong_sword` option on (the default), level I with it off.
- Its spearhead has the Echo Sword's teal glow running along the blade, in sync with the sword, on a leather shaft.

Without VanillaBackport the spear doesn't exist and its recipe doesn't load, so nothing changes.

<p align="center"><img src="docs/spear.png" width="640" alt="First-person view holding the Echo Spear in front of a husk, with the Echo Spear, Netherite Spear and Echo Sword in the hotbar"></p>

### 🪡 Armor trims

Create turns off armor trims on its diving gear. The Echo pieces accept them on a smithing table, show them on the item icons (helmet and boots) and when worn, **including the backtank**, whose trim Create's own renderer would otherwise hide.

<p align="center"><img src="docs/trims.png" width="760" alt="Four Echo diving suits with diamond, redstone, gold and amethyst trims"></p>

### 🛡 Full set bonus

Create's netherite diving set has no diving leggings: you wear regular netherite leggings. The Echo set follows the same rule:

**Echo Diving Helmet + Echo Backtank + Echo Leggings + Echo Diving Boots** → Resistance and Strength, the same as Deep Dark's full Echo set. You can also mix them with Deep Dark's helmet, chestplate or boots. The three diving pieces describe the bonus in their tooltip summary (hold Shift).

The level follows Deep Dark's `strong_armor` option: **II** by default, **I** if it's off. The same four pieces also give Create's lava immunity and lava vision, because they are fire resistant.

<table align="center"><tr>
<td><img src="docs/inventory.png" width="340" alt="Inventory with the full set on and the Resistance and Strength effects"></td>
<td><img src="docs/tooltip.png" width="320" alt="Shift summary of the Echo Diving Helmet, with the full set bonus"></td>
</tr><tr>
<td><img src="docs/lava.png" width="340" alt="Clear vision inside lava with the full set"></td>
<td><img src="docs/backtank.png" width="320" alt="The placed Echo Backtank charging from a Create motor, next to a netherite backtank"></td>
</tr></table>

## 🎨 Textures

The Echo gear is Create's netherite diving gear in Deep Dark colors, with each netherite color family getting its own: **sculk navy** for the dark body, **teal** plates, **cold silver** metal, **ancient-city ivory** straps and **glowing cyan** lights. The helmet gets a **cyan glass visor** that you can see the wearer's eyes and face through, and Create's big respirator becomes a small mouthpiece below them.

These textures are **built when the game loads**, from the Create textures already in your game. This mod ships no copy of Create's art, only the recipe: the color swap and the visor. It takes a few milliseconds, once, and the result is ordinary textures, so it costs nothing while you play. The Echo Spear is built the same way, from VanillaBackport's netherite spear. They come from a built-in pack called *Echo Diving Gear textures*, at the bottom of the pack list, so resource packs can still retexture the Echo gear.

<p align="center"><img src="docs/visor.png" width="360" alt="Close-up of the glass visor showing the wearer's eyes"></p>

## 📦 Installation

1. NeoForge for Minecraft **1.21.1**, with [Create](https://modrinth.com/mod/create) 6.0.10 or newer and [Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark) 3.0 or newer.
2. Drop `echodiving-neoforge-1.21.1-<version>.jar` into your `mods` folder.
3. Optional: [VanillaBackport](https://modrinth.com/mod/vanillabackport) 1.2 or newer for the Echo Spear.

It adds new items, so it goes on **both the client and the server**.

🌍 Translated into English, Spanish, Portuguese (Brazil and Portugal), French, Italian, Catalan, Romanian, German, Polish, Russian, Ukrainian, Chinese (Simplified and Traditional), Japanese and Korean, using Create's and Minecraft's own terms in each language.

> [!NOTE]
> Tested in a dev client and server with **Create 6.0.10**, **Create: Deep Dark 3.0.2** and **NeoForge 21.1.266**: recipes, the full set bonus, Create's lava immunity, the placed backtank, the textures and the glass visor on players, mobs and armor stands, armor trims, JEI, the first-person sleeve and the tooltips. The Echo Spear was tested with **VanillaBackport 1.2.2**: the jab attack and its effects, the held and icon models, the spear tag and recipe, and loading without VanillaBackport. Screenshots are from that dev client.

## 🔧 How it works

- The items are Create's own `DivingHelmetItem`, `BacktankItem` and `DivingBootsItem`, built with Deep Dark's `echo_armor` material. That way every diving feature, and the Echo stats, come from the original mods.
- The placed Echo Backtank joins Create's backtank block entity through NeoForge's `BlockEntityTypeAddBlocksEvent`, so it charges air like any backtank.
- Two small mixins give the Echo Backtank its own cogs and shaft models and its own name when placed. Create only checks for "netherite or copper" in both places.
- Armor is normally drawn in cutout mode: each pixel is solid or invisible. A third mixin draws only the Echo suit texture as translucent, so the visor can be glass. Every other pixel of the suit is fully opaque.
- A render layer draws the armor trim on the worn Echo Backtank, which Create's layered armor renderer skips. Same approach as [Create: Backtank Trims](https://github.com/MoshiKiwi/Create-BacktankTrims) uses for the netherite backtank.
- The Echo Spear is VanillaBackport's own `SpearItem` and is in the `minecraft:spears` tag, so every spear behavior comes from VanillaBackport. It is only registered when VanillaBackport is loaded; the recipe has a `mod_loaded` condition and the tag entry is optional. A small mixin swaps in its long held model, like VanillaBackport does for its own spears.
- A short tick handler gives the full set bonus when Echo diving pieces are part of the set. Sets made only of Deep Dark's armor are left to Deep Dark.

## 🛠 Building

```sh
./gradlew build                            # jar in build/libs/
./gradlew runClient -PextraMods=<folder>   # dev client with the Create and Deep Dark jars from <folder>
```

## 🙏 Credits

| | |
|---|---|
| **[Create](https://github.com/Creators-of-Create/Create)** by the [Creators of Create](https://github.com/Creators-of-Create) | The diving gear, its models and the code this addon builds on. |
| **[Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark)** by robinfrt | The Echo armor, its material, the Echo Ingot and the upgrade template. |
| **[VanillaBackport](https://github.com/ItsBlackGear/VanillaBackport)** by ItsBlackGear | The spears the Echo Spear is built on. |
| **[Deep Diving Gear](https://github.com/Ace-Tonba/Deep-Diving-Gear)** by Ace-Tonba | The same idea for *Deeper and Darker*, which showed it could be done. |
| **[Create: Backtank Trims](https://github.com/MoshiKiwi/Create-BacktankTrims)** by MoshiKiwi | The trick for drawing trims on Create's layered backtank. |

## 📄 License

[MIT](LICENSE). Create's textures and models are used from your own Create install while the game runs: the textures are recolored in memory and the models are referenced as parents. The Echo Spear's textures are built the same way from VanillaBackport's netherite spear textures. None of them are copied into this repository or the jar. Echo Diving Gear does not include or redistribute Create, Create: Deep Dark or VanillaBackport. Not affiliated with their authors, Mojang Studios or Microsoft.

---

<details>
<summary>🇪🇸 Español</summary>

**Echo Diving Gear** mejora el equipo de buceo de netherita de [Create](https://github.com/Creators-of-Create/Create) con el lingote de eco de [Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark), en NeoForge 1.21.1.

**Qué añade:** casco de buceo, tanque y botas de buceo de eco. Se hacen en la **mesa de herrería**, igual que la armadura de eco: plantilla de mejora de eco + pieza de buceo de netherita + lingote de eco. Si ya tienes la armadura de eco de Deep Dark, también puedes convertirla, como hace Create con la netherita: plantilla de mejora de eco + pieza de armadura de eco + pieza de buceo de cobre (es más cara, así que es una conversión y no un atajo). Conservan todo lo de Create (respirar bajo el agua, inmunidad a la lava, aire presurizado, botas pesadas) y tienen las estadísticas de la armadura de eco.

**Bono de set:** igual que con la netherita, que tampoco tiene pantalones de buceo. *Casco de buceo de eco + tanque de eco + pantalones de eco + botas de buceo de eco* dan **Resistencia y Fuerza**, como el set de eco completo de Deep Dark. También se pueden mezclar con el casco, la pechera o las botas de eco normales. El nivel sigue la opción `strong_armor` de Deep Dark (II por defecto).

**Lanza de eco (con VanillaBackport):** si tienes [VanillaBackport](https://modrinth.com/mod/vanillabackport), también aparece la **lanza de eco**: plantilla de mejora de eco + lanza de netherita + lingote de eco. Es una lanza completa de VanillaBackport (estocada, embestida, encantamientos), pega como la de netherita, tiene la durabilidad de la espada de eco y, como ella, cada golpe aplica **Debilidad y Oscuridad por 5 segundos** (nivel II con la opción `strong_sword` de Deep Dark). La punta tiene el brillo turquesa animado de la espada y el asta es de cuero. Sin VanillaBackport, la lanza no existe y no cambia nada.

**Trims:** aceptan trims de armadura en la mesa de herrería y se ven en los íconos y puestos, también en el tanque.

**Instalación:** pon el jar en `mods`. Añade items nuevos, así que va **en el cliente y en el servidor**. Necesita Create 6.0.10+ y Create: Deep Dark 3.0+. Está traducido a 15 idiomas, con los términos que ya usan Create y Minecraft en cada uno.

**Texturas:** son las de netherita de Create con colores del Deep Dark: azul marino de sculk, placas teal, metal plateado, correas marfil de la Ciudad Antigua y luces cian, con un **visor de vidrio translúcido** que deja ver la cara de quien lo lleva. Se generan al cargar el juego a partir de las texturas de Create que ya tienes instaladas; el mod no incluye ninguna copia del arte de Create. Tarda unos milisegundos una sola vez y no afecta el rendimiento al jugar. Los resource packs pueden reemplazarlas.

</details>
