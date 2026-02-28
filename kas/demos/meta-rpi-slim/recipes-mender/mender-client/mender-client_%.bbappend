# mender-client_%.bbappend - Configure Mender client for self-hosted server
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://mender.conf \
    file://mender-data-partition.conf \
"

# Device type is set in local.conf via MENDER_DEVICE_TYPE
# Server URL is set in local.conf via MENDER_SERVER_URL

do_install:append() {
    # Create mender configuration directory
    install -d ${D}${sysconfdir}/mender

    # Install and configure mender.conf
    install -m 0644 ${WORKDIR}/mender.conf ${D}${sysconfdir}/mender/mender.conf
    sed -i 's|@MENDER_SERVER_URL@|${MENDER_SERVER_URL}|g' ${D}${sysconfdir}/mender/mender.conf

    # Create device_type file
    echo "device_type=${MENDER_DEVICE_TYPE}" > ${D}${sysconfdir}/mender/device_type

    # Ensure mender scripts directory exists
    install -d ${D}${sysconfdir}/mender/scripts

    # Create mender service override to depend on data partition
    install -d ${D}${systemd_system_unitdir}/mender-client.service.d
    install -m 0644 ${WORKDIR}/mender-data-partition.conf ${D}${systemd_system_unitdir}/mender-client.service.d/data-partition.conf
}

FILES:${PN} += " \
    ${sysconfdir}/mender/mender.conf \
    ${sysconfdir}/mender/device_type \
    ${systemd_system_unitdir}/mender-client.service.d/data-partition.conf \
"

RDEPENDS:${PN} += "data-partition-init"
