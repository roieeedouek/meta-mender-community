# base-files_%.bbappend - Configure fstab for /data partition
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Add /data mount point to fstab
do_install:append() {
    # Create /data mount point
    install -d ${D}/data

    # Add /data partition mount to fstab
    # Mount before local-fs.target to ensure it's available for Docker
    echo "" >> ${D}${sysconfdir}/fstab
    echo "# Data partition for persistent storage" >> ${D}${sysconfdir}/fstab
    echo "/dev/mmcblk0p4  /data  ext4  defaults,noatime,nodiratime  0  2" >> ${D}${sysconfdir}/fstab

    # Create symlink targets on /data (actual directories created at runtime)
    # /data/docker - Docker root
    # /data/containerd - Containerd state
    # /data/journal - systemd journal
    # /data/swap - Swap file
}

# Package the /data mount point
FILES:${PN} += "/data"
