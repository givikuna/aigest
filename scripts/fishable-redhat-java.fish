#!/usr/bin/env fish

for d in ~/.vscode/extensions/redhat.java-*/jre
    if test -d "$d"
        mv "$d" "$d.disabled"
    end
end
