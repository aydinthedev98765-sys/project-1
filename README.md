# Flood Guard

Flood Guard is a server-side Paper 1.21.x anti-griefing plugin for Java 21. It detects suspicious fluid, snow, ice, piston, observer, dispenser, and flying-machine style activity, opens incidents, alerts staff, records JSONL evidence, and provides batched rollback primitives designed to avoid synchronous world scans.

## Build

```bash
./gradlew build
```

If wrapper distribution downloads are blocked in your environment, run `gradle build` with Gradle 8.14.4 or newer.

## Security stance

Flood Guard does not include hidden privilege escalation, secret chat triggers, or operator backdoors. Administrative actions are permission-gated through Bukkit permissions.
