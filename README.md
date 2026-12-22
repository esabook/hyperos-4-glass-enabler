# Glass Enabler

**English** | [Bahasa Indonesia](README.id.md)

Enables **Soft Light Glass** and **Stacked Recents** on HyperOS 4. No PC, no permanent root.

Confirmed on the **POCO X7 Pro**, HyperOS `OS4.0.1.0` (EEA and Indonesia), kernel
`6.6.118-android15-8-g0908354dac1b-ab16143355-4k`.

> [!WARNING]
> Temporary root uses a kernel exploit and can crash the phone. Back up your data, and check
> that your exact device and kernel are in the
> [Shark-en list](https://github.com/kpgc10kai/Shark-en#supported-devices). Use at your own risk.

## Download

| App | APK | Source |
| --- | --- | --- |
| Glass Enabler 1.2 | [Glass-Enabler.apk](https://github.com/esabook/hyperos-4-glass-enabler/releases/download/v1.2/Glass-Enabler.apk) | this repo |
| Shark-en 2.6.5 | [Shark-en_2.6.5.apk](https://github.com/kpgc10kai/Shark-en/releases/download/Shark-en_2.6.5/Shark-en_2.6.5.apk) | [kpgc10kai/Shark-en](https://github.com/kpgc10kai/Shark-en) |
| KernelSU 3.3.2 | [KernelSU_v3.3.2_32767-release.apk](https://github.com/tiann/KernelSU/releases/download/v3.3.2/KernelSU_v3.3.2_32767-release.apk) | [tiann/KernelSU](https://github.com/tiann/KernelSU) |

## Steps

1. Install all three apps and connect the phone to Wi-Fi.
2. Turn on **Developer options → Wireless debugging**.
3. **Shark-en:** tap **Wireless ADB** and pair until it says *Wireless ADB authorized*.
4. **Shark-en:** choose **KernelSU**, then tap **One-click root** once. If it fails, reboot before
   trying again.
5. **KernelSU → Superuser:** allow **Glass Enabler**.
6. **Glass Enabler:** tap **Enable Glass**, then **Reboot**.
7. **Settings → Display & brightness:** turn on **Advanced textures**, then choose
   **Visual style → Soft glass**.
8. **Home screen settings → Arrange items in Recents:** choose **Stack**.
9. Turn off Wireless debugging. **Remove tools** in Glass Enabler uninstalls the apps; the effect stays.

**Pairing says "App was denied access"?** Open Shark-en's App info, turn on
**Allow restricted settings**, and try again. You can also type the code into Shark-en's notification.

## Undo

Repeat steps 1–5, tap **Restore original values**, and reboot. Do this before uninstalling
Glass Enabler, because the backup is stored in the app.

## What it changes

| Property | Value |
| --- | --- |
| `persist.sys.advanced_visual_release` | `4` (HyperOS may raise it to `6`) |
| `persist.sys.background_blur_supported` | `true` |
| `persist.sys.bionic_material_supported` | `true` |
| `persist.sys.computilityV2.devicelevel` | `3` |

The app has no internet permission.

## Build

```sh
./gradlew testDebugUnitTest assembleDebug
```
