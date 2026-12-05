{ pkgs, ... }: {
  languages.groovy = {
    enable = true;
    lsp.enable = true;
    # linter.enable = true;
  };

  languages.nix.enable = true;

  packages = with pkgs; [
    npm-groovy-lint
  ];
}
