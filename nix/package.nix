{
  lib,
  stdenv,
  groovy,
  jdk,
  jre_headless,
  git,
  nushell,
  runtimeShell,
}:

stdenv.mkDerivation {
  pname = "aigest";
  version = lib.strings.trim (builtins.readFile ../.version);

  src = lib.cleanSource ../.;

  nativeBuildInputs = [
    groovy
    jdk
    nushell
  ];

  buildPhase = ''
    runHook preBuild
    nu --no-config-file ${./scripts/build.nu}
    runHook postBuild
  '';

  installPhase = ''
    runHook preInstall
    nu --no-config-file ${./scripts/install.nu} \
      --out "$out" \
      --java "${jre_headless}/bin/java" \
      --groovy-lib "${groovy}/lib" \
      --git-bin "${lib.makeBinPath [ git ]}" \
      --runtime-shell "${runtimeShell}"
    runHook postInstall
  '';

  meta = with lib; {
    description = "Git repo ingestion tool";
    license = licenses.gpl3;
    platforms = platforms.unix;
    mainProgram = "aigest";
  };
}
