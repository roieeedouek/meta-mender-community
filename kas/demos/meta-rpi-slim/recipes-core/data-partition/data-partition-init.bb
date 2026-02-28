# data-partition-init.bb - Initialize /data partition structure and swap
SUMMARY = "Initialize /data partition directories and swap file"
DESCRIPTION = "Creates required directory structure on /data partition and sets up swap"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://data-partition-init.service \
    file://data-partition-init.sh \
"

S = "${WORKDIR}"

inherit systemd

SYSTEMD_SERVICE:${PN} = "data-partition-init.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    # Install systemd service
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/data-partition-init.service ${D}${systemd_system_unitdir}/

    # Install initialization script
    install -d ${D}${sbindir}
    install -m 0755 ${WORKDIR}/data-partition-init.sh ${D}${sbindir}/data-partition-init
}

FILES:${PN} = " \
    ${systemd_system_unitdir}/data-partition-init.service \
    ${sbindir}/data-partition-init \
"

RDEPENDS:${PN} = "bash util-linux-swaponoff"
