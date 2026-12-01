# Scorched Earth

An Android pottery logbook app — a single place for photos, video, and process notes (clay, weight, trimming, bisque/glaze firing) for pottery pieces and series. The project name/package are a holdover from early scaffolding; see [docs/Decisions.md](docs/Decisions.md).

Project is spec'd (see [docs/Spec - Pottery Logbook.md](<docs/Spec - Pottery Logbook.md>)); implementation not yet started.

## Getting started

This repo uses a [Nix flake](flake.nix) devShell so building needs no global Java/Android SDK/Gradle installs.

```sh
nix develop
./gradlew assembleDebug
```

With [direnv](https://direnv.net/), `.envrc` loads the shell automatically on `cd`.

See [docs/Build Environment.md](docs/Build%20Environment.md) for details.

## Documentation

Project docs live under [`docs/`](docs/), written as plain Markdown and structured as an [Obsidian](https://obsidian.md/) vault — open the `docs/` folder directly in Obsidian to browse with backlinks/graph view, or just read the `.md` files in any editor. Start at [docs/Home.md](docs/Home.md).

## License

GPLv3 — see [LICENSE](LICENSE).
