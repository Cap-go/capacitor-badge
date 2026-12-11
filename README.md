# @capgo/capacitor-badge

<a href="https://capgo.app/?ref=plugin_badge"><img src="https://capgo.app/readme-banner.svg?repo=Cap-go/capacitor-badge" alt="Capgo - Build Capacitor apps with AI, ship updates instantly" /></a>

<div align="center">
  <p><b>Capgo</b>: push fixes to your Capacitor users in minutes, build signed iOS and Android apps without a Mac, and roll back in one click.</p>
  <h2><a href="https://capgo.app/register/?ref=plugin_badge">➡️ Get started for free</a></h2>
  <p>14-day unlimited free trial. No credit card required</p>
</div>

> 🤖 **Building with an AI coding agent?** Install [Capgo skills](https://capgo.app/skills/?ref=plugin_badge) so Claude Code, Codex, Cursor, Copilot, or Gemini CLI know how to install and use `@capgo/capacitor-badge` in your Capacitor app: `npx skills add Cap-go/capgo-skills`. Then ask your agent: *"Add @capgo/capacitor-badge to my Capacitor app and wire it up."* [Agent setup guides](https://capgo.app/agents/?ref=plugin_badge) · [Hosted MCP](https://capgo.app/docs/ai/mcp/?ref=plugin_badge)

Capacitor 9 plugin for reading, setting, incrementing, decrementing, and clearing the app icon badge count on iOS, Android, and Web — with optional persistence and automatic clearing on app resume.

## Built and maintained with AI

We build, improve and fix our plugins with heavy use of AI, so issues usually get fixed in under a day and pull requests get feedback the same day. A human still reviews, tests and merges 50+ pull requests daily.

- Most plugin issues get a fix pull request the same day, often within a couple of hours, and are usually resolved in one to two days.
- Every pull request goes through our AI review system, usually within minutes.
- Our AI pre-checks tests, code review, conventions and security, then a human reviews, tests and merges.
- A human, Martin, reviews, tests and merges 50+ pull requests every day.
- In the last 90 days, 95% of plugin issues were resolved.

[Learn more about how we build with AI](https://capgo.app/docs/plugins/ai-engineering/)

## Features

- Read, set, increment, decrement, and clear the app icon badge count.
- **Modern iOS 16+ API**: Uses `UNUserNotificationCenter.current().setBadgeCount(...)` with zero deprecated `UIApplication.applicationIconBadgeNumber` calls.
- **Android launcher & notification channel support**: Built-in Kotlin badging for Samsung, Huawei, Honor, Sony, HTC, OPPO/ColorOS, Vivo, ASUS, Nova, Apex, LG, ZUK, and Xiaomi/Android 8+ notification badge channels, plus `POST_NOTIFICATIONS` permission support on Android 13+.
- **Web App Badging API**: Uses `navigator.setAppBadge` / `navigator.clearAppBadge` with `localStorage` persistence.
- **Configurable behavior**: Persist badge counts across restarts (`persist`) and auto-clear badges when the app becomes active (`autoClear`).
- **Drop-in migration** from `@capawesome/capacitor-badge`.

## Compatibility

| Plugin version | Capacitor compatibility | Maintained |
| -------------- | ----------------------- | ---------- |
| v9.\*.\*       | v9.\*.\*                | ✅         |

## Install

You can use our AI-Assisted Setup to install the plugin. Add the Capgo skills to your AI tool using the following command:

```bash
npx skills add https://github.com/cap-go/capacitor-skills --skill capacitor-plugins
```

Then use the following prompt:

```text
Use the `capacitor-plugins` skill from `cap-go/capacitor-skills` to install the `@capgo/capacitor-badge` plugin in my project.
```

If you prefer Manual Setup, install the plugin by running the following commands:

```bash
npm install @capgo/capacitor-badge
npx cap sync
```

## Configuration

Configure `persist` and `autoClear` in `capacitor.config.ts`:

```typescript
/// <reference types="@capgo/capacitor-badge" />

import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.example.app',
  appName: 'Example App',
  plugins: {
    Badge: {
      persist: true,
      autoClear: false,
    },
  },
};

export default config;
```

## Usage

```typescript
import { Badge } from '@capgo/capacitor-badge';

const checkSupport = async () => {
  const { isSupported } = await Badge.isSupported();
  console.log('Badge supported:', isSupported);
};

const requestPermission = async () => {
  const status = await Badge.checkPermissions();
  if (status.display !== 'granted') {
    await Badge.requestPermissions();
  }
};

const updateBadge = async () => {
  await Badge.set({ count: 5 });
  await Badge.increase(); // 6
  await Badge.decrease(); // 5
  const { count } = await Badge.get();
  console.log('Current badge count:', count);
  await Badge.clear(); // 0
};
```

## Migrating from `@capawesome/capacitor-badge`

`@capgo/capacitor-badge` is designed as a drop-in replacement for `@capawesome/capacitor-badge` on Capacitor 9:

1. Swap the npm package:

```bash
npm uninstall @capawesome/capacitor-badge
npm install @capgo/capacitor-badge
npx cap sync
```

2. Update your imports:

```diff
- import { Badge } from '@capawesome/capacitor-badge';
+ import { Badge } from '@capgo/capacitor-badge';
```

3. Keep your existing `Badge` config (`persist`, `autoClear`) in `capacitor.config.ts` and all method calls (`get`, `set`, `increase`, `decrease`, `clear`, `isSupported`, `checkPermissions`, `requestPermissions`) unchanged.

## Platform Notes

- **iOS**: Requires iOS 16+. Uses `UNUserNotificationCenter.current().setBadgeCount(_:withCompletionHandler:)`. Call `Badge.requestPermissions()` before setting a badge count so iOS authorizes badge display.
- **Android**: Badge display on Android depends on the device's home screen launcher. OEM launchers (Samsung One UI, Huawei/Honor, Sony, HTC, OPPO/ColorOS, Vivo, ASUS, Nova, Apex, LG, ZUK) receive direct launcher badge updates, and Android 8+ initializes a badge-enabled notification channel. On Android 13+ (API 33+), `Badge.requestPermissions()` requests `android.permission.POST_NOTIFICATIONS`.
- **Web**: Uses the standard [Web App Badging API](https://developer.mozilla.org/en-US/docs/Web/API/Badging_API) (`navigator.setAppBadge` / `navigator.clearAppBadge`) when installed as a PWA on supported browsers, and tracks the count in memory / `localStorage`.

## Example App

The `example-app/` folder is linked via `file:..` and validates native and web wiring during development.

<!-- capgo-related-plugins:start -->
## Related Capgo Plugins

### Need more features? Full-suite Capgo plugins

This plugin is a focused, lightweight package. If you need a broader native feature set in one plugin:

- [`@capgo/capacitor-rich-notifications`](https://github.com/Cap-go/capacitor-rich-notifications) ([docs](https://capgo.app/docs/plugins/rich-notifications/)) — Need more than Setting the app icon badge count (`setBadge` in `rich-notifications` vs `get`, `set`, `increase`, `decrease`, `clear`, `isSupported` in `badge`)? `@capgo/capacitor-rich-notifications` includes this plus Rich local notifications, Android channels & channel groups, progress bars, scheduling, custom action buttons, and notification management.

<!-- capgo-related-plugins:end -->

## API

<docgen-index>

* [`get()`](#get)
* [`set(...)`](#set)
* [`increase()`](#increase)
* [`decrease()`](#decrease)
* [`clear()`](#clear)
* [`isSupported()`](#issupported)
* [`checkPermissions()`](#checkpermissions)
* [`requestPermissions()`](#requestpermissions)
* [`getPluginVersion()`](#getpluginversion)
* [Interfaces](#interfaces)
* [Type Aliases](#type-aliases)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

Capacitor plugin for reading, setting, incrementing, and clearing
the app icon badge count on iOS, Android, and Web.

### get()

```typescript
get() => Promise<GetBadgeResult>
```

Get the current app icon badge count.

Only available on iOS, Android, and Web.

**Returns:** <code>Promise&lt;<a href="#getbadgeresult">GetBadgeResult</a>&gt;</code>

**Since:** 9.0.0

--------------------


### set(...)

```typescript
set(options: SetBadgeOptions) => Promise<void>
```

Set the app icon badge count.

Passing `0` clears the badge. Rejects if `count` is negative or not a finite number.

| Param         | Type                                                        |
| ------------- | ----------------------------------------------------------- |
| **`options`** | <code><a href="#setbadgeoptions">SetBadgeOptions</a></code> |

**Since:** 9.0.0

--------------------


### increase()

```typescript
increase() => Promise<void>
```

Increase the current app icon badge count by 1.

**Since:** 9.0.0

--------------------


### decrease()

```typescript
decrease() => Promise<void>
```

Decrease the current app icon badge count by 1.

The count will never drop below `0`.

**Since:** 9.0.0

--------------------


### clear()

```typescript
clear() => Promise<void>
```

Clear the app icon badge (resets the badge count to `0`).

**Since:** 9.0.0

--------------------


### isSupported()

```typescript
isSupported() => Promise<IsSupportedResult>
```

Check whether app icon badging is supported on the current platform or launcher.

- **iOS**: Always returns `{ isSupported: true }`.
- **Android**: Checks whether the active home launcher supports badge updates or notification badges.
- **Web**: Checks whether `navigator.setAppBadge` is available.

**Returns:** <code>Promise&lt;<a href="#issupportedresult">IsSupportedResult</a>&gt;</code>

**Since:** 9.0.0

--------------------


### checkPermissions()

```typescript
checkPermissions() => Promise<PermissionStatus>
```

Check permission to display app icon badges / notifications.

- **iOS**: Inspects `UNUserNotificationCenter` notification settings.
- **Android**: Checks `POST_NOTIFICATIONS` on Android 13+ (API 33+) and notification enablement on older versions.
- **Web**: Checks `Notification.permission` when available.

**Returns:** <code>Promise&lt;<a href="#permissionstatus">PermissionStatus</a>&gt;</code>

**Since:** 9.0.0

--------------------


### requestPermissions()

```typescript
requestPermissions() => Promise<PermissionStatus>
```

Request permission to display app icon badges / notifications.

- **iOS**: Requests `.badge` authorization via `UNUserNotificationCenter`.
- **Android**: Requests `POST_NOTIFICATIONS` on Android 13+ (API 33+).
- **Web**: Calls `Notification.requestPermission()` when available.

**Returns:** <code>Promise&lt;<a href="#permissionstatus">PermissionStatus</a>&gt;</code>

**Since:** 9.0.0

--------------------


### getPluginVersion()

```typescript
getPluginVersion() => Promise<PluginVersionResult>
```

Returns the platform implementation version marker.

**Returns:** <code>Promise&lt;<a href="#pluginversionresult">PluginVersionResult</a>&gt;</code>

**Since:** 9.0.0

--------------------


### Interfaces


#### GetBadgeResult

Result returned by `Badge.get()`.

| Prop        | Type                | Description                       | Since |
| ----------- | ------------------- | --------------------------------- | ----- |
| **`count`** | <code>number</code> | The current app icon badge count. | 9.0.0 |


#### SetBadgeOptions

Options passed to `Badge.set(...)`.

| Prop        | Type                | Description                                                                                                                      | Since |
| ----------- | ------------------- | -------------------------------------------------------------------------------------------------------------------------------- | ----- |
| **`count`** | <code>number</code> | The badge count to display on the app icon. Must be a non-negative integer (`&gt;= 0`). Setting `count` to `0` clears the badge. | 9.0.0 |


#### IsSupportedResult

Result returned by `Badge.isSupported()`.

| Prop              | Type                 | Description                                                                | Since |
| ----------------- | -------------------- | -------------------------------------------------------------------------- | ----- |
| **`isSupported`** | <code>boolean</code> | Whether app icon badges are supported on the current platform or launcher. | 9.0.0 |


#### PermissionStatus

Permission status returned by `Badge.checkPermissions()` and `Badge.requestPermissions()`.

| Prop          | Type                                                        | Description                                                      | Since |
| ------------- | ----------------------------------------------------------- | ---------------------------------------------------------------- | ----- |
| **`display`** | <code><a href="#permissionstate">PermissionState</a></code> | Permission state for displaying app icon badges / notifications. | 9.0.0 |


#### PluginVersionResult

Plugin version payload returned by `Badge.getPluginVersion()`.

| Prop          | Type                | Description                                                 | Since |
| ------------- | ------------------- | ----------------------------------------------------------- | ----- |
| **`version`** | <code>string</code> | Version identifier returned by the platform implementation. | 9.0.0 |


### Type Aliases


#### PermissionState

<code>'prompt' | 'prompt-with-rationale' | 'granted' | 'denied'</code>

</docgen-api>
