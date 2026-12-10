import React from 'react';
import {
  BatteryCharging,
  Check,
  ChevronRight,
  Code2,
  Headphones,
  Info,
  Lock,
  Music,
  Pause,
  Play,
  RotateCcw,
  Shield,
  ShieldCheck,
  SkipBack,
  SkipForward,
  Sparkles,
  Timer,
  Trash2,
  Video,
  Volume2,
  VolumeX,
} from 'lucide-react';
import {
  BatteryState,
  DashboardTab,
  DesignPreset,
  GlassThemeMode,
  IslandSettings,
  MediaPlayerState,
  NotificationAlert,
  NotificationAnimStyle,
  PermissionChecklistState,
  PriorityFilter,
  ScreenRecordingState,
  StopwatchState,
  TimerState,
} from '../types/nexus';
import {
  DESIGN_PRESET_CONFIGS,
  GLASS_THEME_CONFIGS,
  GLOW_SWATCHES,
  SAMPLE_TRACKS,
  SUPPORTED_APPS,
} from '../data/presets';
import {
  GlassCard,
  GlassChip,
  GlassPanelHeader,
  GlassSlider,
  GlassSwitch,
  GlassToggleRow,
} from './GlassUI';

function formatSec(sec: number): string {
  const s = Math.max(0, Math.floor(sec));
  const m = Math.floor(s / 60);
  const rem = s % 60;
  return `${String(m).padStart(2, '0')}:${String(rem).padStart(2, '0')}`;
}

