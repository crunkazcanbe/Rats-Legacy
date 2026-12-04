# Rats Legacy (Unofficial 1.12.2 port) — PREVIEW

**Rats for 1.12.2 with the newest Rats content brought back.** Based on **Rats 3.2.21 "Rebirth of the Plague"** (RatN,
continuing Alexthe666's official 1.12.2 Rats) plus new content ported from Rats 1.20.1 (8.1.3), for
**Minecraft 1.12.2** (Forge / Cleanroom).

Mod id `rats` and every registry name are unchanged, so **your 1.12.2 Rats worlds keep working** — just swap the jar
(keep only one Rats jar in `mods/`).

> **PREVIEW / beta.** Play-tested in survival, but there will be bugs. Please
> **[report them here](../../issues/new?template=bug_report.md)** — not to Alex or the RatN team.

![Rat King](docs/images/rat_king_boss.png)

## Screenshots
| | |
|---|---|
| ![Dyed rat](docs/images/dyed_magenta_rat.png) | ![Rat cage with wheel, bottle and hammock](docs/images/rat_cages_wheel_bottle_hammock.png) |
| ![Undead upgrade + party hat](docs/images/undead_upgrade_party_hat_rat.png) | ![Ratfish](docs/images/ratfish.png) |
| ![Farmer rat](docs/images/farmer_rat_harvest.png) | ![Ratlantis](docs/images/ratlantis.png) |

## Everything 1.12 Rats already had
Taming with cheese, rat commands (wander/sit/follow/hunt/gather/harvest/transport), 57 upgrades (miner, lumberjack, farmer,
fisherman, crafter + Rat Crafting Table, ore doubling, chef, aquatic, ender, dragon ...), Rat Tubes, cages with hammocks,
igloos, water bottles, seed bowls and breeding lanterns, breeding variants, dancing to music, cheese from milk in a cauldron,
garbage piles, rat traps, Pied Piper, Plague Doctor + plague, Black Death boss, Ratlantis dimension with Neo-Ratlantean,
Ratlantean Automaton, Pirats and more.

## New in Rats Legacy (from Rats 1.20.1, 8.1.3)
| Feature | How |
|---|---|
| **Rat Wheel** cage decoration | right-click a cage floor with a Rat Wheel; tamed rats hop in and run (animated), making 10 FE/t (20 with Speed upgrade) into machines beside the cage |
| **Rat dyeing** | right-click your rat with any dye; Dye Sponge removes it; name a rat `jeb_` for rainbow fur |
| **Hairless** breeding variant | rare baby when breeding |
| Upgrades: **Angel** (comes back as a ghost after a minute), **Undead** (monsters ignore it, skeleton look), **Demon** (fireproof, sets enemies on fire), **Natural Remedy** (heals), **Supporter** (throws healing/buff potions at you), **Tick Accele-RAT-or** + **Time Manipu-Rat-or** (speed up crops and machines), **DJ** (plays the record it holds, music follows it), **Carrat** (right-click when hungry to nibble) | craft from Basic Upgrade, see JEI |
| **Rat Whistle** | sends all your rats to their home point |
| **Rat Papers** | bind to your rat, right-click a friend to give it away |
| **Rat Attractor** | redstone-powered, wild rats walk to it |
| **Rat King** boss | 9 Filth -> Ball of Filth, give it to a wild rat (not on Peaceful). Drops Rat King's Crown + Tangled Rat Tails |
| Halo hat, Party hat, Rat Skull, Tangled Rat Tails, Compressed Garbage, Filth | |

Recipes that used 1.13+ items were changed: Demon upgrade uses obsidian + magma cream (no crying obsidian / nether cheese),
Party Hat is paper + string.

Also fixed two upstream bugs: wild rats could never reach dropped cheese, and summoned / old-save rats had a search
radius of 0 (so they could not be tamed).

## Requirements
- Minecraft **1.12.2** with **Forge 14.23.5.2860+** or **[Cleanroom](https://github.com/CleanroomMC/Cleanroom)**
- **[LLibrary 1.7.20](https://www.curseforge.com/minecraft/mc-mods/llibrary/files/all?version=1.12.2)** (not bundled)
- Optional: [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) for upgrade recipes

## Known issues
- Still to come from modern Rats: Trash Can, garbage variants, Ghost Pirat, Demon Rat, Rat Protector, Ratbot,
  Ratlantis gear, Flying Dutchrat, Rat Baron + biplane, mounts, Rat Quarry and a few upgrades.
- Not play-tested yet: Angel respawn, DJ, Supporter, tick upgrades, Rat Whistle / Papers / Attractor, Black Death,
  dedicated servers.
- Upstream quirks: Ratlantis arrival is in an air pocket on the sea floor; dying in Ratlantis respawns you there;
  cascading-worldgen warnings in Ratlantis. Wild rats flee when you look at them (by design): drop cheese and look away.

## Please report bugs!
Found something broken? **[Open an issue](../../issues/new?template=bug_report.md)** with your log
(`logs/latest.log`) and mod list. Every report helps.

## Credits & license
- **[Rats](https://github.com/AlexModGuy/Rats)** by **Alexthe666** and **GizmoTheMoonPig** with all Rats contributors.
- **[RatN 3.2.21](https://github.com/Davoleo/Rats)** by **Davoleo** and the Rebirth of the Night (RotN) team.
- Code and assets **LGPL-3.0**; this port is LGPL-3.0 too (see `LICENSE`, `LICENSE-GPL-3.0`, `NOTICE.md`).
  The original authors are not affiliated with this port.
- Made with AI (Claude Opus 5.5), directed by Josie. Built with Claude Code and Blockbench.
