#!/bin/sh
# Wakes the TV over adb. A TV in standby drops in and out, so this keeps trying.
# Usage: sh tvon.sh TV_IP
[ -n "$1" ] || { echo "Usage: sh tvon.sh TV_IP"; exit 2; }
TV=$1:5555
for i in 1 2 3 4 5 6 7 8 9 10 11 12; do
  echo "try $i"
  timeout 10 adb disconnect
  timeout 15 adb connect "$TV"
  if timeout 10 adb -s "$TV" shell input keyevent 224; then
    echo "TV ON"; exit 0
  fi
  adb kill-server
  sleep 3
done
echo "TV did not answer"
exit 1
