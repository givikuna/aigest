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

  tasks."ide:jdk-links" = {
    exec = ''
      mkdir -p "$DEVENV_ROOT/.devenv"
      ln -sfn "${pkgs.jdk21.home}" "$DEVENV_ROOT/.devenv/jdk21"
      ln -sfn "${pkgs.jdk25.home}" "$DEVENV_ROOT/.devenv/jdk25"
    '';
    before = [ "devenv:enterShell" ];
  };
}
