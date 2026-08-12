# TownyAlerts

**Created by DynaDev** — current pre-release version: **1.0.0-beta.3**

![TownyAlerts Banner](https://dynacraft.cl/assets/images/townyalerts-banner.png)

TownyAlerts observes official Towny events and publishes administrative embeds through the bot and JDA instance already owned by DiscordSRV. It never changes Towny state, taxes, upkeep, balances, towns, nations, or residents. It has no webhook, bot token, telemetry, external metrics, or update checker.

## Requirements and compatibility

- Paper or Purpur. Modern Towny 0.102+ does not support CraftBukkit/Spigot.
- Towny 0.100.4.0 or newer.
- DiscordSRV 1.30.5 or a binary-compatible build exposing its relocated JDA 4 API.
- TownyAlerts bytecode requires Java 17. Server requirements remain Java 17 for MC 1.19, Java 21 for MC 1.20–1.21.11, and Java 25 for MC 26.1+.

| Minecraft | Assessment | Server-tested in this repository |
|---|---|---|
| 1.19.x | Compile baseline; expected compatible | No — pending runtime test |
| 1.20.x | Expected compatible | No |
| 1.21.x | Expected compatible | No |
| 26.1–26.2 | Expected compatible with Towny 0.103.2.0 | No — pending runtime test |
| CraftBukkit/Spigot with Towny 0.102+ | Unsupported by Towny | No |
| Folia | Not currently advertised as supported | No |

The single JAR targets Paper API 1.19.4 and Java 17 and uses no NMS, CraftBukkit internals, reflection, or modern-only Paper API. It is designed for Towny's current 1.19.x–26.2.x support range, but “expected compatible” is not presented as “tested.” TownyAlerts currently uses Bukkit's traditional scheduler for its delayed startup check, so Folia is not advertised until a real Folia audit and runtime test are completed; `folia-supported` is deliberately not declared.

The public signatures used by TownyAlerts were inspected directly in the official Towny 0.103.2.0 release JAR: `NewDayEvent`, `TownEntersBankruptcyEvent`, `TownRuinedEvent`, `TimeMgmt.townyTime()`, and `TownySettings.getDayInterval()` remain available and compatible with the 0.100.4.0 compile baseline.

## Installation

1. Install and configure compatible Towny and DiscordSRV builds.
2. Put `townyalerts-1.0.0-beta.3.jar` in `plugins/` and start the server.
3. Set `discord.channel-id` in `plugins/TownyAlerts/config.yml`.
4. Give the DiscordSRV bot permission to view the channel, send messages, and embed links.
5. Run `/townyalerts test`.

An optional event-specific channel inherits the default when empty:

```yaml
discord:
  channel-id: "DEFAULT_CHANNEL_ID"
  channels:
    new-day: ""
    bankruptcy: ""
    ruin: ""
```

Names are treated as untrusted display data, escaped, and sent with allowed mentions disabled.

## Languages

TownyAlerts includes `en-us.yml` (American English) and `es-cl.yml` (neutral Latin American Spanish). Configure a language with `language: "en"`. Identifiers are case-insensitive, `_` is normalized to `-`, and the built-in generic mappings are `en -> en-us` and `es -> es-cl`.

Valid examples include `en`, `en-us`, `EN-US`, `en_US`, `es`, `es-cl`, `ES-CL`, `fr`, and `fr-ca`. Exact files win; a compound locale can fall back to its base file, and unavailable or invalid identifiers fall back to `en-us`.

On first start the built-in packs are copied without overwriting existing files:

```text
plugins/TownyAlerts/languages/en-us.yml
plugins/TownyAlerts/languages/es-cl.yml
```

Add community packs such as `fr.yml`, `fr-ca.yml`, `es-mx.yml`, or `en-uk.yml` to that directory. Missing keys are filled individually from `en-us.yml`, so partial packs remain usable. A minimal custom pack can start with:

```yaml
new-day:
  title: "Towny daily collection"
bankruptcy:
  title: "Town entered bankruptcy"
footer: "TownyAlerts • DynaDev"
```

Language files are inert YAML data: no includes, commands, scripts, expressions, or paths outside the language directory are supported. `/townyalerts reload` rediscovers the directory and reloads both the selected pack and English fallback. The beta.1 `messages.yml` is deprecated in beta.2 and is no longer read; an existing user file is deliberately not deleted.

## Observed events

- `TownEntersBankruptcyEvent`: immediate bankruptcy alert.
- `TownRuinedEvent`: immediate ruin alert using the event's former-mayor value.
- `NewDayEvent`: one post-cycle summary using Towny's official upkeep totals and result lists.

Snapshots are immutable. Discord sends use JDA `queue`, never `complete`. JDA startup retries are bounded to three scheduler attempts. Events are never cancelled or modified.

## Optional history storage

The default is `storage.type: memory`. It opens no database, creates no files, and keeps existing alert behavior. `sqlite`, `mariadb`, and `mysql` enable asynchronous history for `NEW_DAY`, `TOWN_BANKRUPTCY`, and `TOWN_RUINED`. A single bounded worker prevents database I/O from blocking Towny, Bukkit's main thread, or DiscordSRV.

SQLite resolves its file strictly beneath `plugins/TownyAlerts/`; absolute paths and traversal are rejected. Remote storage connects only to an administrator-created database and never executes `CREATE DATABASE`, `CREATE USER`, or `GRANT`. With `auto-create-tables: true`, it creates only `townyalerts_schema` and `townyalerts_events`. Schema version 1 uses portable `TEXT` payloads and a unique `(server_id, event_key)` constraint.

For remote storage, prefer an environment variable:

```yaml
storage:
  type: mariadb
  server-id: "survival-1"
  remote:
    host: "127.0.0.1"
    port: 3306
    database: "townyalerts"
    username: "townyalerts_user"
    password: ""
    password-env: "TOWNYALERTS_DB_PASSWORD"
    ssl: false
```

`password-env` takes priority. If it is configured but absent, storage enters an error condition while Discord alerts remain active. Passwords are never shown in status, logs, README examples, or Discord. Use a restricted database account allowed to connect and, if schema creation is enabled, create/alter TownyAlerts' own tables only.

`storage.server-id` is required to distinguish servers sharing one database. It accepts 1–64 letters, digits, dots, underscores, and hyphens. `retention-days: 0` retains history indefinitely.

## Missed New Day notice

After a seven-second startup delay, TownyAlerts can perform one recovery check for an expected Towny New Day within the configured window (12 hours by default). It never invokes Towny's New Day, runs commands, collects taxes, or changes balances.

The primary timing source is Towny's public `TimeMgmt.townyTime()` API together with `TownySettings.getDayInterval()`. These identify only that the previous scheduled boundary has passed; they do not prove that Towny's task ran. Schedule-only detection therefore emits `SCHEDULE_PASSED` wording that explicitly says the result could not be independently confirmed. TownyAlerts also checks its own storage for a normal `NEW_DAY` or prior `MISSED_NEW_DAY_NOTICE` for the same `server-id` and cycle.

When enabled, the final optional evidence source is only `logs/latest.log`. The parser recognizes Towny's exact technical completion marker `Towny DailyTimerTask took <N>ms to process.` for the expected cycle. Only that concrete evidence can promote the startup notice to `CONFIRMED_MISSED_NEW_DAY`; schedule calculation alone cannot. It reads at most the final 2 MiB and 20,000 lines. `latest.log` can recover only evidence still present in the current log: compressed, rotated, and historical logs are not inspected. Regardless of evidence, detailed totals and affected towns are never reconstructed or invented when the official event snapshot was missed.

The normal `NewDayEvent` has priority. A shared cycle coordinator checks before and after the asynchronous storage claim, preventing a pending inferred notice from accompanying a real event. Persistent storage uses a cycle-derived unique key; MEMORY retains this protection only for the current process, so another restart inside the same window can repeat a notice without creating any hidden file.

## Commands

All commands require `townyalerts.admin` (default: operators).

- `/townyalerts status` — dependencies, JDA/channel, listeners, storage type/state, server ID, and safe target.
- `/townyalerts test` — queues a Discord test embed without invoking Towny.
- `/townyalerts reload` — reloads `config.yml`, language packs, routing, and safely swaps storage when configuration changes.
- `/townyalerts storage status` — storage state and non-secret target.
- `/townyalerts storage test` — asynchronous, read-only `SELECT 1` connectivity check.

Storage and Discord failures are isolated from each other and from Towny. Storage reload retains the prior working service if the replacement cannot initialize. Shutdown waits up to five seconds for queued storage work.

The startup banner can be disabled with `console.startup-banner: false`. It is emitted once during successful enable and never during reload.

## Build and verification

Run `mvn clean verify`. Paper, Towny, DiscordSRV, and JDA remain `provided` and are not bundled. SQLite JDBC 3.53.2.1 and MariaDB Connector/J 3.5.10 are included so optional storage works without installing drivers. Maven Shade preserves `META-INF/services`; it does not minimize or relocate either driver.

Fast unit tests and SQLite integration tests run under Maven. Actual Minecraft server-matrix tests are pending for this beta and remain mandatory before `1.0.0` stable. No deployment, push, tag, or release is performed by the build.

### Pending runtime smoke matrix

Run each matrix on an isolated local server, never production:

1. Old edge: a compatible Paper 1.19.x build, Java 17, matching Towny, DiscordSRV 1.30.5, and this JAR.
2. Modern edge: Paper 26.2.x, the Java version required by that Paper build, Towny 0.103.2.0, DiscordSRV 1.30.5, and this JAR.
3. Accept the EULA, configure DiscordSRV with a test bot/channel, start the server, and retain the console log.
4. Confirm the banner and successful Towny/DiscordSRV hooks; run `townyalerts status`, `townyalerts test`, and `townyalerts reload` from the console.
5. Start once with `storage.type: memory` and verify no database is created. Repeat with `storage.type: sqlite`, run `townyalerts storage test`, and verify the database beneath `plugins/TownyAlerts/`.
6. Stop with `stop` and verify a clean TownyAlerts shutdown without scheduler, Discord, or storage exceptions.

Record exact server build numbers and sanitized logs. Both matrices are currently **not tested / pending runtime test**.

## Third-party libraries

The distributable JAR contains SQLite JDBC and MariaDB Connector/J. Versions, licenses, upstream sources, original license texts, and rebuilding notes are recorded in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). This documentation is provided for attribution and is not legal advice.
