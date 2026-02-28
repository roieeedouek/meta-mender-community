#!/bin/bash
# data-partition-init.sh - Initialize /data partition structure
# This script runs on first boot and ensures all required directories exist

set -e

DATA_DIR="/data"
SWAP_SIZE_MB=512
SWAP_FILE="${DATA_DIR}/swap/swapfile"

log() {
    echo "[data-partition-init] $1"
    logger -t data-partition-init "$1"
}

# Ensure /data is mounted
if ! mountpoint -q "${DATA_DIR}"; then
    log "ERROR: /data is not mounted"
    exit 1
fi

log "Initializing /data partition structure..."

# Create directory structure
mkdir -p "${DATA_DIR}/docker"
mkdir -p "${DATA_DIR}/containerd"
mkdir -p "${DATA_DIR}/journal"
mkdir -p "${DATA_DIR}/swap"
mkdir -p "${DATA_DIR}/mender"
mkdir -p "${DATA_DIR}/config"

# Set proper permissions
chmod 711 "${DATA_DIR}/docker"
chmod 711 "${DATA_DIR}/containerd"
chmod 755 "${DATA_DIR}/journal"
chmod 700 "${DATA_DIR}/swap"
chmod 755 "${DATA_DIR}/mender"
chmod 755 "${DATA_DIR}/config"

log "Directory structure created"

# Create swap file if it doesn't exist
if [ ! -f "${SWAP_FILE}" ]; then
    log "Creating ${SWAP_SIZE_MB}MB swap file..."

    # Allocate swap file
    dd if=/dev/zero of="${SWAP_FILE}" bs=1M count=${SWAP_SIZE_MB} status=none
    chmod 600 "${SWAP_FILE}"

    # Format as swap
    mkswap "${SWAP_FILE}" > /dev/null

    log "Swap file created: ${SWAP_FILE}"
fi

# Enable swap if not already enabled
if ! swapon --show | grep -q "${SWAP_FILE}"; then
    log "Enabling swap..."
    swapon "${SWAP_FILE}"
    log "Swap enabled"
else
    log "Swap already enabled"
fi

log "Data partition initialization complete"
