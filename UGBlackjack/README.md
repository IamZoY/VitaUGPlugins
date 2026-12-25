# UG Blackjack

VitaLite plugin for blackjacking Menaphite Thugs, Pollnivneach Bandits, and any other NPC that has Knock-out.

It is a normal external plugin: `@PluginDescriptor` on `VitaBlackjackPlugin`, built against `net.runelite:client`, `com.tonic:base-api` and `com.tonic:api`, same layout as the [VitaLite example plugin](https://github.com/Tonic-Box/VitaLiteExamplePlugin) and the plugins in [VitaPluginsSource](https://github.com/Tonic-Box/VitaPluginsSource).

## What it does

- **One-click blackjack.** Left click is Knock-out until the hit lands. A landed hit is the game line "You smack the bandit over the head and render them unconscious." or the NPC playing the knockout animation (they fall). Either one switches left click to Pickpocket for the stun window (4 ticks by default), and it stays on Pickpocket while that animation is still playing. A glancing blow ("Your blow only glances off the bandit's head.") leaves Pickpocket up for two ticks so the next click can cancel the second hit. The chatbox and the NPC animation are read once per game tick, every 600ms.
- **Auto eat.** Eats or drinks when hitpoints are at or below a threshold. The food list is ordered. Jug of wine is first, then strawberries.
- **Full automation.** Start it from the side panel. It eats at a hitpoint line rolled between the two thresholds, opens coin pouches, walks onto the NPC, then knocks out and pickpockets. A new knock-out waits an extra tick about two thirds of the time. If combat chat starts, it opens the curtain and climbs the Pollnivneach stairs or ladder, then comes back down. With Buy jugs of wine on, it drops empty jugs, buys from Ali the Barman, and hops when the shop is empty. It can follow VitaLite's Break Handler.

One-click and auto eat run while the plugin is enabled. Full automation runs only after you press Start, and only if Full automation is turned on.

## Build

JDK 11 or newer. VitaLite's API has to be in the local Maven repository first (`buildAndPublishAll` in a VitaLite checkout).

```
gradlew.bat build
```

That writes `build/libs/UGBlackjack-1.0.0.jar` and copies it to `%USERPROFILE%\.runelite\sideloaded-plugins`. The plugin list name is UG Blackjack.

## Vita Hub

In the client's Vita Hub, add the repository `IamZoY/VitaUGPlugins`. The hub loads `plugins.json` from the root of that repo and downloads the jar from the GitHub release. `hub-catalog-entry.json` is only a snippet for a fork of [VitaLitePlugins](https://github.com/Tonic-Box/VitaLitePlugins). To publish on the official hub, send TonicBox that snippet. For a fork of the hub, add this to `catalog.json`:

```json
{
  "id": "ugblackjack",
  "version": "1.0.0",
  "author": "IamZoY",
  "minVita": "1.13.6_8",
  "requires": [],
  "source": "https://github.com/IamZoY/VitaUGPlugins",
  "readme": "https://github.com/IamZoY/VitaUGPlugins/blob/main/UGBlackjack/README.md",
  "project": "../VitaUGPlugins/UGBlackjack",
  "task": "jar",
  "jar": "build/libs/UGBlackjack-*.jar",
  "icon": "src/main/resources/com/tonic/vitablackjack/icon.png"
}
```

`project` is relative to the hub repo. Put this project next to it, or change the path. Raise `version` before `publishRelease` when you ship an update. The hub reads the name, description and tags from `@PluginDescriptor`.

## Using it

Stand next to the NPC with a blackjack equipped. Menaphite Thug is the default. Bandit is the Pollnivneach bandit. Custom name matches any Knock-out NPC whose name contains the text.

Jug of wine is the usual food (Faisal the Barman in Pollnivneach). Strawberries are the next default, since they heal the most per inventory slot. Lure is not used: lure only matters when other NPCs can see the target, and a closed house does not need it. Coin pouches are opened by name, so Menaphite, Bandit and the other pouch types are all covered. Open runs when a stack reaches the configured size, and also when the game says a pouch has to be emptied. A full inventory, or 28 pouches, makes failed pickpockets come back as "inventory full", which still counts as the fast guaranteed attempt and still interrupts a second hit.
