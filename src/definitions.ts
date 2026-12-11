/// <reference types="@capacitor/cli" />

import type { PermissionState } from '@capacitor/core';

declare module '@capacitor/cli' {
  export interface PluginsConfig {
    /**
     * Configuration options for `@capgo/capacitor-badge`.
     */
    Badge?: BadgeConfig;
  }
}

/**
 * Configuration options for the Badge plugin in `capacitor.config.ts`.
 *
 * @since 9.0.0
 */
export interface BadgeConfig {
  /**
   * Persist the badge count across app restarts.
   *
   * When `true`, the badge count is stored in `UserDefaults` on iOS,
   * `SharedPreferences` on Android, or `localStorage` on Web.
   *
   * @default true
   * @since 9.0.0
   */
  persist?: boolean;

  /**
   * Automatically clear the badge count when the app becomes active / resumes.
   *
   * Only available on iOS and Android.
   *
   * @default false
   * @since 9.0.0
   */
  autoClear?: boolean;
}

/**
 * Result returned by `Badge.get()`.
 *
 * @since 9.0.0
 */
export interface GetBadgeResult {
  /**
   * The current app icon badge count.
   *
   * @since 9.0.0
   */
  count: number;
}

/**
 * Options passed to `Badge.set(...)`.
 *
 * @since 9.0.0
 */
export interface SetBadgeOptions {
  /**
   * The badge count to display on the app icon.
   *
   * Must be a non-negative integer (`>= 0`). Setting `count` to `0` clears the badge.
   *
   * @since 9.0.0
   */
  count: number;
}

/**
 * Result returned by `Badge.isSupported()`.
 *
 * @since 9.0.0
 */
export interface IsSupportedResult {
  /**
   * Whether app icon badges are supported on the current platform or launcher.
   *
   * @since 9.0.0
   */
  isSupported: boolean;
}

/**
 * Permission status returned by `Badge.checkPermissions()` and `Badge.requestPermissions()`.
 *
 * @since 9.0.0
 */
export interface PermissionStatus {
  /**
   * Permission state for displaying app icon badges / notifications.
   *
   * @since 9.0.0
   */
  display: PermissionState;
}

/**
 * Plugin version payload returned by `Badge.getPluginVersion()`.
 *
 * @since 9.0.0
 */
export interface PluginVersionResult {
  /**
   * Version identifier returned by the platform implementation.
   *
   * @since 9.0.0
   */
  version: string;
}

/**
 * Capacitor plugin for reading, setting, incrementing, and clearing
 * the app icon badge count on iOS, Android, and Web.
 *
 * @since 9.0.0
 */
export interface BadgePlugin {
  /**
   * Get the current app icon badge count.
   *
   * Only available on iOS, Android, and Web.
   *
   * @since 9.0.0
   */
  get(): Promise<GetBadgeResult>;

  /**
   * Set the app icon badge count.
   *
   * Passing `0` clears the badge. Rejects if `count` is negative or not a finite number.
   *
   * @since 9.0.0
   */
  set(options: SetBadgeOptions): Promise<void>;

  /**
   * Increase the current app icon badge count by 1.
   *
   * @since 9.0.0
   */
  increase(): Promise<void>;

  /**
   * Decrease the current app icon badge count by 1.
   *
   * The count will never drop below `0`.
   *
   * @since 9.0.0
   */
  decrease(): Promise<void>;

  /**
   * Clear the app icon badge (resets the badge count to `0`).
   *
   * @since 9.0.0
   */
  clear(): Promise<void>;

  /**
   * Check whether app icon badging is supported on the current platform or launcher.
   *
   * - **iOS**: Always returns `{ isSupported: true }`.
   * - **Android**: Checks whether the active home launcher supports badge updates or notification badges.
   * - **Web**: Checks whether `navigator.setAppBadge` is available.
   *
   * @since 9.0.0
   */
  isSupported(): Promise<IsSupportedResult>;

  /**
   * Check permission to display app icon badges / notifications.
   *
   * - **iOS**: Inspects `UNUserNotificationCenter` notification settings.
   * - **Android**: Checks `POST_NOTIFICATIONS` on Android 13+ (API 33+) and notification enablement on older versions.
   * - **Web**: Checks `Notification.permission` when available.
   *
   * @since 9.0.0
   */
  checkPermissions(): Promise<PermissionStatus>;

  /**
   * Request permission to display app icon badges / notifications.
   *
   * - **iOS**: Requests `.badge` authorization via `UNUserNotificationCenter`.
   * - **Android**: Requests `POST_NOTIFICATIONS` on Android 13+ (API 33+).
   * - **Web**: Calls `Notification.requestPermission()` when available.
   *
   * @since 9.0.0
   */
  requestPermissions(): Promise<PermissionStatus>;

  /**
   * Returns the platform implementation version marker.
   *
   * @since 9.0.0
   */
  getPluginVersion(): Promise<PluginVersionResult>;
}
