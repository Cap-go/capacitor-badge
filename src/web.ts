import { WebPlugin } from '@capacitor/core';
import type { PermissionState } from '@capacitor/core';

import type {
  BadgePlugin,
  GetBadgeResult,
  IsSupportedResult,
  PermissionStatus,
  PluginVersionResult,
  SetBadgeOptions,
} from './definitions';

const STORAGE_KEY = 'capgo.badge.count';

export class BadgeWeb extends WebPlugin implements BadgePlugin {
  private badgeCount: number | null = null;

  async get(): Promise<GetBadgeResult> {
    return {
      count: this.readCount(),
    };
  }

  async set(options: SetBadgeOptions): Promise<void> {
    if (
      options === null ||
      options === undefined ||
      typeof options.count !== 'number' ||
      !Number.isFinite(options.count)
    ) {
      throw new Error('count must be a finite number.');
    }

    const count = Math.trunc(options.count);
    if (count < 0) {
      throw new Error('count must be greater than or equal to 0.');
    }

    if (typeof navigator !== 'undefined') {
      if (count === 0) {
        if (typeof navigator.clearAppBadge === 'function') {
          await navigator.clearAppBadge();
        } else if (typeof navigator.setAppBadge === 'function') {
          await navigator.setAppBadge(0);
        }
      } else if (typeof navigator.setAppBadge === 'function') {
        await navigator.setAppBadge(count);
      }
    }

    this.writeCount(count);
  }

  async increase(): Promise<void> {
    const current = this.readCount();
    await this.set({ count: current + 1 });
  }

  async decrease(): Promise<void> {
    const current = this.readCount();
    const next = current > 0 ? current - 1 : 0;
    await this.set({ count: next });
  }

  async clear(): Promise<void> {
    await this.set({ count: 0 });
  }

  async isSupported(): Promise<IsSupportedResult> {
    const isSupported = typeof navigator !== 'undefined' && 'setAppBadge' in navigator;
    return { isSupported };
  }

  async checkPermissions(): Promise<PermissionStatus> {
    if (typeof Notification !== 'undefined') {
      return {
        display: this.mapNotificationPermission(Notification.permission),
      };
    }

    const { isSupported } = await this.isSupported();
    return {
      display: isSupported ? 'granted' : 'denied',
    };
  }

  async requestPermissions(): Promise<PermissionStatus> {
    if (typeof Notification !== 'undefined' && typeof Notification.requestPermission === 'function') {
      const result = await Notification.requestPermission();
      return {
        display: this.mapNotificationPermission(result),
      };
    }

    return this.checkPermissions();
  }

  async getPluginVersion(): Promise<PluginVersionResult> {
    return {
      version: 'web',
    };
  }

  private mapNotificationPermission(permission: NotificationPermission): PermissionState {
    switch (permission) {
      case 'granted':
        return 'granted';
      case 'denied':
        return 'denied';
      default:
        return 'prompt';
    }
  }

  private readCount(): number {
    if (this.badgeCount !== null) {
      return this.badgeCount;
    }

    try {
      if (typeof localStorage !== 'undefined') {
        const stored = localStorage.getItem(STORAGE_KEY);
        if (stored !== null) {
          const parsed = Number.parseInt(stored, 10);
          if (Number.isFinite(parsed) && parsed >= 0) {
            this.badgeCount = parsed;
            return parsed;
          }
        }
      }
    } catch {
      // Ignore storage errors (e.g. private browsing / restricted storage)
    }

    this.badgeCount = 0;
    return 0;
  }

  private writeCount(count: number): void {
    this.badgeCount = count;
    try {
      if (typeof localStorage !== 'undefined') {
        localStorage.setItem(STORAGE_KEY, String(count));
      }
    } catch {
      // Ignore storage errors (e.g. private browsing / restricted storage)
    }
  }
}
