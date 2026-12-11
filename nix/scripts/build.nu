#!/usr/bin/env nu

def main [] {
  mkdir build/classes

  let sources: list = (glob "src/aigest/**/*.groovy" --no-dir | sort)
  if ($sources | is-empty) {
    error make { msg: "No .groovy source files found under src/aigest" }
  }
  $sources | str join (char nl) | save --force sources.txt

  ^groovyc -d build/classes "@sources.txt"

  if ("src/resources" | path type) == "dir" {
    for entry in (ls src/resources) {
      cp -r $entry.name build/classes/
    }
  }

  cp .version build/classes/.version

  ^jar --create --file build/aigest.jar --main-class aigest.Main -C build/classes .
}
