#!/bin/bash
# usage: prep.sh <new-dir-name> <slimetinker-jar> <port>   (refuses to touch an existing dir)
set -e
S="${AUDIT_SCRATCH:?set AUDIT_SCRATCH to a scratch directory for server copies}"
R="${AUDIT_ROOT:?set AUDIT_ROOT to the folder that contains server-test}"
A="$S/$1"
[ -n "$1" ] || exit 1
[ -e "$A" ] && { echo "exists: $A"; exit 1; }
cp -r "$R/server-test" "$A"
rm -f "$A/world/session.lock"
cp "$2" "$A/plugins/SlimeTinker-1.0.0-UNOFFICIAL.jar"
cp "$S/harness/STAudit.jar" "$A/plugins/"
sed -i "s/^server-port=.*/server-port=$3/; s/^query.port=.*/query.port=$(( $3 - 1 ))/; s/^online-mode=.*/online-mode=false/; s/^server-ip=.*/server-ip=127.0.0.1/" "$A/server.properties"
sed -i 's/^enabled: true/enabled: false/' "$A/plugins/bStats/config.yml"
sed -i '0,/^  auto-update: true/s//  auto-update: false/; s/^  metrics-service: true/  metrics-service: false/; s/^  analytics: true/  analytics: false/' "$A/plugins/Slimefun/config.yml"
sed -i '/^bug-reports:/,/^[a-z]/ s/^  enabled: true/  enabled: false/; /^metrics:/,/^[a-z]/ s/^  auto-update: true/  auto-update: false/' "$A/plugins/Slimefun/config.yml"
md5sum "$A/plugins/SlimeTinker-1.0.0-UNOFFICIAL.jar"
