# rpi-slim-image.bb - Minimal image for RPi Zero 2W with Docker and Mender
SUMMARY = "Minimal RPi Zero 2W image with Docker, Mender OTA, WiFi, BT, and Camera"
LICENSE = "MIT"

# Inherit image classes
inherit core-image

# ============================================================================
# Image Features
# ============================================================================

IMAGE_FEATURES += " \
    ssh-server-openssh \
    package-management \
    hwcodecs \
"

# Remove features we don't need
IMAGE_FEATURES:remove = "splash"

# ============================================================================
# Core System Packages
# ============================================================================

CORE_PACKAGES = " \
    busybox \
    base-files \
    base-passwd \
    util-linux \
    systemd \
    systemd-analyze \
    dbus \
    ca-certificates \
    tzdata \
"

# ============================================================================
# Networking Packages
# ============================================================================

NETWORK_PACKAGES = " \
    wpa-supplicant \
    iw \
    wireless-regdb-static \
    dhcpcd \
    openssh-sftp-server \
    iptables \
    iproute2 \
"

# ============================================================================
# Bluetooth Packages
# ============================================================================

BLUETOOTH_PACKAGES = " \
    bluez5 \
    bluez5-obex \
"

# ============================================================================
# Camera Packages (headless - no preview/Qt)
# ============================================================================

CAMERA_PACKAGES = " \
    libcamera \
    libcamera-apps \
    v4l-utils \
"

# ============================================================================
# Docker & Container Packages
# ============================================================================

DOCKER_PACKAGES = " \
    docker-moby \
    docker-compose \
    containerd-opencontainers \
    runc-opencontainers \
"

# ============================================================================
# Mender OTA Packages
# ============================================================================

# mender-full inherit automatically adds mender-client
MENDER_PACKAGES = ""

# ============================================================================
# Utility Packages
# ============================================================================

UTIL_PACKAGES = " \
    less \
    nano \
    htop \
    procps \
    e2fsprogs-resize2fs \
    e2fsprogs-mke2fs \
    dosfstools \
"

# ============================================================================
# Firmware Packages
# ============================================================================

FIRMWARE_PACKAGES = " \
    linux-firmware-rpidistro-bcm43436 \
    linux-firmware-rpidistro-bcm43436s \
    bluez-firmware-rpidistro-bcm43430a1-hcd \
    bluez-firmware-rpidistro-bcm4345c0-hcd \
"

# ============================================================================
# Custom Packages
# ============================================================================

CUSTOM_PACKAGES = " \
    data-partition-init \
"

# ============================================================================
# Install All Packages
# ============================================================================

IMAGE_INSTALL = " \
    packagegroup-core-boot \
    ${CORE_PACKAGES} \
    ${NETWORK_PACKAGES} \
    ${BLUETOOTH_PACKAGES} \
    ${CAMERA_PACKAGES} \
    ${DOCKER_PACKAGES} \
    ${MENDER_PACKAGES} \
    ${UTIL_PACKAGES} \
    ${FIRMWARE_PACKAGES} \
    ${CUSTOM_PACKAGES} \
    kernel-modules \
"

# ============================================================================
# Image Size Control
# ============================================================================

# Let Mender calculate rootfs size automatically based on content
# IMAGE_OVERHEAD_FACTOR defaults to 1.3 for breathing room

# Exclude packages that bloat the image
PACKAGE_EXCLUDE = " \
    kernel-devsrc \
    apt \
    dpkg \
    python3-dev \
    perl \
    man-db \
    man-pages \
"

# ============================================================================
# Rootfs Postprocess Commands
# ============================================================================

ROOTFS_POSTPROCESS_COMMAND += " \
    remove_documentation; \
    set_root_password; \
    configure_sshd; \
"

# Remove documentation to save space
remove_documentation() {
    rm -rf ${IMAGE_ROOTFS}/usr/share/doc
    rm -rf ${IMAGE_ROOTFS}/usr/share/man
    rm -rf ${IMAGE_ROOTFS}/usr/share/info
    rm -rf ${IMAGE_ROOTFS}/usr/share/gtk-doc
    rm -rf ${IMAGE_ROOTFS}/usr/share/locale/*
    # Keep en_US locale
    if [ -d "${IMAGE_ROOTFS}/usr/share/locale/en_US" ]; then
        mkdir -p ${IMAGE_ROOTFS}/tmp/locale
        mv ${IMAGE_ROOTFS}/usr/share/locale/en_US ${IMAGE_ROOTFS}/tmp/locale/
        rm -rf ${IMAGE_ROOTFS}/usr/share/locale/*
        mv ${IMAGE_ROOTFS}/tmp/locale/en_US ${IMAGE_ROOTFS}/usr/share/locale/
        rm -rf ${IMAGE_ROOTFS}/tmp/locale
    fi
}

# Set default root password (change in production!)
set_root_password() {
    # Password: root (change this!)
    sed -i 's|^root:.*|root:$6$rounds=656000$rpi$iqkBhMr6TwlIJhGi3LjJxFZ8JYBhkhjnFvhIqDh0p8o3O9N7qKxG1nNqfX6p3F2c5xQhOaQsI9Q3xNlKqBGp31:18000:0:99999:7:::|' \
        ${IMAGE_ROOTFS}/etc/shadow
}

# Configure SSH for key-based auth (disable password in production)
configure_sshd() {
    if [ -f "${IMAGE_ROOTFS}/etc/ssh/sshd_config" ]; then
        # Allow root login for initial setup (disable in production)
        sed -i 's/^#*PermitRootLogin.*/PermitRootLogin yes/' \
            ${IMAGE_ROOTFS}/etc/ssh/sshd_config
    fi
}

# ============================================================================
# Image Types
# ============================================================================

# Let Mender and meta-mender-raspberrypi control image types
# They will automatically add: mender, mender.bmap, sdimg, sdimg.bmap