function formatMs(ms: number): string {
  const totalSec = Math.floor(ms / 1000);
  const m = Math.floor(totalSec / 60);
  const s = totalSec % 60;
  const tenths = Math.floor((ms % 1000) / 100);
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}.${tenths}`;
}

function formatRelTime(ts: number): string {
  const diff = Math.max(0, Date.now() - ts);
  if (diff < 60_000) return 'Just now';
  if (diff < 3_600_000) return `${Math.floor(diff / 60_000)}m ago`;
  return new Date(ts).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

/* 1. Notification Settings & Recent Notifications Panel */
export const NotificationsPanel: React.FC<{
  settings: IslandSettings;
  notificationHistory: NotificationAlert[];
  onUpdate: (patch: Partial<IslandSettings>) => void;
  onTriggerNotification: (pkg: string) => void;
  onOpenNotificationCenter: () => void;
  onDismissSingle: (id: string) => void;
  onClearAllDismissible: () => void;
}> = ({
  settings,
  notificationHistory,
  onUpdate,
  onTriggerNotification,
  onOpenNotificationCenter,
  onDismissSingle,
  onClearAllDismissible,
}) => {
  const accentHex = settings.glowColor || '#38BDF8';
  const toggleApp = (pkg: string) => {
    const exists = settings.enabledApps.includes(pkg);
    const next = exists
      ? settings.enabledApps.filter((p) => p !== pkg)
      : [...settings.enabledApps, pkg];
    onUpdate({ enabledApps: next });
  };

  const hasClearable = notificationHistory.some((n) => n.isClearable);

  return (
    <div className="space-y-6">
      <GlassPanelHeader
        title="Notifications & Liquid Center"
        subtitle="Configure NotificationListenerService filtering, preview banners, and synced notification history"
      />

      <GlassCard accentHex={accentHex} className="p-5 divide-y divide-white/10">
        <GlassSlider
          label="Pop-up Display Duration"
          valueLabel={`${settings.notificationDuration}s`}
          min={2}
          max={12}
          step={1}
          value={settings.notificationDuration}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ notificationDuration: v })}
        />
        <GlassToggleRow
          title="Show Floating Notification Preview"
          description="Pop up Liquid Glass alert above Samsung cutout when new messages arrive"
          checked={settings.showNotificationPreview}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ showNotificationPreview: v })}
        />
        <GlassToggleRow
          title="Hide Message Content"
          description="Show sender app name only inside Dynamic Island until opened"
          checked={settings.hideNotificationContent}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ hideNotificationContent: v })}
        />
        <GlassToggleRow
          title="Icon-Only Mini Mode"
          description="Display compact app badge without sender name in mini capsule"
          checked={settings.iconOnlyMode}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ iconOnlyMode: v })}
        />
        <div className="py-3 space-y-2">
          <p className="text-xs font-medium text-slate-300/80">
            Pop-up Animation Style
          </p>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
            {(
              [
                ['SPRING_MORPH', 'Spring Morph'],
                ['FADE_SLIDE', 'Fade & Slide'],
                ['GLOW_PULSE', 'Liquid Glow Pulse'],
              ] as Array<[NotificationAnimStyle, string]>
            ).map(([key, label]) => (
              <GlassChip
                key={key}
                label={label}
                selected={settings.notificationAnimStyle === key}
                onClick={() => onUpdate({ notificationAnimStyle: key })}
                accentHex={accentHex}
              />
            ))}
          </div>
        </div>
        <div className="py-3 text-xs text-slate-300/75 leading-relaxed">
          Non-destructive guarantee: NEXUS LIQUID never deletes notifications automatically. Every
          original alert remains preserved in Samsung&apos;s Notification Panel unless you clear it
          manually inside the Liquid Glass Notification Center.
        </div>
      </GlassCard>

      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <p className="text-sm font-semibold text-white">Notification Priority Filter</p>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
          {(
            [
              ['ALL', 'All Notifications'],
              ['HIGH_AND_DEFAULT', 'Default & High'],
              ['IMPORTANT_ONLY', 'Urgent / High Only'],
            ] as Array<[PriorityFilter, string]>
          ).map(([key, label]) => (
            <GlassChip
              key={key}
              label={label}
              selected={settings.priorityFilter === key}
              onClick={() => onUpdate({ priorityFilter: key })}
              accentHex={accentHex}
            />
          ))}
        </div>
      </GlassCard>

      {/* Synced Recent Notifications List */}
      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <p className="text-sm font-semibold text-white">
              Recent Notifications ({notificationHistory.length})
            </p>
            <p className="text-xs text-slate-300/75">
              Synced from Samsung panel without modifying SystemUI
            </p>
          </div>
          <div className="flex items-center gap-2">
            {hasClearable && (
              <button
                type="button"
                onClick={onClearAllDismissible}
                className="px-2.5 py-1.5 rounded-xl border border-red-400/35 bg-red-500/15 text-red-300 hover:bg-red-500/25 text-xs font-medium cursor-pointer"
              >
                Clear All
              </button>
            )}
            <button
              type="button"
              onClick={onOpenNotificationCenter}
              style={{
                backgroundColor: `${accentHex}30`,
                borderColor: `${accentHex}75`,
              }}
              className="px-3 py-1.5 rounded-xl border text-white text-xs font-semibold cursor-pointer hover:opacity-90"
            >
              Open Center Overlay
            </button>
          </div>
        </div>

        {notificationHistory.length === 0 ? (
          <p className="text-xs text-slate-300/65 py-4 text-center">
            No active notifications. Trigger an app alert below to inspect Liquid Glass grouping.
          </p>
        ) : (
          <div className="space-y-2">
            {notificationHistory.slice(0, 8).map((item) => (
              <div
                key={item.id}
                className="flex items-center justify-between gap-3 rounded-2xl glass-subcard px-3.5 py-2.5"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className="w-7 h-7 rounded-xl flex items-center justify-center text-[10px] font-bold text-white shrink-0"
                    style={{ backgroundColor: item.accentColor }}
                  >
                    {item.shortLabel}
                  </span>
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <p className="text-xs font-semibold text-white truncate">
                        {settings.hideNotificationContent ? item.appName : item.senderName}
                      </p>
                      <span className="text-[10px] text-slate-400 tabular-nums">
                        {formatRelTime(item.timestamp)}
                      </span>
                    </div>
                    <p className="text-xs text-slate-300/75 truncate">
                      {settings.hideNotificationContent
                        ? 'Preview hidden by Privacy mode'
                        : item.messageBody}
                    </p>
                  </div>
                </div>
                {item.isClearable ? (
                  <button
                    type="button"
                    onClick={() => onDismissSingle(item.id)}
                    aria-label="Remove notification"
                    className="p-1.5 rounded-xl text-red-300 hover:bg-red-500/15 shrink-0 cursor-pointer"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                ) : (
                  <span className="text-[10px] text-slate-400 shrink-0">Ongoing</span>
                )}
              </div>
            ))}
          </div>
        )}
      </GlassCard>

      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <p className="text-sm font-semibold text-white">Per-App Notification Rules</p>
        <div className="divide-y divide-white/10">
          {SUPPORTED_APPS.map((app) => {
            const enabled = settings.enabledApps.includes(app.packageName);
            return (
              <div key={app.packageName} className="flex items-center justify-between py-3 gap-3">
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className="w-8 h-8 rounded-xl flex items-center justify-center text-[11px] font-bold text-white shrink-0"
                    style={{ backgroundColor: app.accentColor }}
                  >
                    {app.shortLabel}
                  </span>
                  <div className="min-w-0">
                    <p className="text-sm font-medium text-white truncate">{app.name}</p>
                    <p className="text-xs font-mono text-slate-400 truncate">{app.packageName}</p>
                  </div>
                </div>
                <div className="flex items-center gap-2.5 shrink-0">
                  <button
                    type="button"
                    disabled={!enabled || !settings.isServiceEnabled}
                    onClick={() => onTriggerNotification(app.packageName)}
                    className="px-2.5 py-1.5 rounded-xl text-xs font-medium glass-subcard text-white hover:bg-white/14 disabled:opacity-35 transition-colors cursor-pointer"
                  >
                    Test
                  </button>
                  <GlassSwitch
                    checked={enabled}
                    onChange={() => toggleApp(app.packageName)}
                    accentHex={accentHex}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </GlassCard>
    </div>
  );
};

/* 2. Music Player Panel */
export const MusicPlayerPanel: React.FC<{
  media: MediaPlayerState;
  onToggleActive: (active: boolean) => void;
  onTogglePlay: () => void;
  onNext: () => void;
  onPrev: () => void;
  onSelectTrack: (idx: number) => void;
  onSeek: (sec: number) => void;
  onChangeOutput: (device: string) => void;
  onToggleSound: () => void;
  onBack: () => void;
}> = ({
  media,
  onToggleActive,
  onTogglePlay,
  onNext,
  onPrev,
  onSelectTrack,
  onSeek,
  onChangeOutput,
  onToggleSound,
  onBack,
}) => {
  const track = SAMPLE_TRACKS[media.trackIndex] ?? SAMPLE_TRACKS[0];
  const outputs = ['Galaxy Buds3 Pro', 'Galaxy Speaker', 'USB-C Hi-Res DAC'];

  return (
    <div className="space-y-6">
      <GlassPanelHeader
        title="Music Player & MediaSession"
        subtitle="Real-time playback sync with Spotify, YouTube Music & Bluetooth output routing"
        onBack={onBack}
      />

      <GlassCard accentHex={track.accentColor} className="p-5 space-y-5">
        <GlassToggleRow
          title="Active MediaSession Binding"
          description="Show current track & live equalizer inside Dynamic Island"
          checked={media.isActive}
          accentHex={track.accentColor}
          onChange={onToggleActive}
        />

        <div className="flex items-center justify-between gap-4 pt-3 border-t border-white/10">
          <div className="min-w-0">
            <p className="text-base font-display font-semibold text-white truncate">
              {track.title}
            </p>
            <p className="text-xs text-slate-300/75 truncate">{track.artist}</p>
          </div>
          <button
            type="button"
            onClick={onToggleSound}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl glass-subcard text-xs font-medium text-white hover:bg-white/14 transition-colors cursor-pointer"
          >
            {media.soundEnabled ? (
              <Volume2 className="w-3.5 h-3.5 text-sky-400" />
            ) : (
              <VolumeX className="w-3.5 h-3.5 text-slate-400" />
            )}
            <span>{media.soundEnabled ? 'Web Audio On' : 'Muted'}</span>
          </button>
        </div>

        <GlassSlider
          label="Track Scrubber"
          valueLabel={`${formatSec(media.positionSec)} / ${formatSec(track.durationSec)}`}
          min={0}
          max={track.durationSec}
          step={1}
          value={media.positionSec}
          accentHex={track.accentColor}
          onChange={onSeek}
        />

        <div className="flex items-center justify-center gap-4">
          <button
            type="button"
            onClick={onPrev}
            aria-label="Previous"
            className="p-3 rounded-2xl glass-subcard text-white hover:bg-white/14 cursor-pointer"
          >
            <SkipBack className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={onTogglePlay}
            style={{
              backgroundColor: `${track.accentColor}52`,
              borderColor: `${track.accentColor}99`,
            }}
            className="px-6 py-2.5 rounded-2xl border text-white font-medium text-sm flex items-center gap-2 transition-opacity hover:opacity-90 cursor-pointer"
          >
            {media.isPlaying ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
            <span>{media.isPlaying ? 'Pause' : 'Play'}</span>
          </button>
          <button
            type="button"
            onClick={onNext}
            aria-label="Next"
            className="p-3 rounded-2xl glass-subcard text-white hover:bg-white/14 cursor-pointer"
          >
            <SkipForward className="w-4 h-4" />
          </button>
        </div>

        <div className="pt-3 border-t border-white/10 space-y-2">
          <p className="text-xs font-medium text-slate-300/80 flex items-center gap-1.5">
            <Headphones className="w-3.5 h-3.5" />
            Audio Output Device
          </p>
          <div className="flex flex-wrap gap-2">
            {outputs.map((device) => (
              <GlassChip
                key={device}
                label={device}
                selected={media.audioOutputDevice === device}
                onClick={() => onChangeOutput(device)}
                accentHex={track.accentColor}
              />
            ))}
          </div>
        </div>
      </GlassCard>

      <GlassCard accentHex={track.accentColor} className="p-5 space-y-2.5">
        <p className="text-sm font-semibold text-white">
          Switch Simulated MediaSession Source
        </p>
        {SAMPLE_TRACKS.map((t, idx) => (
          <button
            key={t.id}
            type="button"
            onClick={() => onSelectTrack(idx)}
            className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-2xl border text-left transition-colors cursor-pointer ${
              media.trackIndex === idx
                ? 'border-sky-400/70 bg-sky-400/18'
                : 'border-white/12 bg-white/5 hover:bg-white/10'
            }`}
          >
            <div>
              <p className="text-sm font-medium text-white">{t.title}</p>
              <p className="text-xs text-slate-300/75">{t.artist}</p>
            </div>
            <span className="text-xs font-mono text-slate-300 tabular-nums">
              {formatSec(t.durationSec)}
            </span>
          </button>
        ))}
      </GlassCard>
    </div>
  );
};

