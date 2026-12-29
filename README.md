# Riftborn 1.7.0 — Paper plugin source

This directory contains the gameplay plugin only. Weapon models, textures,
item-model definitions, Rift icons and other visual modules are intentionally
excluded and supplied by the separate `Riftborn-Resource-Pack-v1.7.0.zip`.

## Build

Requires Java 21 and Maven. Run `mvn package` from this directory. The plugin
JAR is created in `target/`.

## Responsibilities

The plugin handles weapon identity, item-model assignment, abilities, combat,
damage, cooldowns, recipes and server-side logic. It does not package visual
assets. Players need the matching resource pack to see custom weapon models.
