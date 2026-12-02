#!/bin/sh
set -eu

if [ "${SPRING_PROFILES_ACTIVE:-}" = "oracle" ]; then
    WALLET_DIR="/tmp/oracle-wallet"
    WALLET_FILE="/etc/secrets/oracle-wallet.b64"

    if [ ! -f "$WALLET_FILE" ]; then
        echo "ERRO: Wallet Oracle nao configurada."
        exit 1
    fi

    mkdir -p "$WALLET_DIR"
    chmod 700 "$WALLET_DIR"

    base64 -d "$WALLET_FILE" > /tmp/oracle-wallet.zip
    unzip -q /tmp/oracle-wallet.zip -d "$WALLET_DIR"
    rm /tmp/oracle-wallet.zip

    export TNS_ADMIN="$WALLET_DIR"
fi

exec java -jar /app/app.jar