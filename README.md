# MewMixAuth — Forge 1.20.1

A Forge 1.20.1 (47.2.0) server + client mod that gates the exact username `mewmix15` behind an in-game login screen.

## Requirements
- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17
- Gradle (the ForgeGradle plugin is downloaded automatically)

## Build
1. Extract this project.
2. Open a terminal in this folder.
3. Run `gradlew build` (Windows: `gradlew.bat build`; if the wrapper is not included, install Gradle 8.x and run `gradle build`).
4. The mod jar will be in `build/libs/`.

## Install
Install the resulting `MewMixAuth-1.0.0.jar` in the `mods` folder on BOTH the server and the client that logs in as `mewmix15`. This version opens a custom client screen, so the client needs the mod too.

## Set the password
1. Start the server once so it creates `config/mewmixa-auth.properties`.
2. From the server console, run:
   `mewmixauth setpassword choose-a-long-unique-password`
3. Do not share the password or the generated config file.

The password is stored using PBKDF2-HMAC-SHA256 with a random salt and 210,000 iterations. The server console command requires permission level 4 (console or an operator with permission).

## Current behavior
- A custom non-closable login screen opens for `mewmix15`.
- The player is held in place and cannot interact, break/place blocks, attack, drop items, or chat before login.
- Five failed attempts are allowed; the sixth disconnects the player.
- Authentication resets on disconnect.

## Important security notes
This is an extra in-game password gate, not a replacement for online-mode authentication. In `online-mode=false`, anyone can still claim the name `mewmix15` at connection time and will be shown the password screen. Use a long, unique password, keep the server private where possible, and understand that a client-side screen alone cannot prove the real-world identity of the person connecting. The server-side checks are authoritative for gameplay access.

This is a starter implementation. Test it on a copy of your server before using it live.
