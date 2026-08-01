# Flood Guard

Flood Guard is a server-side Paper 1.21.x anti-griefing plugin for Java 21. It detects suspicious fluid, snow, ice, piston, observer, dispenser, and flying-machine style activity, opens incidents, alerts staff, records JSONL evidence, exposes Bukkit events/API services, and provides batched rollback primitives designed to avoid synchronous world scans.

## Build

```bash
./gradlew build
```

This repository includes compile-time Bukkit/Paper stubs for offline CI. Production servers provide the real Paper API at runtime; the final plugin jar excludes the stub packages.

## Features

- Modular detector registry for built-in and third-party detectors.
- Per-chunk rolling burst counters for fluid and machine activity.
- Configurable confirmation confidence, containment toggles, and rollback batch sizes.
- Staff command surface with tab completion and permission checks.
- Public API service and custom Bukkit events for integrations.

## Security stance

Flood Guard does not include hidden privilege escalation, secret chat triggers, or operator backdoors. Administrative actions are permission-gated through Bukkit permissions.
