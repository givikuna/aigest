def --wrapped main [...args: string] {
    let root: oneof<string, list<string>> = ($env.FILE_PWD | path dirname)
    let config: string = ($root | path join ".groovylintrc.json")

    let targets: list = if ($args | is-empty) {
        [($root | path join "src")]
    } else {
        $args
    }

    ^npm-groovy-lint --format --nolintafter --config $config ...$targets
}