/* 3. Live Activities Panel */
export const LiveActivitiesPanel: React.FC<{
  recording: ScreenRecordingState;
  timer: TimerState;
  stopwatch: StopwatchState;
  battery: BatteryState;
  audioActive: boolean;
  onStartRecording: () => void;
  onStopRecording: () => void;
  onStartTimer: (seconds: number, label: string) => void;
  onToggleTimerPause: () => void;
  onStopTimer: () => void;
  onToggleStopwatch: () => void;
  onResetStopwatch: () => void;
  onUpdateBattery: (level: number, charging: boolean, triggerBanner: boolean) => void;
  onToggleAudioActive: (active: boolean) => void;
  onBack: () => void;
}> = ({
  recording,
  timer,
  stopwatch,
  battery,
  audioActive,
  onStartRecording,
  onStopRecording,
  onStartTimer,
  onToggleTimerPause,
  onStopTimer,
  onToggleStopwatch,
  onResetStopwatch,
  onUpdateBattery,
  onToggleAudioActive,
  onBack,
}) => (
  <div className="space-y-6">
    <GlassPanelHeader
      title="Live Activities"
      subtitle="Control Screen Recording, Countdown Timer, Stopwatch, Battery & Audio indicators"
      onBack={onBack}
    />

    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
      <GlassCard accentHex="#EF4444" className="p-5 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Video className="w-4 h-4 text-red-400" />
            <h3 className="text-sm font-display font-semibold text-white">Screen Recording</h3>
          </div>
          <span className="text-xs font-mono tabular-nums text-slate-300">
            {recording.isRecording ? formatSec(recording.elapsedSec) : 'Idle'}
          </span>
        </div>
        <p className="text-xs text-slate-300/75">
          Detects Samsung One UI Screen Recorder automatically with red dot and elapsed counter.
        </p>
        <button
          type="button"
          onClick={recording.isRecording ? onStopRecording : onStartRecording}
          className={`w-full py-2.5 px-4 rounded-2xl border text-xs font-semibold transition-colors cursor-pointer ${
            recording.isRecording
              ? 'border-red-400/50 bg-red-500/20 text-red-200 hover:bg-red-500/30'
              : 'border-white/25 bg-white/14 text-white hover:bg-white/20'
          }`}
        >
          {recording.isRecording ? 'Stop Screen Recording' : 'Start Screen Recording'}
        </button>
      </GlassCard>

      <GlassCard accentHex="#F59E0B" className="p-5 space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-display font-semibold text-white">Countdown Timer</h3>
          <span className="text-sm font-mono font-semibold text-amber-300 tabular-nums">
            {timer.isActive ? formatSec(timer.remainingSec) : '00:00'}
          </span>
        </div>
        <div className="flex flex-wrap gap-2">
          <GlassChip label="15s Demo" selected={false} onClick={() => onStartTimer(15, '15s Demo')} accentHex="#F59E0B" />
          <GlassChip label="1m Timer" selected={false} onClick={() => onStartTimer(60, '1m Timer')} accentHex="#F59E0B" />
          <GlassChip label="5m Focus" selected={false} onClick={() => onStartTimer(300, '5m Focus')} accentHex="#F59E0B" />
        </div>
        {timer.isActive && (
          <div className="flex gap-2">
            {!timer.isFinished && (
              <button
                type="button"
                onClick={onToggleTimerPause}
                className="flex-1 py-2 rounded-2xl border border-amber-400/50 bg-amber-500/25 text-white text-xs font-semibold cursor-pointer"
              >
                {timer.isPaused ? 'Resume' : 'Pause'}
              </button>
            )}
            <button
              type="button"
              onClick={onStopTimer}
              className="flex-1 py-2 rounded-2xl glass-subcard text-white text-xs font-semibold cursor-pointer"
            >
              Stop
            </button>
          </div>
        )}
      </GlassCard>

      <GlassCard accentHex="#38BDF8" className="p-5 space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-display font-semibold text-white">Stopwatch</h3>
          <span className="text-sm font-mono font-semibold text-sky-300 tabular-nums">
            {formatMs(stopwatch.elapsedMs)}
          </span>
        </div>
        <div className="flex gap-2">
          <button
            type="button"
            onClick={onToggleStopwatch}
            className="flex-1 py-2.5 px-3 rounded-2xl border border-sky-400/50 bg-sky-500/30 text-white text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            {stopwatch.isRunning ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />}
            <span>{stopwatch.isRunning ? 'Pause' : stopwatch.isActive ? 'Resume' : 'Start'}</span>
          </button>
          {stopwatch.isActive && (
            <button
              type="button"
              onClick={onResetStopwatch}
              className="py-2.5 px-3 rounded-2xl glass-subcard text-white text-xs font-semibold flex items-center gap-1 cursor-pointer"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Reset</span>
            </button>
          )}
        </div>
      </GlassCard>

      <GlassCard accentHex="#22C55E" className="p-5 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BatteryCharging className="w-4 h-4 text-emerald-400" />
            <h3 className="text-sm font-display font-semibold text-white">Battery & Audio</h3>
          </div>
          <span className="text-xs font-mono font-semibold text-emerald-300 tabular-nums">
            {battery.levelPercent}%
          </span>
        </div>
        <GlassSlider
          label="Simulated Battery Level"
          valueLabel={`${battery.levelPercent}%`}
          min={10}
          max={100}
          step={1}
          value={battery.levelPercent}
          accentHex="#22C55E"
          onChange={(v) => onUpdateBattery(v, battery.isCharging, false)}
        />
        <div className="flex gap-2">
          <button
            type="button"
            onClick={() => onUpdateBattery(battery.levelPercent, true, true)}
            className="flex-1 py-2 px-3 rounded-2xl border border-emerald-400/40 bg-emerald-500/20 text-emerald-200 text-xs font-semibold cursor-pointer"
          >
            Trigger Charging Banner
          </button>
          <GlassChip
            label={audioActive ? 'Audio On' : 'Audio Pill'}
            selected={audioActive}
            onClick={() => onToggleAudioActive(!audioActive)}
            accentHex="#38BDF8"
          />
        </div>
      </GlassCard>
    </div>
  </div>
);

