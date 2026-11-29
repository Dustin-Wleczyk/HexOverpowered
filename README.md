# HexOverpowered for NeoForge 26.3

**Unofficial port for Minecraft 26.3, NeoForge 26.3.0.98 through 26.3.0.102 and Java 25.** All credit for the original project goes to its original owners, authors and credited contributors. [Original project](https://github.com/YukkuriC/HexOverpowered) · [Pinned source and original notices](https://github.com/YukkuriC/HexOverpowered/tree/e25267151b05424a8ea559e4e5abf9cc71d11f78)

Please do not open pull requests on this fork. Send proposed changes for the original project to its maintainers under their contribution rules. Report problems specific to the NeoForge 26.3 port in this fork’s issue tracker when enabled. See the original material below for its authors, artist, translation, and contributor credits and relative asset links. Recorded attribution: YukkuriC (2025)

## Build the port

From the root of a local checkout of the `neoforge-26.3` branch, use JDK 25 and the Gradle wrapper in `port/`. Guide conversion also uses Python 3. The first build needs network access for the wrapper, plugins and ordinary Gradle dependencies.

Set `HEXPORT_MAVEN` to a Maven directory containing the exact paths and SHA-256 values in the [build-input lock](port/dependency-lock.json). Use the pinned Hex Casting JAR and POM and any additional files listed for this project. The historical HexPort-produced artifacts are currently available through the local build-input kit. A fresh checkout needs access to those exact files before it can build.

```sh
cd port
./gradlew "-PhexLocalMaven=${HEXPORT_MAVEN:?Set HEXPORT_MAVEN to the extracted maven directory}" :jar
```

In Windows PowerShell, run `cd port` followed by `.\gradlew.bat "-PhexLocalMaven=$env:HEXPORT_MAVEN" :jar`. The gameplay JAR appears in `port/build/libs/` relative to the repository root. Copy that JAR and its required mods into a fresh NeoForge 26.3.0.98 through 26.3.0.102 profile’s `mods/` directory.

### Required runtime dependencies

- Hex Casting `[1.0.0]`
- Kotlin for Forge `[6.4.0,)`

### Optional runtime integrations

Hexal

### Pinned local build and verification inputs

- `at.petrak.hexcasting:hexcasting:1.0.0+26.3.r34.e4eb6b46ee9b` (pinned-base)
- `org.hexcasting.addons.fixture:hexcellular:1.1.1+26.3.1.r34.c39c99c4d43a` (hexoverpowered-runtime)

## Notices

The original notice and upstream authoring files are retained at their original paths. The port build also carries the applicable project notice. The pinned upstream source remains at the repository root. The NeoForge 26.3 implementation, build, and guide inputs live in `port/`. [Port provenance](port/PORT-SOURCE.json)


## Original upstream documentation

# Hex Overpowered

[![Curseforge](https://badges.moddingx.org/curseforge/versions/1173074) ![CurseForge](https://badges.moddingx.org/curseforge/downloads/1173074)](https://www.curseforge.com/minecraft/mc-mods/hexoverpowered)  
[![Modrinth](https://badges.moddingx.org/modrinth/versions/PkhtCPsD) ![Modrinth](https://badges.moddingx.org/modrinth/downloads/PkhtCPsD)](https://modrinth.com/mod/hexoverpowered)

as the name reveals, this mod contains some OP stuff for Hex Casting

[<img src="https://github.com/SamsTheNerd/HexGloop/blob/73ea39b3becd/externalassets/hexdoc-badgecozy.svg?raw=true" alt="A badge for hexdoc in the style of Devins Badges" width=180>](https://yukkuric.github.io/HexOverpowered)
[<img src="https://github.com/SamsTheNerd/HexGloop/blob/73ea39b3becd/externalassets/addon-badge-cozy.svg?raw=true" alt="A badge for addons.hexxy.media in the style of Devins Badges" width=160>](https://addons.hexxy.media)

### WARNING: All features enabled by default, turn off those unwanted before playing, or create feature request issues [HERE](https://github.com/YukkuriC/HexOverpowered/issues) if not configurable

## General

_note: all features that currently can't be turned off are marked with `☆`_  
_note 2: features which are controlled by `hexoverpowered-mixin.ini` rather than `hexoverpowered-common.toml` are marked with `△`, editing which requires a full restart for changes to apply_

- displays spell inside casting items (ItemPackagedHex)
- disables item dropping of certain mishaps
- re-enable TP for various limited entities
- Player entity iota (true name) keeps valid even if the player not inside current dimension
- a set of spells manipulating player's staff environment (mind stack)
    - pushing/poping iota between current context and mind stack
    - getting the size of mind stack
    - getting all patterns drawn inside the staff canvas
- extra player mana(media) bar
    - `☆` has max priority
    - `☆` a pair of patterns to query player's current/max personal media amount
    - configurable max value & regeneration
    - attribute driven, can be adjusted by modifiers, commands, etc.
    - active after player is enlightened, or any time, depends on config
    - fake players don't regenerate media by default; can be turned on
    - triggers events when consuming/regenerating personal media pool
        - event handlers inside class `io.yukkuric.hexop.personal_mana.PersonalManaEvents`
        - also registered as global access `PersonalManaEvents` & `PersonalMediaEvents` inside startup & server script scopes if `KubeJS` installed
        - a simple example using these events in `KubeJS`: [HERE](https://github.com/YukkuriC/hex_playground/blob/main/server_scripts/HexOP_TrainingPersonalMedia.js)
- (1.20 exclusive) amethyst budding crystal growth accelerator circle
    - configurable cost, required base media & max accelerate power

---

- OP spells:
    - schedule code to be called in certain ticks later

- OP great spells:
    - `YJSP's Charge Media`: recharges casting item / circle / wisp / personal media pool to 114514 dust
        - (id: `hexoverpowered:yjsp_media`, could be set forbidden in base Hex's config)
    - `Factor Cut`: a pattern to factorize enemy's health as integer with input number, with higher efficiency using prime factors
        - Usage 1: `living -> int` reads a living entity's health as an integer to be factorized and divided
            - with no cost `:3`
            - health values too high will be limited to `2147483647`
        - Usage 2: `living, int -> int` divides it's health with given factor and returns the divided result, with various edge cases
            - specially destroys target with `<= 1` health for free
            - if input 1, attack 1 like a brainsweep mishap with cost without program flow break
            - prime divisor has constant cost while non-prime has linear scaled cost
        - Also works on targets with registered in [`EntityHealthAccessors`](https://github.com/YukkuriC/HexOverpowered/blob/main/common/src/main/java/io/yukkuric/hexop/helpers/attack/EntityHealthAccessors.kt), with an example implementation of boats/minecarts

---

- Hexcellular interop
    - executable PropertyIota
- Hexal interop
    - item handler for mote nexus
        - supports interaction with hoppers, AE/RS, etc.
        - `△` optional GUI to display (first 6x9) mote entries
- HexParse interop
    - makes artifacts read/writeable via HexParse methods

## Forge Exclusive

- Mekanism interop
    - use MekaSuit's battery as media provider

The optional Nexus adapter compiles against `org.hexcasting.addons.integration:hexal-nexus:0.3.1+26.3.1.r34.568681200796`. Build the matching Hexal source independently and stage that artifact using the locked Maven paths.

## Build inputs from public sources

To prepare the locked dependencies from public sources, use the [Hex Casting bootstrap](https://github.com/Dustin-Wleczyk/HexMod/blob/neoforge-26.3/port/README.md#build-from-source) with this port and its producer checkouts. Pass its Maven directory to the documented wrapper command.
