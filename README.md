# FlixelGDX for IntelliJ IDEA

<!-- Plugin description -->
IntelliJ IDEA integration with the FlixelGDX game framework. Create or configure projects, linting, and much more.
<!-- Plugin description end -->

## Features

- An out-of-the-box project setup wizard, with many customizable settings to create your dream project in an instant.
- Integration and one-click installer for downloading and configuring the framework's debugger app.
- One-click configurations for adding or removing platform modules.
- WGSL shader templates and linting with the framework's rendering engine, backed by [jwebgpu](https://github.com/stringdotjar/jwebgpu).
- And much more!

## Requirements

- IntelliJ IDEA 2025.3 or newer, with the bundled Gradle and TOML plugins enabled.
- An internet connection when creating a project (to find the latest framework release, unless you type a version)
  and when installing the debugger.

A live WGSL preview inside the IDE is not possible today: the IDE's embedded browser does not offer WebGPU.

## Contributing and building

- **[COMPILING.md](COMPILING.md)** - how to build the plugin, run the tests and the plugin verifier, and try it in a
  sandbox IDE.
- **[CONTRIBUTING.md](CONTRIBUTING.md)** - contribution guidelines (shared with the main framework).
- **[ARCHITECTURE.md](ARCHITECTURE.md)** - the package layout and how the plugin creates and edits game projects.

## License

MIT. See [LICENSE](LICENSE).
