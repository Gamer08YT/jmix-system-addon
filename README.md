# Jmix System Addon

### Version 3.0.0

When using Version 3.0.0 of this addon, please use Java 25, because this Version of the addon uses the never OSHI FFM Lib.

## Manual Installation

The following table lists the add-on versions compatible with different Jmix platform versions:

| Jmix Version | Add-on Version | Dependency (Gradle Implementation) |
|--------------|----------------|------------------------------------|

1. Add Maven Dependencies to your `build.gradle`:
    ```groovy
    implementation 'de.bytestore:system-starter:<addon-version>' 
    ```
2. Make sure to replace `<addon-version>` with the compatible version mentioned in the table above.

### Make sure you have installed the Jmix Charts Addon!

## Provided Views

The Add-on comes with 1 included View.

- SystemView [/system]

## Features

- Caching system statistics (Saves computing power).

## Troubleshooting:

## Screenshots

Shield: [![CC BY-NC 4.0][cc-by-nc-shield]][cc-by-nc]

This work is licensed under a
[Creative Commons Attribution-NonCommercial 4.0 International License][cc-by-nc].

[![CC BY-NC 4.0][cc-by-nc-image]][cc-by-nc]

[cc-by-nc]: https://creativecommons.org/licenses/by-nc/4.0/

[cc-by-nc-image]: https://licensebuttons.net/l/by-nc/4.0/88x31.png

[cc-by-nc-shield]: https://img.shields.io/badge/License-CC%20BY--NC%204.0-lightgrey.svg
