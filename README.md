# TownyAlerts

**Created by DynaDev**

TownyAlerts is a small community plugin that listens to official Towny events and sends configurable administrative alerts to Discord through the existing DiscordSRV bot. It is observational: it does not manage Towny, alter taxes or balances, replace DiscordSRV, use webhooks, or store a bot token.

## Requirements and compatibility

- Paper, Folia, or Purpur (current Towny 0.102+ no longer supports Spigot/CraftBukkit).
- Towny 0.100.4.0 or newer.
- DiscordSRV 1.30.5 or a binary-compatible JDA 4 build.
- Java 17 minimum for TownyAlerts bytecode. The server runtime still controls the actual requirement: Java 17 for MC 1.19, Java 21 for MC 1.20–1.21.11, and Java 25 for MC 26.1+.

| Minecraft/API | Towny generation | Assessment | Actually tested here |
|---|---:|---|---|
| 1.19.x | 0.100.4+ | Supported target | Build API only |
| 1.20.x | 0.100.4+ | Expected compatible | No |
| 1.21.x | 0.100.4–0.103+ | Expected compatible | No |
| 26.1–26.2 | 0.103+ | Expected compatible | No |

The single JAR targets the Bukkit 1.19 API and Java 17. It uses no NMS, CraftBukkit internals, Minecraft version packages, or modern-only Paper API. Towny currently advertises the whole 1.19–26.2 range, but an actual server matrix remains an integration task; “expected compatible” is deliberately not “tested.”

## Install

1. Install compatible builds of Towny and DiscordSRV and configure DiscordSRV normally.
2. Put `TownyAlerts-1.0.0.jar` in `plugins/` and start the server once.
3. Set `discord.channel-id` in `plugins/TownyAlerts/config.yml` to a numeric Discord text-channel ID.
4. Ensure the DiscordSRV bot can view the channel, send messages, and embed links.
5. Run `/townyalerts test`.

No Discord token belongs in TownyAlerts. Names are escaped and outgoing messages explicitly disable allowed mentions.

## Events and behavior

- `TownEntersBankruptcyEvent`: immediate town-bankruptcy alert.
- `TownRuinedEvent`: immediate ruin alert, including the event's old mayor.
- `NewDayEvent`: one post-cycle summary using Towny's official upkeep totals, bankrupt towns, fallen towns, and fallen nations.

Event data is copied into immutable records. Sends use JDA's asynchronous `queue`; Towny events are never cancelled or modified. If JDA is still starting, an alert retries at most three times through the Bukkit scheduler. Invalid channels, missing permissions, and send failures are logged and discarded without affecting Towny.

## Commands and permission

- `/townyalerts status` — dependency versions, server version, JDA/channel readiness, and listener state.
- `/townyalerts test` — enqueue a test embed; it never triggers Towny's daily cycle.
- `/townyalerts reload` — reload only TownyAlerts' `config.yml`.
- Permission: `townyalerts.admin` (default: operators).

## Building and verification

Run `mvn clean verify`. Unit tests cover summary formatting, empty and multiple result lists, special names, field limits, deduplication, invalid channel IDs, and the not-ready gateway state. Server integration tests are intentionally separate; install the resulting JAR in each matrix server and exercise `/townyalerts status`, `/townyalerts test`, and controlled official Towny events.

Compile APIs: Paper 1.19.4, Towny 0.100.4.0, DiscordSRV 1.30.5 (its public relocated JDA 4 API). All three are Maven `provided` dependencies and are not included in the output JAR.
# townyalerts
