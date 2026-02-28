# rpi-mender-reference.bb - Pure meta-mender-community reference image
# This is identical to what meta-mender-community uses for testing
# Based on: kas/raspberrypi0-wifi.yml -> core-image-minimal

require recipes-core/images/core-image-minimal.bb

SUMMARY = "Minimal Raspberry Pi image with Mender (reference)"
LICENSE = "MIT"

# Pure meta-mender-community setup:
# - mender-full inherit (from local.conf)
# - RPI_USE_U_BOOT = "1" (from local.conf)
# - kernel-image kernel-devicetree (from local.conf)
# - IMAGE_FSTYPES:remove = " rpi-sdimg" (from local.conf)

# Add WiFi firmware for connectivity (wpa-supplicant configured via bbappend)
IMAGE_INSTALL:append = " \
    wpa-supplicant \
    iw \
    wireless-regdb-static \
    linux-firmware-rpidistro-bcm43436 \
    linux-firmware-rpidistro-bcm43436s \
"
