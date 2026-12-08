# Keybind Profile Manager

A client-side Fabric mod project targeting Minecraft 1.21.1 and Java 21.

## Build

Run `gradle build` with Java 21. GitHub Actions runs the same build on pushes to `main` and on manual dispatch, then uploads the JAR as a workflow artifact.

## Current status

This commit establishes the Fabric project and CI build pipeline. The profile editor and custom multi-key input engine are not implemented yet; the current screens are only scaffolding. Do not treat this build as the finished mod.
