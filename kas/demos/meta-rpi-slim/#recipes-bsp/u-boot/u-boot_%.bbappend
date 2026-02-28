FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Add Mender environment for Raspberry Pi
SRC_URI:append:rpi = " file://rpi-mender.env"

# Append Mender environment to the Raspberry Pi board env file
do_configure:append:rpi() {
    if [ -f "${S}/board/raspberrypi/rpi/rpi.env" ]; then
        cat ${WORKDIR}/rpi-mender.env >> ${S}/board/raspberrypi/rpi/rpi.env
    fi
}
