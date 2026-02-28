# systemd_%.bbappend - Configure systemd journal to use /data partition
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://data-journal.conf \
    file://data-journal-tmpfiles.conf \
"

do_install:append() {
    # Create journal configuration directory
    install -d ${D}${sysconfdir}/systemd/journald.conf.d
    install -m 0644 ${WORKDIR}/data-journal.conf ${D}${sysconfdir}/systemd/journald.conf.d/data-journal.conf

    # Create tmpfiles.d entry to create symlink
    install -d ${D}${libdir}/tmpfiles.d
    install -m 0644 ${WORKDIR}/data-journal-tmpfiles.conf ${D}${libdir}/tmpfiles.d/data-journal.conf
}

FILES:${PN} += " \
    ${sysconfdir}/systemd/journald.conf.d/data-journal.conf \
    ${libdir}/tmpfiles.d/data-journal.conf \
"