/* 4. Appearance Panel (Exact 5 Liquid Glass Themes + 4 Design Presets + Quick Glass Controls) */
export const AppearancePanel: React.FC<{
  settings: IslandSettings;
  onUpdate: (patch: Partial<IslandSettings>) => void;
  onApplyPreset: (preset: DesignPreset) => void;
  onApplyGlassTheme: (theme: GlassThemeMode) => void;
  onOpenCustomizer: () => void;
}> = ({
  settings,
  onUpdate,
  onApplyPreset,
  onApplyGlassTheme,
  onOpenCustomizer,
}) => {
  const accentHex = settings.glowColor || '#38BDF8';
  return (
    <div className="space-y-6">
      <GlassPanelHeader
        title="Appearance & Liquid Themes"
        subtitle="5 atmospheric Liquid Glass themes style both Dynamic Island and the entire workspace"
      />

      {/* Exact 5 Liquid Glass Themes */}
      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <p className="text-sm font-semibold text-white">
          Liquid Glass Themes (Island + Full Workspace)
        </p>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {(Object.keys(GLASS_THEME_CONFIGS) as GlassThemeMode[]).map((themeKey) => {
            const item = GLASS_THEME_CONFIGS[themeKey];
            const active = settings.glassTheme === themeKey;
            return (
              <button
                key={themeKey}
                type="button"
                onClick={() => onApplyGlassTheme(themeKey)}
                style={
                  active
                    ? {
                        borderColor: item.accentHex,
                        background: `linear-gradient(145deg, ${item.accentHex}2A, rgba(255,255,255,0.06))`,
                        boxShadow: `0 0 24px -8px ${item.accentHex}85`,
                      }
                    : undefined
                }
                className={`p-3.5 rounded-2xl border text-left transition-all cursor-pointer ${
                  active ? '' : 'border-white/14 bg-white/5 hover:border-white/30'
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2.5 min-w-0">
                    <span
                      className="w-6 h-6 rounded-full border border-white/50 shrink-0"
                      style={{ background: item.swatchGradient }}
                    />
                    <span className="text-xs font-semibold text-white truncate">
                      {item.label}
                    </span>
                  </div>
                  {active && (
                    <Check className="w-4 h-4 shrink-0" style={{ color: item.accentHex }} />
                  )}
                </div>
                <p className="text-[11px] text-slate-300/75 mt-1.5 line-clamp-2">
                  {item.subtitle}
                </p>
              </button>
            );
          })}
        </div>
      </GlassCard>

      {/* 4 Design Presets */}
      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <p className="text-sm font-semibold text-white">
          Dynamic Island Design Presets
        </p>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {(Object.keys(DESIGN_PRESET_CONFIGS) as DesignPreset[]).map((key) => {
            const item = DESIGN_PRESET_CONFIGS[key];
            const active = settings.designPreset === key;
            return (
              <button
                key={key}
                type="button"
                onClick={() => onApplyPreset(key)}
                style={
                  active
                    ? {
                        borderColor: accentHex,
                        backgroundColor: `${accentHex}22`,
                      }
                    : undefined
                }
                className={`p-3.5 rounded-2xl border text-left transition-colors cursor-pointer ${
                  active ? '' : 'border-white/14 bg-white/5 hover:border-white/30'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="text-sm font-semibold text-white">{item.label}</span>
                  {active && <Check className="w-4 h-4" style={{ color: accentHex }} />}
                </div>
                <p className="text-xs text-slate-300/75 mt-1">{item.description}</p>
              </button>
            );
          })}
        </div>
      </GlassCard>

      {/* Quick Glass Controls & Accent Palette */}
      <GlassCard accentHex={accentHex} className="p-5 space-y-3">
        <GlassSlider
          label="Background Transparency"
          valueLabel={`${Math.round(settings.backgroundAlpha * 100)}%`}
          min={0.35}
          max={0.98}
          step={0.02}
          value={settings.backgroundAlpha}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ backgroundAlpha: v })}
        />
        <GlassSlider
          label="Frosted Blur Intensity"
          valueLabel={`${settings.blurIntensity} px`}
          min={0}
          max={36}
          step={1}
          value={settings.blurIntensity}
          accentHex={accentHex}
          onChange={(v) =>
            onUpdate({
              blurIntensity: v,
              miniBlur: Math.round(v * 0.85),
              expandedBlur: Math.min(36, v + 4),
            })
          }
        />
        <GlassSlider
          label="Border Intensity"
          valueLabel={`${Math.round(settings.borderIntensity * 100)}%`}
          min={0.25}
          max={1.25}
          step={0.05}
          value={settings.borderIntensity}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ borderIntensity: v })}
        />
        <GlassSlider
          label="Glow Diffusion Strength"
          valueLabel={`${Math.round(settings.glowIntensity * 100)}%`}
          min={0}
          max={1}
          step={0.05}
          value={settings.glowIntensity}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ glowIntensity: v })}
        />
        <GlassToggleRow
          title="Adaptive App-Tinted Glow"
          description="Tint glass border glow automatically to WhatsApp, Instagram, Spotify, etc."
          checked={settings.adaptiveGlowFromApp}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ adaptiveGlowFromApp: v })}
        />
        <div className="pt-2 space-y-2">
          <div className="flex items-center justify-between">
            <p className="text-xs font-medium text-slate-300/80">Accent Glow Color</p>
            <input
              type="color"
              aria-label="Accent Glow Color"
              value={settings.glowColor}
              onChange={(e) => onUpdate({ glowColor: e.target.value })}
              className="w-8 h-7 rounded bg-transparent border-0 cursor-pointer"
            />
          </div>
          <div className="flex flex-wrap gap-2.5">
            {GLOW_SWATCHES.map((swatch) => (
              <button
                key={swatch.hex}
                type="button"
                onClick={() => onUpdate({ glowColor: swatch.hex })}
                aria-label={swatch.label}
                className={`w-8 h-8 rounded-full border-2 transition-transform cursor-pointer ${
                  settings.glowColor.toLowerCase() === swatch.hex.toLowerCase()
                    ? 'border-white scale-110'
                    : 'border-transparent'
                }`}
                style={{ backgroundColor: swatch.hex }}
              />
            ))}
          </div>
        </div>

        <div className="pt-3 border-t border-white/10">
          <button
            type="button"
            onClick={onOpenCustomizer}
            style={{
              backgroundColor: `${accentHex}44`,
              borderColor: `${accentHex}99`,
            }}
            className="w-full py-2.5 px-4 rounded-2xl border text-white text-xs font-semibold flex items-center justify-center gap-2 hover:opacity-90 transition-opacity cursor-pointer"
          >
            <Sparkles className="w-3.5 h-3.5" />
            <span>Open Full A–F Island Customizer</span>
          </button>
        </div>
      </GlassCard>
    </div>
  );
};

