# InstaPrime Patches

Morphe patch bundle for InstaPrime. Local Premium that survives updates, forced-update bypass,
signature spoof, and fingerprint-based resolution that keeps working across InstaPrime releases.
Cloned and uncloned builds.

[![Add to Morphe](https://img.shields.io/badge/ADD%20TO-MORPHE-7C3AED?style=for-the-badge&logo=android&logoColor=white)](https://morphe.software/add-source?github=2738720/InstaPrime-Patches)

## Install

Open the link above on a device with Morphe Manager installed, or add
`https://github.com/2738720/InstaPrime-Patches` under **Patch Sources**.

## Patches

| Patch | What it does |
| --- | --- |
| Enable Premium | Local unlimited Premium state; `unlock_expiry` always resolves far in the future |
| Disable update check | No update dialog, no forced update |
| Signature spoof | Lets a re-signed clone pass InstaPrime's own checks |
| Disable analytics | Blocks the tracking SDK |
| Hide promo rows | Removes promo banners from settings |
| InstaPrime v8 Full Mod | Prebuilt v8 core — version-pinned, off by default |

## Compatibility

- `com.instaprime.android` and its clone variants
- No version pinning: methods resolve by signature, so new InstaPrime builds usually just work
- arm64-v8a

Premium is a client-side flag. Anything InstaPrime's server validates stays locked.

## Build

JDK 21, Android SDK, and a `read:packages` token in `~/.gradle/gradle.properties` as `gpr.user` / `gpr.key`.

    ./gradlew buildAndroid

Output: `patches/build/libs/patches-*.mpp`

## License

GPLv3. Forked from [Wagg13Patch_Morphe](https://github.com/WaggBR/Wagg13Patch_Morphe) by WaggBR — see NOTICE.
Built on [Morphe](https://morphe.software/).
## Patches

<!-- PATCHES_START -->
> **[v1.0.0-dev.1](https://github.com/2738720/InstaPrime-Patches/releases/tag/v1.0.0-dev.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;29 patches total
<details>
<summary>📦 InstaPrime&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 451.0.0.53.80 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable analytics](#disable-analytics) | Stops the bundled tracking SDKs from recording events. |  |
| [Disable update check](#disable-update-check) | Turns off the update check so no update dialog or forced update is shown. |  |
| [Enable Premium](#enable-premium) | Enables an unlimited local Premium subscription and removes the forced update. |  |
| [Force dark mode](#force-dark-mode) | Always reports dark mode as enabled, whatever the stored setting says. |  |
| [InstaPrime v8 full mod (beta 2)](#instaprime-v8-full-mod-beta-2) | Applies the prebuilt InstaPrime V8 core and customizes the in-app texts. |  |
| [Save downloads to gallery](#save-downloads-to-gallery) | Points the default download path at DCIM so saved media shows up in the gallery immediately. |  |
| [Spoof signature](#spoof-signature) | Makes InstaPrime's own signature and licence checks pass on a re-signed build. |  |
| [Unlock View Blocked Profile](#unlock-view-blocked-profile) | Best effort. Forces local access flags so the blocked-profile viewer opens without the server check. |  |

</details>

<details>
<summary>📦 InstaPrime&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable analytics](#disable-analytics) | Stops the bundled tracking SDKs from recording events. |  |
| [Disable update check](#disable-update-check) | Turns off the update check so no update dialog or forced update is shown. |  |
| [Enable Premium](#enable-premium) | Enables an unlimited local Premium subscription and removes the forced update. |  |
| [Force dark mode](#force-dark-mode) | Always reports dark mode as enabled, whatever the stored setting says. |  |
| [Save downloads to gallery](#save-downloads-to-gallery) | Points the default download path at DCIM so saved media shows up in the gallery immediately. |  |
| [Spoof signature](#spoof-signature) | Makes InstaPrime's own signature and licence checks pass on a re-signed build. |  |
| [Unlock View Blocked Profile](#unlock-view-blocked-profile) | Best effort. Forces local access flags so the blocked-profile viewer opens without the server check. |  |

</details>

<details>
<summary>📦 InstaPrime&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable analytics](#disable-analytics) | Stops the bundled tracking SDKs from recording events. |  |
| [Disable update check](#disable-update-check) | Turns off the update check so no update dialog or forced update is shown. |  |
| [Enable Premium](#enable-premium) | Enables an unlimited local Premium subscription and removes the forced update. |  |
| [Force dark mode](#force-dark-mode) | Always reports dark mode as enabled, whatever the stored setting says. |  |
| [Save downloads to gallery](#save-downloads-to-gallery) | Points the default download path at DCIM so saved media shows up in the gallery immediately. |  |
| [Spoof signature](#spoof-signature) | Makes InstaPrime's own signature and licence checks pass on a re-signed build. |  |
| [Unlock View Blocked Profile](#unlock-view-blocked-profile) | Best effort. Forces local access flags so the blocked-profile viewer opens without the server check. |  |

</details>

<details>
<summary>📦 InstaPrime&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable analytics](#disable-analytics) | Stops the bundled tracking SDKs from recording events. |  |
| [Disable update check](#disable-update-check) | Turns off the update check so no update dialog or forced update is shown. |  |
| [Enable Premium](#enable-premium) | Enables an unlimited local Premium subscription and removes the forced update. |  |
| [Force dark mode](#force-dark-mode) | Always reports dark mode as enabled, whatever the stored setting says. |  |
| [Save downloads to gallery](#save-downloads-to-gallery) | Points the default download path at DCIM so saved media shows up in the gallery immediately. |  |
| [Spoof signature](#spoof-signature) | Makes InstaPrime's own signature and licence checks pass on a re-signed build. |  |
| [Unlock View Blocked Profile](#unlock-view-blocked-profile) | Best effort. Forces local access flags so the blocked-profile viewer opens without the server check. |  |

</details>

<!-- PATCHES_END -->
