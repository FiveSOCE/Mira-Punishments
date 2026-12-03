# ValkyriaPunishments

ValkyriaPunishments provides persistent moderation cases for bans, mutes, warnings, kicks and staff notes. Punishments retain case history and support temporary durations, revocation, lookup by case ID, and MiraCore auditing and lifecycle events.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraPunishments_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-Punishments/releases/download/dev-1.18.2/MiraPunishments_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaPunishments_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria-Punishments/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaPunishments_1.21.11-26.3.jar) |

**Build status:** Modern build passed ([CI run 46871141804](https://github.com/FiveSOCE/Valkyria-Punishments/actions/runs/46871141804)), source `224dc57ab8896137df5a3f722822544457366955`. Published JAR SHA-256: `bf21e0e5f07ee1e090ee6005f7c96383f96783081d27b050dd2a6ceecf232470`. In-game testing remains outstanding.

[Legacy source](https://github.com/FiveSOCE/Valkyria-Punishments/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-Punishments) · [All releases](https://github.com/FiveSOCE/Valkyria-Punishments/releases)

## Dependencies and installation

**Version compatibility:** Paper **1.18.2** uses Java **17** and the legacy release. The modern line targets **Paper 1.21.11–26.3** with Java 21 as its baseline; the actual modern server may require Java 25. Use only a verified build for your server.

**Safe upgrade:** Never install both builds simultaneously. Back up plugin data before replacing the JAR.

- **Required:** The matching Paper and Java runtime plus **MiraCore**. The plugin descriptor declares MiraCore as a hard dependency.
- **Optional integrations:** MiraStaff and MiraReports.
- **Installation:** Use a MiraCore build compatible with your server. Back up `plugins/MiraPunishments/`, remove old plugin JARs and restart with only the matching version installed.

## Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `mirapunishments.staff` | OP | Inspect cases, view history, add notes and reload. |
| `mirapunishments.warn` | OP | Warn players. |
| `mirapunishments.mute` | OP | Mute and unmute players. |
| `mirapunishments.ban` | OP | Ban and unban players. |
| `mirapunishments.kick` | OP | Kick players with case recording. |

## How ValkyriaPunishments Works

Staff actions are stored as persistent punishment cases rather than disposable command results. Bans and mutes can be temporary using durations such as `30m`, `12h`, `7d` or `2w`, or permanent with `perm`. Warnings, kicks and staff notes are also written into the player's moderation history. Revoking a ban or mute preserves the historical record.

Every case has a stable short case ID. `/punish case <id>` can inspect the target, type, issuing staff member, reason, created/expiry time and active/revoked/expired state directly. History output also includes case IDs so staff can jump from a player's timeline into a specific record.

v0.1.1 registers the public punishment service through MiraCore, records issue/revoke/admin actions in the global Core audit trail and emits typed `PunishmentIssuedEvent` and `PunishmentRevokedEvent` lifecycle events. This lets MiraStaff, MiraReports and future moderation tooling react without reading `punishments.yml` directly.

Active bans are enforced when a player joins and active mutes are enforced on Paper chat events. `mirakick` records a KICK case before removing an online player.

## Commands

| Command | Permission | What it does |
| --- | --- | --- |
| `/miraban <player> <duration|perm> <reason>` | `mirapunishments.ban` | Issues a temporary/permanent ban case. |
| `/miraunban <player>` | `mirapunishments.ban` | Revokes active ValkyriaPunishments bans while retaining history. |
| `/mute <player> <duration|perm> <reason>` | `mirapunishments.mute` | Issues a temporary/permanent mute case. |
| `/unmute <player>` | `mirapunishments.mute` | Revokes active mutes while retaining history. |
| `/warn <player> <reason>` | `mirapunishments.warn` | Issues a warning case. |
| `/mirakick <player> <reason>` | `mirapunishments.kick` | Records a kick case and kicks an online target. |
| `/history <player> [page]` | `mirapunishments.staff` | Views paginated case history with IDs and state. |
| `/punish case <id>` | `mirapunishments.staff` | Inspects one punishment case directly. |
| `/punish note <player> <note>` | `mirapunishments.staff` | Adds a persistent staff-note case. |
| `/punish history <player> [page]` | `mirapunishments.staff` | Alternate history entry point. |
| `/punish reload` | `mirapunishments.staff` | Reloads punishment records from disk. |

## API / Integration

`PunishmentApi` is available through Bukkit ServicesManager and MiraCore. It exposes:

- active ban/mute checks
- active punishment lookup by type
- case lookup by ID
- complete player history
- recent server-wide cases

Typed Bukkit lifecycle events:

- `PunishmentIssuedEvent`
- `PunishmentRevokedEvent`

## Persistence

Punishment records are stored in `plugins/MiraPunishments/punishments.yml`. Expiry uses absolute timestamps, so temporary punishments remain correct across restarts.

## Migration compatibility

Legacy moderation API and events, case records, expiry timestamps and permission nodes remain intact. `/valkyriaban`, `/valkyriaunban` and `/valkyriakick` retain their former aliases. Back up both data directories before migration. Existing files are copied without overwriting destination files. If the initial destination punishment database conflicts with the legacy database, startup stops rather than silently discarding cases. Do not install both JARs. Verify ban and mute enforcement on staging before reopening the server.
