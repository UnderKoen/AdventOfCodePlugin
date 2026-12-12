# AdventOfCode

![Build](https://github.com/UnderKoen/AdventOfCodePlugin/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/18178-adventofcode.svg)](https://plugins.jetbrains.com/plugin/18178-adventofcode)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/18178-adventofcode.svg)](https://plugins.jetbrains.com/plugin/18178-adventofcode)

<!-- Plugin description -->
This plugin makes it so that you can view your [AdventOfCode](https://adventofcode.com/) challenges right in the editor! 
<!-- Plugin description end -->

## Installation

- Using IDE built-in plugin system:
  
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "AdventOfCodePlugin"</kbd> >
  <kbd>Install Plugin</kbd>
  
- Manually:

  Download the [latest release](https://github.com/UnderKoen/AdventOfCodePlugin/releases/latest) and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

## Build from source

Use JDK 25 and run `./gradlew buildPlugin` (`gradlew.bat buildPlugin` on Windows).
Install the ZIP from `build/distributions` using **Install Plugin from Disk**.
The build targets IntelliJ IDEA 2026.3.1 by default. To compile and verify against
an existing installation, pass `-PlocalIdePath=/path/to/idea` to Gradle.

---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