/* 5. Settings Hub Panel */
export const SettingsHubPanel: React.FC<{
  settings: IslandSettings;
  permissions: PermissionChecklistState;
  onUpdate: (patch: Partial<IslandSettings>) => void;
  onNavigate: (tab: DashboardTab) => void;
}> = ({ settings, permissions, onUpdate, onNavigate }) => {
  const accentHex = settings.glowColor || '#38BDF8';
  const allPermsOk =
    permissions.overlayGranted &&
    permissions.notificationAccessGranted &&
    permissions.postNotificationsGranted;

  const links: Array<{
    tab: DashboardTab;
    title: string;
    subtitle: string;
    icon: React.ReactNode;
    accentHex: string;
  }> = [
    {
      tab: 'permissions',
      title: 'Permissions & Android Setup',
      subtitle: allPermsOk
        ? 'Overlay, Notification Access & Battery optimization verified'
        : 'Action required: Review Android permission checklist',
      icon: <ShieldCheck className="w-5 h-5" />,
      accentHex: allPermsOk ? '#10B981' : '#F43F5E',
    },
    {
      tab: 'privacy',
      title: 'Privacy & Samsung Notification Safety',
      subtitle: '100% on-device · Brief Pop-up guide · Samsung shade preserved',
      icon: <Lock className="w-5 h-5" />,
      accentHex: '#22D3EE',
    },
    {
      tab: 'music',
      title: 'Music Player Controller',
      subtitle: 'Spotify, YouTube Music & Web Audio MediaSession simulator',
      icon: <Music className="w-5 h-5" />,
      accentHex: '#22C55E',
    },
    {
      tab: 'live',
      title: 'Live Activities Manager',
      subtitle: 'Screen Recording, Timer, Stopwatch, Battery & Audio status',
      icon: <Timer className="w-5 h-5" />,
      accentHex: '#F59E0B',
    },
    {
      tab: 'about',
      title: 'Compatibility, Help & App Info',
      subtitle: 'Samsung Galaxy A & S One UI notes + Android API limits',
      icon: <Info className="w-5 h-5" />,
      accentHex: '#94A3B8',
    },
    {
      tab: 'source',
      title: 'Android Studio Source & GitHub APK CI',
      subtitle: 'Inspect Kotlin / Jetpack Compose files, GitHub Sync guide & ZIP',
      icon: <Code2 className="w-5 h-5" />,
      accentHex: '#38BDF8',
    },
  ];

  return (
    <div className="space-y-6">
      <GlassPanelHeader
        title="Settings, Permissions & Help"
        subtitle="Manage Android permissions, Samsung One UI compatibility, privacy, and APK build"
      />

      <GlassCard accentHex={accentHex} className="p-5">
        <GlassToggleRow
          title="Auto-Start on Galaxy Boot"
          description="Automatically restore DynamicIslandService when Samsung restarts"
          checked={settings.autoStartOnBoot}
          accentHex={accentHex}
          onChange={(v) => onUpdate({ autoStartOnBoot: v })}
        />
      </GlassCard>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
        {links.map((item) => (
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

/* 6. Privacy Panel */
export const PrivacyPanel: React.FC<{
  settings: IslandSettings;
  onUpdate: (patch: Partial<IslandSettings>) => void;
  onBack: () => void;
}> = ({ settings, onUpdate, onBack }) => (
  <div className="space-y-6">
    <GlassPanelHeader
      title="Privacy & Samsung Pop-up Control"
      subtitle="Zero cloud transmission — all notification processing stays strictly on-device"
      onBack={onBack}
    />

    <GlassCard className="p-5 divide-y divide-white/10">
      <GlassToggleRow
        title="Hide Message Content"
        description="Redact sender text and avatar inside pop-ups and Notification Center until opened"
        checked={settings.hideNotificationContent}
        accentHex={settings.glowColor}
        onChange={(v) => onUpdate({ hideNotificationContent: v })}
      />
      <div className="py-3 text-xs text-slate-300/80 leading-relaxed">
        Original notifications remain intact in Samsung&apos;s Notification Panel and Quick Settings.
        Notifications are only dismissed if you explicitly tap Remove or Clear All inside the
        Liquid Glass Notification Center.
      </div>
    </GlassCard>

    <GlassCard className="p-5 space-y-3">
      <h3 className="text-sm font-display font-semibold text-white">
        Avoiding Duplicate Heads-Up Pop-ups on Samsung One UI
      </h3>
      <p className="text-xs text-slate-300/80 leading-relaxed">
        Keep system notifications enabled so your Samsung Notification Panel history stays complete,
        while turning off duplicate floating heads-up banners:
      </p>
      <ol className="text-xs text-slate-300/80 space-y-1.5 list-decimal list-inside">
        <li>Open Samsung Settings → Notifications → Notification pop-up style.</li>
        <li>Disable Brief pop-ups / Edge lighting for apps handled by NEXUS LIQUID.</li>
        <li>Do not disable app notifications globally — Quick Settings and history stay 100% intact.</li>
      </ol>
    </GlassCard>
  </div>
);

/* 7. Permissions Panel */
export const PermissionsPanel: React.FC<{
  permissions: PermissionChecklistState;
  onToggleSimPermission: (key: keyof PermissionChecklistState) => void;
  onBack: () => void;
}> = ({ permissions, onToggleSimPermission, onBack }) => {
  const rows: Array<{
    key: keyof PermissionChecklistState;
    title: string;
    api: string;
    detail: string;
  }> = [
    {
      key: 'overlayGranted',
      title: 'Display Over Other Apps',
      api: 'SYSTEM_ALERT_WINDOW',
      detail: 'Renders the floating Liquid Glass capsule above One UI status bar and apps.',
    },
    {
      key: 'notificationAccessGranted',
      title: 'Notification Access',
      api: 'BIND_NOTIFICATION_LISTENER_SERVICE',
      detail: 'Allows NexusNotificationListener & MediaSessionManager to read alerts and active music locally.',
    },
    {
      key: 'postNotificationsGranted',
      title: 'Post Notifications (Android 13+)',
      api: 'POST_NOTIFICATIONS',
      detail: 'Required on Android 13–15 for the compliant Foreground Service notification.',
    },
    {
      key: 'batteryUnrestricted',
      title: 'Samsung Battery Unrestricted',
      api: 'One UI Device Care',
      detail: 'Prevents One UI from sleeping DynamicIslandService in the background.',
    },
  ];

  return (
    <div className="space-y-6">
      <GlassPanelHeader
        title="Permissions Guide"
        subtitle="Minimal required permissions only — no Accessibility Service and no Root access"
        onBack={onBack}
      />

      <div className="space-y-3">
        {rows.map((row) => {
          const granted = permissions[row.key];
          return (
            <GlassCard
              key={row.key}
              accentHex={granted ? '#10B981' : '#F59E0B'}
              className="p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
            >
              <div className="space-y-1">
                <div className="flex items-center gap-2 flex-wrap">
                  <Shield className={`w-4 h-4 ${granted ? 'text-emerald-400' : 'text-amber-400'}`} />
                  <p className="text-sm font-semibold text-white">{row.title}</p>
                  <span className="text-xs font-mono text-slate-400">{row.api}</span>
                </div>
                <p className="text-xs text-slate-300/75">{row.detail}</p>
              </div>
              <button
                type="button"
                onClick={() => onToggleSimPermission(row.key)}
                className={`px-3.5 py-2 rounded-2xl border text-xs font-semibold shrink-0 transition-colors cursor-pointer ${
                  granted
                    ? 'border-emerald-400/40 bg-emerald-500/20 text-emerald-200'
                    : 'border-amber-400/50 bg-amber-500/25 text-amber-100'
                }`}
              >
                {granted ? 'Granted' : 'Grant Access'}
              </button>
            </GlassCard>
          );
        })}
      </div>
    </div>
  );
};

/* 8. About & Samsung One UI Compatibility Panel */
export const AboutPanel: React.FC<{ onBack: () => void }> = ({ onBack }) => (
  <div className="space-y-6">
    <GlassPanelHeader
      title="About & Samsung One UI"
      subtitle="Engineering architecture, Galaxy A/S optimizations, and Android API boundaries"
      onBack={onBack}
    />

    <GlassCard className="p-5 space-y-3">
      <h3 className="text-sm font-display font-semibold text-white">
        Samsung Galaxy A & S Series Optimization
      </h3>
      <ul className="text-xs text-slate-300/80 space-y-2 list-disc list-inside leading-relaxed">
        <li>
          Uses <code className="font-mono text-sky-300">LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS</code> (API 30+) and{' '}
          <code className="font-mono text-sky-300">SHORT_EDGES</code> (API 28+) so the capsule centers cleanly around
          Infinity-O punch-hole cameras.
        </li>
        <li>
          Maintains <code className="font-mono text-sky-300">FLAG_NOT_FOCUSABLE</code> &{' '}
          <code className="font-mono text-sky-300">FLAG_NOT_TOUCH_MODAL</code> in the top bar zone so One UI
          navigation gestures and keyboards are never obstructed.
        </li>
        <li>
          Applies native hardware-accelerated <code className="font-mono text-sky-300">RenderEffect.createBlurEffect</code>{' '}
          on Android 12+ (One UI 4+) with translucent gradient fallback on Android 8–11 (API 26–30).
        </li>
      </ul>
    </GlassCard>

    <GlassCard className="p-5 space-y-3">
      <h3 className="text-sm font-display font-semibold text-white">
        Honest Android Platform Boundaries
      </h3>
      <ul className="text-xs text-slate-300/80 space-y-2 list-disc list-inside leading-relaxed">
        <li>
          <strong>Non-Destructive Notification Center:</strong> NEXUS LIQUID mirrors active
          notifications into a Liquid Glass Notification Center without altering Samsung SystemUI,
          Quick Settings, or notification history.
        </li>
        <li>
          <strong>APK Binary Compilation via GitHub Sync:</strong> Push directly from AI Studio to
          GitHub (using root <code className="font-mono text-sky-300">.github/workflows/android-apk.yml</code>) or
          export the standalone Android Studio <code className="font-mono text-sky-300">.zip</code> to
          build signed/debug APKs cleanly.
        </li>
        <li>
          <strong>Screen Recording Stop Control:</strong> Android only allows stopping a third-party screen
          recording if the system recorder notification attaches a stop <code className="font-mono text-sky-300">PendingIntent</code>. Otherwise
          NEXUS LIQUID shows the live duration and guides you to Quick Panel.
        </li>
      </ul>
    </GlassCard>
  </div>
);
