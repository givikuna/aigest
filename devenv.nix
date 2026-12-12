{ pkgs, ... }: {
  languages.groovy = {
    enable = true;
    lsp.enable = false;
  };

  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk21;
    gradle.enable = true;
    lsp.enable = false;
  };

  languages.nix.enable = true;

  packages = with pkgs; [
    gradle-completion
    nodejs

    npm-groovy-lint

    bash
    fish
    nushell

    prettier
    prettierd
  ];

  scripts.disable-redhat-java.exec = ''
    bash ./scripts/disable-redhat-java.sh
  '';

  scripts.fishable-redhat-java.exec = ''
    fish ./scripts/disable-redhat-java.sh
  '';

  scripts.launch-code.exec = ''
    fish ./scripts/launch-code.fish
  '';

  scripts.jdk-links-task.exec = ''
    fish ./scripts/jdk-links-task.fish
  '';

  scripts.gfmt.exec = ''
    bash ./scripts/gr-fmt.sh
  '';

  scripts.groovy-fmt.exec = ''
    nu --no-config-file "$DEVENV_ROOT/scripts/groovy-fmt.nu" "$@"
  '';

  scripts.groovy-lint.exec = ''
    nu --no-config-file "$DEVENV_ROOT/scripts/groovy-lint.nu" "$@"
  '';

  git-hooks.hooks.groovy-format = {
    enable = true;
    name = "Format and lint Groovy";
    entry = toString (
      pkgs.writeShellScript "groovy-format-hook" ''
        export PATH="${
          pkgs.lib.makeBinPath [
            pkgs.nushell
            pkgs.npm-groovy-lint
            pkgs.nodejs
            pkgs.jdk21
          ]
        }:$PATH"
        exec nu --no-config-file ./scripts/groovy-fmt.nu --javaexecutable "${pkgs.jdk21}/bin/java" "$@"
      ''
    );
    files = "\\.groovy$";
    language = "system";
  };

  tasks."ide:jdk-links" = {
    exec = ''
      mkdir -p "$DEVENV_ROOT/.devenv"
      ln -sfn "${pkgs.jdk21.home}" "$DEVENV_ROOT/.devenv/jdk21"
      ln -sfn "${pkgs.jdk25.home}" "$DEVENV_ROOT/.devenv/jdk25"
      ln -sfn "${pkgs.gradle}/lib/gradle" "$DEVENV_ROOT/.devenv/gradle"
    '';
    before = [ "devenv:enterShell" ];
  };
}
