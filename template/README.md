# DolomiteByte Android template

This folder is the app template until `DolomiteByte/dolomitebyte-android-template` can be created in the org.

A new app supplies `AppShellConfig` and content screens. Chrome comes from `AlpineAppShell`.

1. Depend on `com.github.DolomiteByte:alpine-components` at the shell commit.
2. Pass app name, icon, tabs, extra settings, backup callbacks, and the banner ad unit.
3. Do not add `TopAppBar`, `NavigationBar`, `ModalNavigationDrawer`, or `AdView` in the app module.
4. Run `testDebugUnitTest` and `lintDebug`.
