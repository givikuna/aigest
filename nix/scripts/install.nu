#!/usr/bin/env nu

def main [
  --out: path
  --java: path
  --groovy-lib: path
  --git-bin: path
  --runtime-shell: path
] {
  let out_dir: any = if $out != null { $out } else { $env.out }
  let share_dir: oneof<string, list<string>> = ($out_dir | path join "share" "aigest")
  let bin_dir: oneof<string, list<string>> = ($out_dir | path join "bin")
  let jar_path: string = ($share_dir | path join "aigest.jar")
  let wrapper_path: string = ($bin_dir | path join "aigest")

  mkdir $share_dir $bin_dir
  cp build/aigest.jar $jar_path

  let wrapper: string = [
    $'#!($runtime_shell)'
    $'export PATH="($git_bin)${PATH:+:$PATH}"'
    $'exec "($java)" -cp "($jar_path):($groovy_lib)/*" aigest.Main "$@"'
  ] | str join (char nl)

  $"($wrapper)(char nl)" | save --force $wrapper_path
  ^chmod +x $wrapper_path
}
