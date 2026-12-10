import React from 'react';
import {
  Bell,
  ChevronRight,
  Code2,
  Layers,
  Music,
  Palette,
  Power,
  ShieldCheck,
  Sparkles,
  Timer,
} from 'lucide-react';
import {
  DashboardTab,
  IslandSettings,
  PermissionChecklistState,
} from '../types/nexus';
import { GLASS_THEME_CONFIGS, SUPPORTED_APPS } from '../data/presets';
import { GlassCard, GlassChip, GlassSwitch } from './GlassUI';

interface DashboardPanelProps {
  settings: IslandSettings;
  permissions: PermissionChecklistState;
  notificationCount: number;
  isMusicPlaying: boolean;
  onToggleService: (enabled: boolean) => void;
  onNavigate: (tab: DashboardTab) => void;
  onTriggerNotification: (packageName: string) => void;
  onOpenNotificationCenter: () => void;
  onToggleMusic: () => void;
  onStartQuickTimer: () => void;
}

export const DashboardPanel: React.FC<DashboardPanelProps> = ({
  settings,
  permissions,
  notificationCount,
  isMusicPlaying,
  onToggleService,
  onNavigate,
  onTriggerNotification,
  onOpenNotificationCenter,
  onToggleMusic,
  onStartQuickTimer,
}) => {
  const activePalette = GLASS_THEME_CONFIGS[settings.glassTheme];
  const accentHex = settings.glowColor || activePalette.accentHex;

  const allPermsOk =
    permissions.overlayGranted &&
    permissions.notificationAccessGranted &&
    permissions.postNotificationsGranted;

  const menuItems: Array<{
    tab: DashboardTab;
    title: string;
    subtitle: string;
    icon: React.ReactNode;
    accentHex: string;
  }> = [
    {
      tab: 'island',
      title: 'Advanced Island Customizer',
      subtitle: `${settings.capsuleWidth}×${settings.capsuleHeight}dp · Blur ${settings.blurIntensity}px · Border ${Math.round(
        settings.borderIntensity * 100
      )}%`,
      icon: <Sparkles className="w-5 h-5" />,
      accentHex: '#38BDF8',
    },
    {
      tab: 'notifications',
      title: 'Notifications & Liquid Center',
      subtitle: `${settings.enabledApps.length} apps monitored · ${notificationCount} active in Samsung panel`,
      icon: <Bell className="w-5 h-5" />,
      accentHex: '#22D3EE',
    },
    {
      tab: 'appearance',
      title: 'Appearance & 5 Liquid Themes',
      subtitle: `${activePalette.label} · 4 Design Presets`,
      icon: <Palette className="w-5 h-5" />,
      accentHex: '#A855F7',
    },
    {
      tab: 'music',
      title: 'Music Player & MediaSession',
      subtitle: 'Spotify, YouTube Music & Web Audio equalizer controls',
      icon: <Music className="w-5 h-5" />,
      accentHex: '#22C55E',
    },
    {
      tab: 'live',
      title: 'Live Activities',
      subtitle: 'Screen Recording, Timer, Stopwatch, Battery & Audio pill',
      icon: <Timer className="w-5 h-5" />,
      accentHex: '#F59E0B',
    },
    {
      tab: 'settings',
      title: 'Settings, Permissions & Privacy',
      subtitle: allPermsOk
        ? 'Permissions ready · Non-destructive Samsung One UI'
        : 'Action required: Overlay & Notification Access',
      icon: <ShieldCheck className="w-5 h-5" />,
      accentHex: allPermsOk ? '#10B981' : '#F43F5E',
    },
    {
      tab: 'source',
      title: 'Android Studio Source & APK Build',
      subtitle: 'Kotlin, Jetpack Compose, Gradle & GitHub Sync CI workflows',
      icon: <Code2 className="w-5 h-5" />,
      accentHex: '#7DD3FC',
    },
  ];

  return (
    <div className="space-y-5">
      {/* 1. Service Status & Master Switch */}
      <GlassCard accentHex={accentHex} className="p-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2.5">
              <div
                className="w-9 h-9 rounded-2xl flex items-center justify-center border border-white/25"
                style={{ backgroundColor: `${accentHex}28` }}
              >
                <Power className="w-4 h-4" style={{ color: settings.isServiceEnabled ? accentHex : '#94A3B8' }} />
              </div>
              <div>
                <h2 className="text-lg font-display font-semibold text-white">
                  {settings.isServiceEnabled
                    ? 'Dynamic Island Active'
                    : 'Dynamic Island Paused'}
                </h2>
                <p className="text-xs text-slate-300/80">
                  {settings.isServiceEnabled
                    ? 'Frosted Liquid Glass overlay active · Samsung notification panel preserved'
                    : 'Enable the switch to preview floating pop-ups and Notification Center'}
                </p>
              </div>
            </div>
          </div>
          <GlassSwitch
            checked={settings.isServiceEnabled}
            onChange={onToggleService}
            accentHex={accentHex}
            size="lg"
          />
        </div>
      </GlassCard>

      {/* 2. Quick Controls & Notification Status */}
      <GlassCard accentHex={accentHex} className="p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h3 className="text-base font-display font-semibold text-white">
              Quick Controls & Pop-up Launcher
            </h3>
            <p className="text-xs text-slate-300/75 mt-0.5 tabular-nums">
              {notificationCount} active in Samsung panel · Theme: {activePalette.label}
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <GlassChip
              label={isMusicPlaying ? 'Pause Music' : 'Play Music'}
              selected={isMusicPlaying}
              onClick={onToggleMusic}
              accentHex="#22C55E"
            />
            <GlassChip
              label="15s Timer"
              selected={false}
              onClick={onStartQuickTimer}
              accentHex="#F59E0B"
            />
            <button
              type="button"
              disabled={!settings.isServiceEnabled}
              onClick={onOpenNotificationCenter}
              style={{
                backgroundColor: `${accentHex}34`,
                borderColor: `${accentHex}88`,
              }}
              className="px-3.5 py-2 rounded-2xl border text-xs font-semibold text-white flex items-center gap-1.5 disabled:opacity-40 hover:opacity-90 transition-opacity cursor-pointer"
            >
              <Layers className="w-3.5 h-3.5" />
              <span>Liquid Center ({notificationCount})</span>
            </button>
          </div>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-7 gap-2.5">
          {SUPPORTED_APPS.map((app) => {
            const isEnabled = settings.enabledApps.includes(app.packageName);
            return (
              <button
                key={app.packageName}
                type="button"
                disabled={!settings.isServiceEnabled || !isEnabled}
                onClick={() => onTriggerNotification(app.packageName)}
                className="flex items-center gap-2.5 px-3 py-2.5 rounded-2xl glass-subcard hover:bg-white/14 disabled:opacity-35 disabled:cursor-not-allowed transition-colors text-left cursor-pointer"
              >
                <span
                  className="w-7 h-7 rounded-xl flex items-center justify-center text-[10px] font-bold text-white shrink-0 shadow-sm"
                  style={{ backgroundColor: app.accentColor }}
                >
                  {app.shortLabel}
                </span>
                <span className="text-xs font-medium text-slate-100 truncate">
                  {app.name}
                </span>
              </button>
            );
          })}
        </div>
      </GlassCard>

      {/* 3. Liquid Glass Feature Navigation Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
        {menuItems.map((item) => (
          <button
            key={item.tab}
            type="button"
            onClick={() => onNavigate(item.tab)}
            className="group glass-panel rounded-3xl p-4 flex items-center gap-4 hover:bg-white/10 transition-colors text-left cursor-pointer"
          >
            <div
              className="w-11 h-11 rounded-2xl flex items-center justify-center shrink-0 border border-white/20"
              style={{
                backgroundColor: `${item.accentHex}22`,
                color: item.accentHex,
              }}
            >
              {item.icon}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-display font-semibold text-white truncate">
                {item.title}
              </p>
              <p className="text-xs text-slate-300/75 line-clamp-1 mt-0.5">
                {item.subtitle}
              </p>
            </div>
            <ChevronRight className="w-4 h-4 text-slate-400 group-hover:text-white transition-colors shrink-0" />
          </button>
        ))}
      </div>
    </div>
  );
};
