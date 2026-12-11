import './style.css';

import { Capacitor } from '@capacitor/core';
import { Badge } from '@capgo/capacitor-badge';
// @capgo/capacitor-updater has no Capacitor 9 release yet. No-op stand-in for the example app until it does.
const CapacitorUpdater = {
  notifyAppReady: async () => undefined,
};

const output = document.getElementById('plugin-output');
const countInput = document.getElementById('badge-count');

const setOutput = (value) => {
  output.textContent = typeof value === 'string' ? value : JSON.stringify(value, null, 2);
};

const runAction = async (label, action) => {
  try {
    const result = await action();
    setOutput(result === undefined ? { action: label, ok: true } : result);
  } catch (error) {
    setOutput(`Error (${label}): ${error?.message ?? error}`);
  }
};

if (Capacitor.isNativePlatform()) {
  void CapacitorUpdater.notifyAppReady().catch((error) => {
    console.error('CapacitorUpdater.notifyAppReady failed', error);
  });
}

document.getElementById('set-badge').addEventListener('click', () => {
  const count = Number.parseInt(countInput.value, 10);
  void runAction('set', async () => {
    await Badge.set({ count });
    return Badge.get();
  });
});

document.getElementById('get-badge').addEventListener('click', () => {
  void runAction('get', () => Badge.get());
});

document.getElementById('increase-badge').addEventListener('click', () => {
  void runAction('increase', async () => {
    await Badge.increase();
    return Badge.get();
  });
});

document.getElementById('decrease-badge').addEventListener('click', () => {
  void runAction('decrease', async () => {
    await Badge.decrease();
    return Badge.get();
  });
});

document.getElementById('clear-badge').addEventListener('click', () => {
  void runAction('clear', async () => {
    await Badge.clear();
    return Badge.get();
  });
});

document.getElementById('check-supported').addEventListener('click', () => {
  void runAction('isSupported', () => Badge.isSupported());
});

document.getElementById('check-permissions').addEventListener('click', () => {
  void runAction('checkPermissions', () => Badge.checkPermissions());
});

document.getElementById('request-permissions').addEventListener('click', () => {
  void runAction('requestPermissions', () => Badge.requestPermissions());
});

document.getElementById('get-version').addEventListener('click', () => {
  void runAction('getPluginVersion', () => Badge.getPluginVersion());
});
