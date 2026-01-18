{
  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";
    flake-parts.url = "github:hercules-ci/flake-parts";
    systems.url = "github:nix-systems/default";
  };

  outputs =
    {
      systems,
      flake-parts,
      ...
    }@inputs:
    flake-parts.lib.mkFlake { inherit inputs; } {
      systems = import systems;
      perSystem =
        { pkgs, ... }:
        let
          inherit (pkgs.javaPackages.compiler.temurin-bin) jdk-21 jdk-25;
        in
        {
          formatter = pkgs.nixfmt-tree;

          devShells.default = pkgs.mkShell {
            packages = [
              jdk-21
              jdk-25
            ];

            shellHook = ''
              export JAVA_HOME=${jdk-21}
              export JDK_25_HOME=${jdk-25}
            '';
          };
        };
    };
}
