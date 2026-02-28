# docker-moby_%.bbappend - Configure Docker to use /data partition
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://daemon.json \
    file://docker-data-partition.conf \
"

do_install:append() {
    # Install Docker daemon configuration
    install -d ${D}${sysconfdir}/docker
    install -m 0644 ${WORKDIR}/daemon.json ${D}${sysconfdir}/docker/daemon.json

    # Create docker service override to depend on data partition
    install -d ${D}${systemd_system_unitdir}/docker.service.d
    install -m 0644 ${WORKDIR}/docker-data-partition.conf ${D}${systemd_system_unitdir}/docker.service.d/data-partition.conf
}

FILES:${PN} += " \
    ${sysconfdir}/docker/daemon.json \
    ${systemd_system_unitdir}/docker.service.d/data-partition.conf \
"

RDEPENDS:${PN} += "data-partition-init"
