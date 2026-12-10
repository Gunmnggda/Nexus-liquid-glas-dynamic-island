import { useEffect, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { Download, Sparkles } from 'lucide-react';
import {
  BatteryState,
  DashboardTab,
  DesignPreset,
  GlassThemeMode,
  IslandSettings,
  MediaPlayerState,
  NotificationAlert,
  PermissionChecklistState,
  PrimaryNavTab,
  ScreenRecordingState,
  StopwatchState,
  TimerState,
} from './types/nexus';
import {
  DEFAULT_SETTINGS,
  DESIGN_PRESET_CONFIGS,
  GLASS_THEME_CONFIGS,
  INITIAL_NOTIFICATION_HISTORY,
  SAMPLE_TRACKS,
  SUPPORTED_APPS,
} from './data/presets';
import { SamsungSimulator } from './components/SamsungSimulator';
import { DashboardPanel } from './components/DashboardPanel';
import { IslandCustomizerPanel } from './components/IslandCustomizerPanel';
import { FloatingBottomNav } from './components/FloatingBottomNav';
import {
  AboutPanel,
  AppearancePanel,
  LiveActivitiesPanel,
  MusicPlayerPanel,
  NotificationsPanel,
  PermissionsPanel,
  PrivacyPanel,
  SettingsHubPanel,
} from './components/FeaturePanels';
import { AndroidSourceExplorer } from './components/AndroidSourceExplorer';
import { downloadAndroidProjectZip } from './utils/androidZip';
import { ambientAudio } from './utils/audioSynth';

const SETTINGS_STORAGE_KEY = 'nexus_liquid_settings_v4';
const SAVED_PRESET_KEY = 'nexus_liquid_saved_custom_preset_v2';

function loadSavedSettings(): IslandSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<IslandSettings>;
    const validTheme =
      parsed.glassTheme && parsed.glassTheme in GLASS_THEME_CONFIGS
        ? parsed.glassTheme
        : DEFAULT_SETTINGS.glassTheme;
    return { ...DEFAULT_SETTINGS, ...parsed, glassTheme: validTheme };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function hasSavedCustomPreset(): boolean {
  try {
    return localStorage.getItem(SAVED_PRESET_KEY) !== null;
  } catch {
    return false;
  }
}

export default function App() {
  const [settings, setSettings] = useState<IslandSettings>(loadSavedSettings);
  const [activeTab, setActiveTab] = useState<DashboardTab>('home');
  const [isExpanded, setIsExpanded] = useState(false);
  const [isNotificationCenterOpen, setIsNotificationCenterOpen] = useState(false);
  const [exporting, setExporting] = useState(false);
  const [savedPresetExists, setSavedPresetExists] = useState<boolean>(hasSavedCustomPreset);

  const [activeNotification, setActiveNotification] = useState<NotificationAlert | null>(null);
  const [notificationHistory, setNotificationHistory] = useState<NotificationAlert[]>(
    INITIAL_NOTIFICATION_HISTORY
  );
  const notifTimerRef = useRef<number | null>(null);

  const [media, setMedia] = useState<MediaPlayerState>({
    isActive: true,
    isPlaying: false,
    trackIndex: 0,
    positionSec: 42,
    audioOutputDevice: 'Galaxy Buds3 Pro',
    soundEnabled: true,
  });

  const [recording, setRecording] = useState<ScreenRecordingState>({
    isRecording: false,
    elapsedSec: 0,
  });

  const [timer, setTimer] = useState<TimerState>({
    isActive: false,
    isPaused: false,
    isFinished: false,
    label: '5m Focus',
    totalSec: 300,
    remainingSec: 300,
  });

  const [stopwatch, setStopwatch] = useState<StopwatchState>({
    isActive: false,
    isRunning: false,
    elapsedMs: 0,
  });

  const [battery, setBattery] = useState<BatteryState>({
    levelPercent: 86,
    isCharging: false,
    showBannerUntil: 0,
  });

  const [audioActive, setAudioActive] = useState(false);

  const [permissions, setPermissions] = useState<PermissionChecklistState>({
    overlayGranted: true,
    notificationAccessGranted: true,
    postNotificationsGranted: true,
    batteryUnrestricted: true,
  });

  const themePalette =
    GLASS_THEME_CONFIGS[settings.glassTheme] ?? GLASS_THEME_CONFIGS.PURE_LIQUID_GLASS;
  const activeAccentHex = settings.glowColor || themePalette.accentHex;

  // Keep dark atmospheric theme synced and persist settings
  useEffect(() => {
    document.documentElement.classList.add('dark');
    document.documentElement.style.setProperty('--glass-accent', activeAccentHex);
    document.documentElement.style.setProperty('--glass-orb-primary', themePalette.orbPrimary);
    try {
      localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage quota errors
    }
  }, [settings, activeAccentHex, themePalette.orbPrimary]);

  // Web Audio ambient synthesizer sync
  useEffect(() => {
    const track = SAMPLE_TRACKS[media.trackIndex] ?? SAMPLE_TRACKS[0];
    if (settings.isServiceEnabled && media.isActive && media.isPlaying && media.soundEnabled) {
      ambientAudio.start(track.baseFreqHz);
    } else {
      ambientAudio.stop();
    }
    return () => ambientAudio.stop();
  }, [
    settings.isServiceEnabled,
    media.isActive,
    media.isPlaying,
    media.soundEnabled,
    media.trackIndex,
  ]);

  // Media playback progress ticker
  useEffect(() => {
    if (!media.isActive || !media.isPlaying) return;
    const id = window.setInterval(() => {
      setMedia((prev) => {
        const track = SAMPLE_TRACKS[prev.trackIndex] ?? SAMPLE_TRACKS[0];
        if (prev.positionSec + 1 >= track.durationSec) {
          const nextIdx = (prev.trackIndex + 1) % SAMPLE_TRACKS.length;
          return { ...prev, trackIndex: nextIdx, positionSec: 0 };
        }
        return { ...prev, positionSec: prev.positionSec + 1 };
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [media.isActive, media.isPlaying]);

  // Screen recording ticker
  useEffect(() => {
    if (!recording.isRecording) return;
    const id = window.setInterval(() => {
      setRecording((prev) => ({ ...prev, elapsedSec: prev.elapsedSec + 1 }));
    }, 1000);
    return () => window.clearInterval(id);
  }, [recording.isRecording]);

  // Countdown timer ticker
  useEffect(() => {
    if (!timer.isActive || timer.isPaused || timer.isFinished) return;
    const id = window.setInterval(() => {
      setTimer((prev) => {
        if (prev.remainingSec <= 1) {
          return { ...prev, remainingSec: 0, isFinished: true };
        }
        return { ...prev, remainingSec: prev.remainingSec - 1 };
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [timer.isActive, timer.isPaused, timer.isFinished]);

  // Stopwatch ticker
  useEffect(() => {
    if (!stopwatch.isActive || !stopwatch.isRunning) return;
    const id = window.setInterval(() => {
      setStopwatch((prev) => ({ ...prev, elapsedMs: prev.elapsedMs + 100 }));
    }, 100);
    return () => window.clearInterval(id);
  }, [stopwatch.isActive, stopwatch.isRunning]);

  // Battery banner auto-expiry refresh
  useEffect(() => {
    if (battery.showBannerUntil <= Date.now()) return;
    const delay = battery.showBannerUntil - Date.now() + 50;
    const id = window.setTimeout(() => {
      setBattery((prev) => ({ ...prev, showBannerUntil: 0 }));
    }, delay);
    return () => window.clearTimeout(id);
  }, [battery.showBannerUntil]);

  const updateSettings = (patch: Partial<IslandSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  };

  const applyDesignPreset = (preset: DesignPreset) => {
    updateSettings(DESIGN_PRESET_CONFIGS[preset].patch);
  };

  const applyGlassTheme = (theme: GlassThemeMode) => {
    const p = GLASS_THEME_CONFIGS[theme];
    updateSettings({
      glassTheme: theme,
      backgroundColor: p.islandBg,
      borderColor: p.islandBorder,
      glowColor: p.accentHex,
      backgroundAlpha: 0.68,
    });
  };

  const handleResetDefaults = () => {
    setSettings((prev) => ({
      ...DEFAULT_SETTINGS,
      isServiceEnabled: prev.isServiceEnabled,
      autoStartOnBoot: prev.autoStartOnBoot,
      enabledApps: prev.enabledApps,
    }));
  };

  const handleSaveCustomPreset = () => {
    try {
      localStorage.setItem(SAVED_PRESET_KEY, JSON.stringify(settings));
      setSavedPresetExists(true);
    } catch {
      // Ignore quota errors
    }
  };

  const handleLoadSavedPreset = () => {
    try {
      const raw = localStorage.getItem(SAVED_PRESET_KEY);
      if (!raw) return;
      const saved = JSON.parse(raw) as Partial<IslandSettings>;
      setSettings((prev) => ({ ...prev, ...saved }));
    } catch {
      // Ignore parse errors
    }
  };

  const triggerNotification = (packageName: string) => {
    if (!settings.isServiceEnabled) return;
    const app = SUPPORTED_APPS.find((a) => a.packageName === packageName);
    if (!app) return;

    const alert: NotificationAlert = {
      id: `${app.packageName}-${Date.now()}`,
      packageName: app.packageName,
      appName: app.name,
      shortLabel: app.shortLabel,
      senderName: app.sampleSender,
      messageBody: app.sampleMessage,
      accentColor: app.accentColor,
      actions: app.sampleActions,
      isClearable: true,
      timestamp: Date.now(),
    };

    // Always store in Liquid Glass Notification Center & Samsung Native Panel
    setNotificationHistory((prev) => [alert, ...prev].slice(0, 40));

    if (!settings.showNotificationPreview) return;
    if (!settings.enabledApps.includes(app.packageName)) return;
    if (settings.priorityFilter === 'IMPORTANT_ONLY' && app.priority !== 'HIGH') return;
    if (settings.priorityFilter === 'HIGH_AND_DEFAULT' && app.priority === 'LOW') return;

    if (notifTimerRef.current !== null) {
      window.clearTimeout(notifTimerRef.current);
    }

    setActiveNotification(alert);

    notifTimerRef.current = window.setTimeout(() => {
      setActiveNotification(null);
      setIsExpanded(false);
    }, settings.notificationDuration * 1000);
  };

  const hidePopupOnly = () => {
    if (notifTimerRef.current !== null) {
      window.clearTimeout(notifTimerRef.current);
      notifTimerRef.current = null;
    }
    setActiveNotification(null);
  };

  const dismissSingleNotification = (id: string) => {
    setNotificationHistory((prev) => prev.filter((item) => !(item.id === id && item.isClearable)));
    if (activeNotification?.id === id && activeNotification.isClearable) {
      hidePopupOnly();
    }
  };

  const clearAllDismissible = () => {
    setNotificationHistory((prev) => prev.filter((item) => !item.isClearable));
    if (activeNotification?.isClearable) {
      hidePopupOnly();
    }
  };

  const handleExportZip = async () => {
    setExporting(true);
    try {
      await downloadAndroidProjectZip();
    } finally {
      setExporting(false);
    }
  };

  const activePrimaryTab: PrimaryNavTab =
    activeTab === 'home' || activeTab === 'music' || activeTab === 'live'
      ? 'home'
      : activeTab === 'island'
      ? 'island'
      : activeTab === 'notifications'
      ? 'notifications'
      : activeTab === 'appearance'
      ? 'appearance'
      : 'settings';

  const topQuickLinks: Array<{ tab: PrimaryNavTab; label: string }> = [
    { tab: 'home', label: 'Home' },
    { tab: 'island', label: 'Island Customizer' },
    { tab: 'notifications', label: 'Notifications' },
    { tab: 'appearance', label: 'Appearance' },
    { tab: 'settings', label: 'Settings' },
  ];

  return (
    <div
      style={{ background: themePalette.backdropGradient }}
      className="relative min-h-screen text-slate-100 overflow-x-clip"
    >
      {/* Layered Liquid Glass Ambient Lighting Orbs */}
      <div
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 overflow-hidden z-0"
      >
        <div
          className="animate-orb-slow absolute -top-28 -left-24 w-[480px] h-[480px] rounded-full opacity-35 blur-[110px] transition-colors duration-700"
          style={{ backgroundColor: themePalette.orbPrimary }}
        />
        <div
          className="animate-orb-slow-reverse absolute top-1/3 -right-24 w-[440px] h-[440px] rounded-full opacity-30 blur-[110px] transition-colors duration-700"
          style={{ backgroundColor: themePalette.orbSecondary }}
        />
        <div
          className="animate-orb-slow absolute -bottom-32 left-1/3 w-[400px] h-[400px] rounded-full opacity-25 blur-[120px] transition-colors duration-700"
          style={{ backgroundColor: activeAccentHex }}
        />
      </div>

      {/* 3-Zone Translucent Frosted Top Bar */}
      <header className="sticky top-0 z-30 border-b border-white/12 bg-black/25 backdrop-blur-2xl">
        <div className="max-w-[1380px] mx-auto px-5 sm:px-8 h-16 flex items-center justify-between gap-8">
          <button
            type="button"
            onClick={() => setActiveTab('home')}
            className="flex items-center gap-2.5 text-lg font-display font-bold tracking-tight text-white whitespace-nowrap shrink-0 cursor-pointer"
          >
            <span
              className="w-7 h-7 rounded-xl border border-white/30 flex items-center justify-center"
              style={{ backgroundColor: `${activeAccentHex}35` }}
            >
              <Sparkles className="w-3.5 h-3.5 text-white" />
            </span>
            <span>NEXUS LIQUID</span>
          </button>

          <nav className="hidden lg:flex items-center gap-7 text-sm font-medium">
            {topQuickLinks.map((link) => {
              const active = activePrimaryTab === link.tab;
              return (
                <button
                  key={link.tab}
                  type="button"
                  onClick={() => setActiveTab(link.tab)}
                  style={active ? { borderColor: activeAccentHex } : undefined}
                  className={`py-1 whitespace-nowrap shrink-0 border-b-2 transition-colors cursor-pointer ${
                    active
                      ? 'text-white'
                      : 'border-transparent text-slate-300/75 hover:text-white'
                  }`}
                >
                  {link.label}
                </button>
              );
            })}
          </nav>

          <div className="flex items-center shrink-0">
            <button
              type="button"
              onClick={handleExportZip}
              disabled={exporting}
              style={{
                backgroundColor: `${activeAccentHex}3D`,
                borderColor: `${activeAccentHex}8C`,
                boxShadow: `0 8px 24px -8px ${activeAccentHex}90`,
              }}
              className="px-4 py-2 rounded-2xl border text-white hover:opacity-90 text-xs font-semibold flex items-center gap-2 whitespace-nowrap shrink-0 transition-opacity cursor-pointer"
            >
              <Download className="w-3.5 h-3.5" />
              <span>{exporting ? 'Packaging...' : 'Export Android ZIP'}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Two-Column Studio Workspace with generous clearance for FloatingBottomNav */}
      <main className="relative z-10 max-w-[1380px] mx-auto px-5 sm:px-8 pt-8 pb-28">
        <div className="flex flex-col lg:flex-row items-start gap-8">
          <section className="w-full flex-1 min-w-0 space-y-6">
            <div className="space-y-1">
              <h1 className="text-2xl sm:text-3xl font-display font-bold tracking-tight text-white">
                Liquid Glass Dynamic Island & Notification Center
              </h1>
              <p className="text-sm text-slate-300/80 max-w-2xl">
                100% Liquid Glass workspace, live Samsung One UI capsule customizer, and
                non-destructive Notification Center. Original notifications stay safe inside your
                Samsung Panel.
              </p>
            </div>

            <AnimatePresence mode="wait">
              <motion.div
                key={activeTab}
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -4 }}
                transition={{ duration: 0.16 }}
              >
                {activeTab === 'home' && (
                  <DashboardPanel
                    settings={settings}
                    permissions={permissions}
                    notificationCount={notificationHistory.length}
                    isMusicPlaying={media.isPlaying}
                    onToggleService={(enabled) => updateSettings({ isServiceEnabled: enabled })}
                    onNavigate={setActiveTab}
                    onTriggerNotification={triggerNotification}
                    onOpenNotificationCenter={() => setIsNotificationCenterOpen(true)}
                    onToggleMusic={() =>
                      setMedia((prev) => ({
                        ...prev,
                        isActive: true,
                        isPlaying: !prev.isPlaying,
                      }))
                    }
                    onStartQuickTimer={() =>
                      setTimer({
                        isActive: true,
                        isPaused: false,
                        isFinished: false,
                        label: '15s Demo',
                        totalSec: 15,
                        remainingSec: 15,
                      })
                    }
                  />
                )}

                {activeTab === 'island' && (
                  <IslandCustomizerPanel
                    settings={settings}
                    activeNotification={activeNotification}
                    notificationCount={notificationHistory.length}
                    hasSavedPreset={savedPresetExists}
                    onUpdate={updateSettings}
                    onResetDefault={handleResetDefaults}
                    onSavePreset={handleSaveCustomPreset}
                    onLoadSavedPreset={handleLoadSavedPreset}
                  />
                )}

                {activeTab === 'notifications' && (
                  <NotificationsPanel
                    settings={settings}
                    notificationHistory={notificationHistory}
                    onUpdate={updateSettings}
                    onTriggerNotification={triggerNotification}
                    onOpenNotificationCenter={() => setIsNotificationCenterOpen(true)}
                    onDismissSingle={dismissSingleNotification}
                    onClearAllDismissible={clearAllDismissible}
                  />
                )}

                {activeTab === 'appearance' && (
                  <AppearancePanel
                    settings={settings}
                    onUpdate={updateSettings}
                    onApplyPreset={applyDesignPreset}
                    onApplyGlassTheme={applyGlassTheme}
                    onOpenCustomizer={() => setActiveTab('island')}
                  />
                )}

                {activeTab === 'settings' && (
                  <SettingsHubPanel
                    settings={settings}
                    permissions={permissions}
                    onUpdate={updateSettings}
                    onNavigate={setActiveTab}
                  />
                )}

                {activeTab === 'music' && (
                  <MusicPlayerPanel
                    media={media}
                    onToggleActive={(isActive) => setMedia((prev) => ({ ...prev, isActive }))}
                    onTogglePlay={() =>
                      setMedia((prev) => ({ ...prev, isActive: true, isPlaying: !prev.isPlaying }))
                    }
                    onNext={() =>
                      setMedia((prev) => ({
                        ...prev,
                        isActive: true,
                        trackIndex: (prev.trackIndex + 1) % SAMPLE_TRACKS.length,
                        positionSec: 0,
                      }))
                    }
                    onPrev={() =>
                      setMedia((prev) => ({
                        ...prev,
                        isActive: true,
                        trackIndex:
                          (prev.trackIndex - 1 + SAMPLE_TRACKS.length) % SAMPLE_TRACKS.length,
                        positionSec: 0,
                      }))
                    }
                    onSelectTrack={(idx) =>
                      setMedia((prev) => ({
                        ...prev,
                        isActive: true,
                        isPlaying: true,
                        trackIndex: idx,
                        positionSec: 0,
                      }))
                    }
                    onSeek={(sec) => setMedia((prev) => ({ ...prev, positionSec: sec }))}
                    onChangeOutput={(audioOutputDevice) =>
                      setMedia((prev) => ({ ...prev, audioOutputDevice }))
                    }
                    onToggleSound={() =>
                      setMedia((prev) => ({ ...prev, soundEnabled: !prev.soundEnabled }))
                    }
                    onBack={() => setActiveTab('home')}
                  />
                )}

                {activeTab === 'live' && (
                  <LiveActivitiesPanel
                    recording={recording}
                    timer={timer}
                    stopwatch={stopwatch}
                    battery={battery}
                    audioActive={audioActive}
                    onStartRecording={() => setRecording({ isRecording: true, elapsedSec: 0 })}
                    onStopRecording={() => setRecording({ isRecording: false, elapsedSec: 0 })}
                    onStartTimer={(seconds, label) =>
                      setTimer({
                        isActive: true,
                        isPaused: false,
                        isFinished: false,
                        label,
                        totalSec: seconds,
                        remainingSec: seconds,
                      })
                    }
                    onToggleTimerPause={() =>
                      setTimer((prev) => ({ ...prev, isPaused: !prev.isPaused }))
                    }
                    onStopTimer={() =>
                      setTimer((prev) => ({
                        ...prev,
                        isActive: false,
                        isPaused: false,
                        isFinished: false,
                      }))
                    }
                    onToggleStopwatch={() =>
                      setStopwatch((prev) => ({
                        ...prev,
                        isActive: true,
                        isRunning: !prev.isRunning,
                      }))
                    }
                    onResetStopwatch={() =>
                      setStopwatch({ isActive: false, isRunning: false, elapsedMs: 0 })
                    }
                    onUpdateBattery={(levelPercent, isCharging, triggerBanner) =>
                      setBattery({
                        levelPercent,
                        isCharging,
                        showBannerUntil: triggerBanner ? Date.now() + 4500 : 0,
                      })
                    }
                    onToggleAudioActive={setAudioActive}
                    onBack={() => setActiveTab('home')}
                  />
                )}

                {activeTab === 'privacy' && (
                  <PrivacyPanel
                    settings={settings}
                    onUpdate={updateSettings}
                    onBack={() => setActiveTab('settings')}
                  />
                )}

                {activeTab === 'permissions' && (
                  <PermissionsPanel
                    permissions={permissions}
                    onToggleSimPermission={(key) =>
                      setPermissions((prev) => ({ ...prev, [key]: !prev[key] }))
                    }
                    onBack={() => setActiveTab('settings')}
                  />
                )}

                {activeTab === 'about' && (
                  <AboutPanel onBack={() => setActiveTab('settings')} />
                )}

                {activeTab === 'source' && (
                  <AndroidSourceExplorer onBack={() => setActiveTab('settings')} />
                )}
              </motion.div>
            </AnimatePresence>
          </section>

          {/* Right Sticky Column: Live Samsung Galaxy One UI Simulator */}
          <aside className="w-full lg:w-[370px] shrink-0 lg:sticky lg:top-24 flex justify-center">
            <SamsungSimulator
              settings={settings}
              activeNotification={activeNotification}
              notificationHistory={notificationHistory}
              isNotificationCenterOpen={isNotificationCenterOpen}
              media={media}
              recording={recording}
              timer={timer}
              stopwatch={stopwatch}
              battery={battery}
              audioActive={audioActive}
              isExpanded={isExpanded}
              onToggleExpand={() => setIsExpanded((prev) => !prev)}
              onCollapse={() => setIsExpanded(false)}
              onHidePopupOnly={hidePopupOnly}
              onOpenNotificationCenter={() => setIsNotificationCenterOpen(true)}
              onCloseNotificationCenter={() => setIsNotificationCenterOpen(false)}
              onDismissSingleNotification={dismissSingleNotification}
              onClearAllDismissible={clearAllDismissible}
              onTriggerNotification={triggerNotification}
              onToggleMediaPlay={() =>
                setMedia((prev) => ({ ...prev, isActive: true, isPlaying: !prev.isPlaying }))
              }
              onNextTrack={() =>
                setMedia((prev) => ({
                  ...prev,
                  isActive: true,
                  trackIndex: (prev.trackIndex + 1) % SAMPLE_TRACKS.length,
                  positionSec: 0,
                }))
              }
              onPrevTrack={() =>
                setMedia((prev) => ({
                  ...prev,
                  isActive: true,
                  trackIndex:
                    (prev.trackIndex - 1 + SAMPLE_TRACKS.length) % SAMPLE_TRACKS.length,
                  positionSec: 0,
                }))
              }
              onSeekMedia={(sec) => setMedia((prev) => ({ ...prev, positionSec: sec }))}
              onToggleTimerPause={() =>
                setTimer((prev) => ({ ...prev, isPaused: !prev.isPaused }))
              }
              onStopTimer={() =>
                setTimer((prev) => ({
                  ...prev,
                  isActive: false,
                  isPaused: false,
                  isFinished: false,
                }))
              }
              onToggleStopwatch={() =>
                setStopwatch((prev) => ({
                  ...prev,
                  isActive: true,
                  isRunning: !prev.isRunning,
                }))
              }
              onResetStopwatch={() =>
                setStopwatch({ isActive: false, isRunning: false, elapsedMs: 0 })
              }
              onStopRecording={() => setRecording({ isRecording: false, elapsedSec: 0 })}
            />
          </aside>
        </div>
      </main>

      {/* Floating Bottom Liquid Glass Pill Navigation */}
      <FloatingBottomNav
        activePrimaryTab={activePrimaryTab}
        accentColor={activeAccentHex}
        onSelect={(tab) => setActiveTab(tab)}
      />
    </div>
  );
}
