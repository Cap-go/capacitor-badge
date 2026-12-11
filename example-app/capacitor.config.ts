import type { CapacitorConfig } from '@capacitor/cli';

import pkg from './package.json';

const config: CapacitorConfig = {
  appId: 'app.capgo.badge',
  appName: '@capgo/capacitor-badge',
  webDir: 'dist',
  plugins: {
    Badge: {
      persist: true,
      autoClear: false,
    },
    CapacitorUpdater: {
      appId: 'app.capgo.badge',
      autoUpdate: true,
      autoSplashscreen: true,
      directUpdate: 'always',
      defaultChannel: 'production',
      version: pkg.version,
    },
  },
};

export default config;
