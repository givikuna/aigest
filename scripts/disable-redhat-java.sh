#!/usr/bin/env bash

for d in ~/.vscode/extensions/redhat.java-*/jre; do
  [ -d "$d" ] && mv "$d" "${d}.disabled"
done

rm -rf ~/.java-caller
