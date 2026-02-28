# Vayyar Care Gen3 Board Configuration

## Overview
The Vayyar Care Gen3 is based on Raspberry Pi Zero 2W (64-bit) with custom Vayyar features for healthcare monitoring.

## Base Configuration
Extends: `raspberrypi0-2w-64` from meta-raspberrypi

## Customizations

### 1. Mender OTA Configuration
- **Device Type:** vayyar-care-gen3
- **Server:** https://mender.vayyar.com/
- **Update Method:** A/B rootfs with U-Boot
- **Partition Layout:**
  - Boot: 100MB (FAT32)
  - RootFS A: 3.5GB (ext4)
  - RootFS B: 3.5GB (ext4)
  - Data: ~128MB (ext4)

### 2. U-Boot Fixes for Mender
**Issue:** meta-mender-raspberrypi patches don't apply to U-Boot 2024.01

**Solution:** Custom bbappend in meta-rpi-slim/recipes-bsp/u-boot/
- Removed broken patches:
  - 0001-configs-rpi-enable-mender-requirements.patch
  - 0001-pci-fdt-ignore-checks-for-address-range.patch
  - 0001-fix-disable-bootdelay-keypress-detection-on-Pi5-fami.patch

- Replaced with:
  - **Refreshed patch:** 0002-Integration-of-Mender-boot-code-into-U-Boot.patch (applies cleanly to 2024.01)
  - **Config fragment:** mender-rpi.cfg with:
    - CONFIG_BOOTCOUNT_LIMIT=y (required for Mender rollback)
    - CONFIG_BOOTCOUNT_ENV=y (required for boot counting)
    - CONFIG_ENV_IS_IN_MMC=y (environment in MMC, not FAT)

### 3. WiFi Configuration
- **Pre-configured Network:** SSID="Douek"
- **Auto-connect:** Enabled via wpa_supplicant@wlan0.service
- **Location:** meta-rpi-slim/recipes-connectivity/wpa-supplicant/

### 4. Docker Support
- **Package:** docker-moby (v25.0.3)
- **Compose:** docker-compose (v2.26.0)
- **Requirements:** DISTRO_FEATURES += "virtualization"

### 5. Camera Support
- **Library:** libcamera (v0.4.0)
- **Apps:** libcamera-apps (v1.4.2)
- **Mode:** Headless (no Qt/preview)

### 6. Bluetooth Support
- **Stack:** bluez5 (v5.72)
- **Firmware:** bcm43430a1-hcd, bcm4345c0-hcd

## Build Instructions

### Using BitBake (current method)
```bash
cd /home/roydouek/rpi-yocto/build
source ../layers/poky/oe-init-build-env .

# Update local.conf to use:
# MACHINE = "vayyar-care-gen3"

bitbake rpi-slim-image
```

### Using KAS (meta-mender-community method)
```bash
kas build layers/meta-rpi-slim/kas/vayyar-care-gen3.yml
```

## Files Modified/Added

### Machine Configuration
- `meta-rpi-slim/conf/machine/vayyar-care-gen3.conf`

### U-Boot Fixes
- `meta-rpi-slim/recipes-bsp/u-boot/u-boot_%.bbappend`
- `meta-rpi-slim/recipes-bsp/u-boot/files/mender-rpi.cfg`
- `meta-rpi-slim/recipes-bsp/u-boot/files/0002-Integration-of-Mender-boot-code-into-U-Boot.patch`

### WiFi Configuration
- `meta-rpi-slim/recipes-connectivity/wpa-supplicant/wpa-supplicant_%.bbappend`
- `meta-rpi-slim/recipes-connectivity/wpa-supplicant/files/wpa_supplicant-wlan0.conf`

### Images
- `meta-rpi-slim/recipes-core/images/rpi-slim-image.bb` (full feature set)
- `meta-rpi-slim/recipes-core/images/rpi-mender-reference.bb` (minimal reference)

## Differences from meta-mender-community Reference

| Aspect | meta-mender-community | Vayyar Care Gen3 |
|--------|----------------------|------------------|
| Image | core-image-minimal | rpi-slim-image |
| Packages | ~145 | ~2,217 |
| Docker | No | Yes (v25.0.3) |
| Camera | No | Yes (libcamera) |
| Bluetooth | No | Yes (bluez5) |
| WiFi | Not configured | Pre-configured |
| U-Boot | Broken patches | Fixed with .cfg fragment |
| Boot Counting | Missing | CONFIG_BOOTCOUNT_* enabled |

## Known Issues & Fixes

### Boot Failure: "mender_setup" not defined
**Cause:** Missing CONFIG_BOOTCOUNT_LIMIT and CONFIG_BOOTCOUNT_ENV in U-Boot

**Fix:** Added to mender-rpi.cfg fragment

### U-Boot Patches Don't Apply
**Cause:** meta-mender-raspberrypi patches written for older U-Boot (pre-2024.01)

**Fix:**
1. Removed broken patches via SRC_URI:remove
2. Created refreshed 0002 patch for 2024.01
3. Used Kconfig fragment instead of patching defconfigs

## Testing Checklist

- [ ] U-Boot boots without errors
- [ ] WiFi connects automatically
- [ ] Mender client connects to server
- [ ] Docker daemon starts
- [ ] Camera detection works
- [ ] Bluetooth stack initializes
- [ ] OTA update succeeds
- [ ] Rollback works on failed update

## Future Improvements

1. **Security Hardening:**
   - Remove default root password
   - Enable SSH key-only authentication
   - Configure firewall rules

2. **Monitoring:**
   - Add health monitoring services
   - Enable remote logging

3. **Application Integration:**
   - Deploy Vayyar care application
   - Configure data sync
