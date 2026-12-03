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

<img src="docs/showcase.png" alt="Echo diving suit from the front and the back, the placed Echo Backtank next to Create's netherite one, and the first-person sleeve">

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

### 🛡 Full set bonus

Create's netherite diving set has no diving leggings: you wear regular netherite leggings. The Echo set follows the same rule:

**Echo Diving Helmet + Echo Backtank + Echo Leggings + Echo Diving Boots** → Resistance and Strength, the same as Deep Dark's full Echo set. You can also mix them with Deep Dark's helmet, chestplate or boots.

The level follows Deep Dark's `strong_armor` option: **II** by default, **I** if it's off. The same four pieces also give Create's lava immunity, because they are fire resistant.

## 📦 Installation

1. NeoForge for Minecraft **1.21.1**, with [Create](https://modrinth.com/mod/create) 6.0.10 or newer and [Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark) 3.0 or newer.
2. Drop `echodiving-neoforge-1.21.1-<version>.jar` into your `mods` folder.

It adds new items, so it goes on **both the client and the server**.

> [!NOTE]
> Tested in a dev client and server with **Create 6.0.10**, **Create: Deep Dark 3.0.2** and **NeoForge 21.1.266**: recipes, the full set bonus, Create's lava immunity, the placed backtank, the armor on mobs, the first-person sleeve and the tooltips.

## 🔧 How it works

- The items are Create's own `DivingHelmetItem`, `BacktankItem` and `DivingBootsItem`, built with Deep Dark's `echo_armor` material. That way every diving feature, and the Echo stats, come from the original mods.
- The placed Echo Backtank joins Create's backtank block entity through NeoForge's `BlockEntityTypeAddBlocksEvent`, so it charges air like any backtank.
- Two small mixins: one gives the Echo Backtank its own cogs and shaft models, the other gives the placed block its own name. Create only checks for "netherite or copper" in both places.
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
| **[Deep Diving Gear](https://github.com/Ace-Tonba/Deep-Diving-Gear)** by Ace-Tonba | The same idea for *Deeper and Darker*, which showed it could be done. |

## 📄 License

[MIT](LICENSE). The textures are original pixel art made for this mod. The 3D models of the placed backtank come from Create at runtime, as parent models; they are not copied here. Echo Diving Gear does not include or redistribute Create or Create: Deep Dark. Not affiliated with their authors, Mojang Studios or Microsoft.

---

<details>
<summary>🇪🇸 Español</summary>

**Echo Diving Gear** mejora el equipo de buceo de netherita de [Create](https://github.com/Creators-of-Create/Create) con el lingote de eco de [Create: Deep Dark](https://www.curseforge.com/minecraft/mc-mods/create-deep-dark), en NeoForge 1.21.1.

**Qué añade:** casco de buceo, tanque y botas de buceo de eco. Se hacen en la **mesa de herrería**, igual que la armadura de eco: plantilla de mejora de eco + pieza de buceo de netherita + lingote de eco. Conservan todo lo de Create (respirar bajo el agua, inmunidad a la lava, aire presurizado, botas pesadas) y tienen las estadísticas de la armadura de eco.

**Bono de set:** igual que con la netherita, que tampoco tiene pantalones de buceo. *Casco de buceo de eco + tanque de eco + pantalones de eco + botas de buceo de eco* dan **Resistencia y Fuerza**, como el set de eco completo de Deep Dark. También se pueden mezclar con el casco, la pechera o las botas de eco normales. El nivel sigue la opción `strong_armor` de Deep Dark (II por defecto).

**Instalación:** pon el jar en `mods`. Añade items nuevos, así que va **en el cliente y en el servidor**. Necesita Create 6.0.10+ y Create: Deep Dark 3.0+.

**Texturas:** son pixel art original hecho para este mod.

</details>
