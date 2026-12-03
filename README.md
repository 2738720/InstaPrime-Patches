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
<!-- PATCHES_END -->
