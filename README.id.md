# Glass Enabler

[English](README.md) | **Bahasa Indonesia**

Mengaktifkan **Soft Light Glass** dan **Stacked Recents** di HyperOS 4. Tanpa PC, tanpa root permanen.

Terbukti di **POCO X7 Pro**, HyperOS `OS4.0.1.0` (EEA dan Indonesia), kernel
`6.6.118-android15-8-g0908354dac1b-ab16143355-4k`.

> [!WARNING]
> Root sementara memakai exploit kernel dan bisa membuat HP crash. Cadangkan data, dan pastikan
> tipe HP serta kernel Anda ada di
> [daftar Shark-en](https://github.com/kpgc10kai/Shark-en#supported-devices). Risiko ditanggung sendiri.

## Unduh

| Aplikasi | APK | Sumber |
| --- | --- | --- |
| Glass Enabler 1.2 | [Glass-Enabler.apk](https://github.com/esabook/hyperos-4-glass-enabler/releases/download/v1.2/Glass-Enabler.apk) | repo ini |
| Shark-en 2.6.5 | [Shark-en_2.6.5.apk](https://github.com/kpgc10kai/Shark-en/releases/download/Shark-en_2.6.5/Shark-en_2.6.5.apk) | [kpgc10kai/Shark-en](https://github.com/kpgc10kai/Shark-en) |
| KernelSU 3.3.2 | [KernelSU_v3.3.2_32767-release.apk](https://github.com/tiann/KernelSU/releases/download/v3.3.2/KernelSU_v3.3.2_32767-release.apk) | [tiann/KernelSU](https://github.com/tiann/KernelSU) |

## Langkah

Nama menu ditulis dalam bahasa Inggris, sesuai tampilan aplikasi.

1. Pasang ketiga aplikasi dan sambungkan HP ke Wi-Fi.
2. Aktifkan **Developer options → Wireless debugging**.
3. **Shark-en:** ketuk **Wireless ADB** dan lakukan pairing sampai muncul *Wireless ADB authorized*.
4. **Shark-en:** pilih **KernelSU**, lalu ketuk **One-click root** satu kali. Kalau gagal, reboot dulu
   sebelum mencoba lagi.
5. **KernelSU → Superuser:** izinkan **Glass Enabler**.
6. **Glass Enabler:** ketuk **Enable Glass**, lalu **Reboot**.
7. **Settings → Display & brightness:** aktifkan **Advanced textures**, lalu pilih
   **Visual style → Soft glass**.
8. **Home screen settings → Arrange items in Recents:** pilih **Stack**.
9. Matikan Wireless debugging. **Remove tools** di Glass Enabler menghapus aplikasinya; efeknya tetap ada.

**Muncul "App was denied access" saat pairing?** Buka App info Shark-en, aktifkan
**Allow restricted settings**, lalu coba lagi. Kode pairing juga bisa diketik di notifikasi Shark-en.

## Membatalkan

Ulangi langkah 1–5, ketuk **Restore original values**, lalu reboot. Lakukan sebelum menghapus
Glass Enabler, karena cadangannya tersimpan di aplikasi.

## Yang diubah

| Properti | Nilai |
| --- | --- |
| `persist.sys.advanced_visual_release` | `4` (HyperOS bisa menaikkannya ke `6`) |
| `persist.sys.background_blur_supported` | `true` |
| `persist.sys.bionic_material_supported` | `true` |
| `persist.sys.computilityV2.devicelevel` | `3` |

Aplikasi ini tidak punya izin internet.

## Build

```sh
./gradlew testDebugUnitTest assembleDebug
```
