import React, { useMemo, useRef, useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import {
  BatteryCharging,
  Bell,
  Bluetooth,
  Headphones,
  Layers,
  Music,
  Pause,
  Play,
  SkipBack,
  SkipForward,
  SlidersHorizontal,
  Square,
  Timer,
  Trash2,
  Volume2,
  Wifi,
  X,
} from 'lucide-react';
import {
  BatteryState,
  IslandSettings,
  MediaPlayerState,
  NotificationAlert,
  ScreenRecordingState,
  StopwatchState,
  TimerState,
} from '../types/nexus';
import { SAMPLE_TRACKS, SUPPORTED_APPS } from '../data/presets';

const WALLPAPER_SRC = '/src/assets/images/samsung_wallpaper_1796884397134.jpg';
const ALBUM_ART_SRC = '/src/assets/images/album_cover_midnight_1796884397575.jpg';

interface SamsungSimulatorProps {
  settings: IslandSettings;
  activeNotification: NotificationAlert | null;
  notificationHistory: NotificationAlert[];
  isNotificationCenterOpen: boolean;
  media: MediaPlayerState;
  recording: ScreenRecordingState;
  timer: TimerState;
  stopwatch: StopwatchState;
  battery: BatteryState;
  audioActive: boolean;
  isExpanded: boolean;
  onToggleExpand: () => void;
  onCollapse: () => void;
  onHidePopupOnly: () => void;
  onOpenNotificationCenter: () => void;
  onCloseNotificationCenter: () => void;
  onDismissSingleNotification: (id: string) => void;
  onClearAllDismissible: () => void;
  onTriggerNotification: (packageName: string) => void;
  onToggleMediaPlay: () => void;
  onNextTrack: () => void;
  onPrevTrack: () => void;
  onSeekMedia: (sec: number) => void;
  onToggleTimerPause: () => void;
  onStopTimer: () => void;
  onToggleStopwatch: () => void;
  onResetStopwatch: () => void;
  onStopRecording: () => void;
}

type IslandViewMode =
  | 'notification'
  | 'recording'
  | 'timer'
  | 'stopwatch'
  | 'media'
  | 'battery'
  | 'audio'
  | 'idle';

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

function formatRelativeTime(timestamp: number): string {
  const diff = Math.max(0, Date.now() - timestamp);
  if (diff < 60_000) return 'Just now';
  if (diff < 3_600_000) return `${Math.floor(diff / 60_000)}m ago`;
  return new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

export const SamsungSimulator: React.FC<SamsungSimulatorProps> = ({
  settings,
  activeNotification,
  notificationHistory,
  isNotificationCenterOpen,
  media,
  recording,
  timer,
  stopwatch,
  battery,
  audioActive,
  isExpanded,
  onToggleExpand,
  onCollapse,
  onHidePopupOnly,
  onOpenNotificationCenter,
  onCloseNotificationCenter,
  onDismissSingleNotification,
  onClearAllDismissible,
  onTriggerNotification,
  onToggleMediaPlay,
  onNextTrack,
  onPrevTrack,
  onSeekMedia,
  onToggleTimerPause,
  onStopTimer,
  onToggleStopwatch,
  onResetStopwatch,
  onStopRecording,
}) => {
  const [wallpaperFailed, setWallpaperFailed] = useState(false);
  const [albumFailed, setAlbumFailed] = useState(false);
  const [launchToast, setLaunchToast] = useState<string | null>(null);
  const [showSamsungShade, setShowSamsungShade] = useState(false);
  const clickTimerRef = useRef<number | null>(null);

  const track = SAMPLE_TRACKS[media.trackIndex] ?? SAMPLE_TRACKS[0];
  const now = Date.now();

  const viewMode: IslandViewMode = activeNotification
    ? 'notification'
    : recording.isRecording
    ? 'recording'
    : timer.isActive
    ? 'timer'
    : stopwatch.isActive
    ? 'stopwatch'
    : media.isActive
    ? 'media'
    : battery.showBannerUntil > now
    ? 'battery'
    : audioActive
    ? 'audio'
    : 'idle';

  const resolvedAccent = (() => {
    if (!settings.adaptiveGlowFromApp) return settings.glowColor;
    switch (viewMode) {
      case 'notification':
        return activeNotification?.accentColor ?? settings.glowColor;
      case 'media':
        return track.accentColor;
      case 'recording':
        return '#EF4444';
      case 'timer':
        return '#F59E0B';
      case 'battery':
        return '#22C55E';
      default:
        return settings.glowColor;
    }
  })();

  const hexToRgba = (hex: string, alpha: number) => {
    const clean = hex.replace('#', '');
    if (clean.length !== 6) return `rgba(11, 17, 30, ${alpha})`;
    const r = parseInt(clean.slice(0, 2), 16);
    const g = parseInt(clean.slice(2, 4), 16);
    const b = parseInt(clean.slice(4, 6), 16);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
  };

  const effectiveAlpha = Math.max(
    0.32,
    Math.min(0.96, settings.backgroundAlpha * settings.transparency)
  );

  const surfaceBg = (() => {
    if (settings.designPreset === 'IOS_INSPIRED') {
      return hexToRgba('#050609', Math.max(0.84, effectiveAlpha));
    }
    if (settings.designPreset === 'ULTRA_MINIMAL') {
      return hexToRgba('#090B10', Math.max(0.8, effectiveAlpha));
    }
    return hexToRgba(settings.backgroundColor, effectiveAlpha);
  })();

  const baseWidth = isExpanded
    ? Math.min(324, Math.max(260, settings.expandedWidth))
    : viewMode === 'notification'
    ? Math.min(306, settings.capsuleWidth + 56)
    : viewMode !== 'idle'
    ? Math.min(290, settings.capsuleWidth + 28)
    : settings.capsuleWidth;

  const baseHeight = isExpanded
    ? viewMode === 'media'
      ? Math.max(166, settings.expandedHeight + 16)
      : viewMode === 'notification'
      ? Math.max(activeNotification?.actions.length ? 152 : 128, settings.expandedHeight)
      : Math.max(112, settings.expandedHeight - 22)
    : settings.capsuleHeight;

  const activeBlurPx = isExpanded
    ? Math.round(settings.expandedBlur * settings.frostedStrength)
    : Math.round(settings.miniBlur * settings.frostedStrength);

  const showToast = (msg: string) => {
    setLaunchToast(msg);
    window.setTimeout(() => setLaunchToast(null), 2200);
  };

  const handleCapsuleClick = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (clickTimerRef.current !== null) {
      window.clearTimeout(clickTimerRef.current);
      clickTimerRef.current = null;
      if (viewMode === 'notification' && activeNotification) {
        showToast(`Opening ${activeNotification.appName}`);
        onCollapse();
      } else if (viewMode === 'media') {
        showToast(`Opening ${track.appName}`);
        onCollapse();
      } else {
        onOpenNotificationCenter();
      }
      return;
    }
    clickTimerRef.current = window.setTimeout(() => {
      clickTimerRef.current = null;
      onToggleExpand();
    }, 210);
  };

  // Group active notifications by application packageName for the Custom Liquid Glass Notification Center
  const groupedNotifications = useMemo(() => {
    const groups = new Map<string, NotificationAlert[]>();
    for (const item of notificationHistory) {
      const existing = groups.get(item.packageName) ?? [];
      existing.push(item);
      groups.set(item.packageName, existing);
    }
    return Array.from(groups.entries());
  }, [notificationHistory]);

  const hasClearable = notificationHistory.some((n) => n.isClearable);

  const speedScale = Math.max(
    0.5,
    (isExpanded ? settings.animationSpeed : settings.collapseSpeed) *
      settings.animationIntensity
  );
  const springStiffness =
    (settings.expandStyle === 'SNAPPY' ? 500 : 340) * speedScale;
  const springDamping = Math.round(14 + settings.springDamping * 20);
  const borderRgba = hexToRgba(
    settings.borderColor,
    Math.min(0.95, Math.max(0.08, settings.borderAlpha * settings.borderIntensity))
  );
  const glowHexAlpha = Math.round(Math.max(12, settings.glowIntensity * 95))
    .toString(16)
    .padStart(2, '0');

  return (
    <div className="flex flex-col items-center">
      {/* Samsung Galaxy S24 / One UI Chassis */}
      <div
        className="relative w-[348px] h-[712px] rounded-[46px] p-[10px] bg-gradient-to-b from-slate-700 via-slate-800 to-slate-900 shadow-2xl border border-slate-600/50 select-none"
        onClick={() => {
          if (isExpanded) onCollapse();
        }}
      >
        {/* Inner Display Frame */}
        <div className="relative w-full h-full rounded-[38px] overflow-hidden bg-[#060911] flex flex-col justify-between">
          {/* Wallpaper Layer */}
          {!wallpaperFailed ? (
            <img
              src={WALLPAPER_SRC}
              alt="Samsung One UI Wallpaper"
              referrerPolicy="no-referrer"
              onError={() => setWallpaperFailed(true)}
              className="absolute inset-0 w-full h-full object-cover opacity-90"
            />
          ) : (
            <div className="absolute inset-0 bg-gradient-to-b from-[#0C172B] via-[#080D1A] to-[#05070C]" />
          )}
          <div className="absolute inset-0 bg-gradient-to-b from-black/35 via-transparent to-black/55 pointer-events-none" />

          {/* Samsung One UI Top Status Bar & Infinity-O Punch-Hole */}
          <div className="relative z-10 flex items-center justify-between px-6 pt-3.5 text-[11px] font-medium text-white/90 tabular-nums">
            <span>22:32</span>
            <div
              aria-hidden="true"
              className="w-3.5 h-3.5 rounded-full bg-black ring-1 ring-white/10 shadow-inner"
            />
            <div className="flex items-center gap-1.5">
              <span className="text-[10px] tracking-tight">5G</span>
              <Wifi className="w-3 h-3" />
              <span className="text-[10px] font-semibold">{battery.levelPercent}%</span>
            </div>
          </div>

          {/* Floating Liquid Glass Dynamic Island Overlay */}
          {settings.isServiceEnabled && (
            <div
              className="absolute left-0 right-0 z-30 flex flex-col items-center gap-2 pointer-events-none"
              style={{
                top: `${Math.max(4, settings.offsetY + settings.statusBarMargin)}px`,
                transform: `translateX(${settings.offsetX + settings.punchHoleOffset}px)`,
              }}
            >
              <motion.div
                layout
                initial={false}
                animate={{
                  width: baseWidth,
                  height: baseHeight,
                  borderRadius: isExpanded ? settings.cornerRadius + 6 : settings.cornerRadius,
                }}
                transition={
                  settings.expandStyle === 'SMOOTH_EASE'
                    ? { duration: 0.28 / speedScale, ease: 'easeInOut' }
                    : {
                        type: 'spring',
                        stiffness: springStiffness,
                        damping: springDamping,
                      }
                }
                drag="y"
                dragConstraints={{ top: -60, bottom: 56 }}
                dragElastic={0.2}
                onDragEnd={(_, info) => {
                  if (info.offset.y < -26) {
                    if (viewMode === 'notification') {
                      onHidePopupOnly();
                    }
                    onCollapse();
                  } else if (info.offset.y > 28) {
                    onCollapse();
                    onOpenNotificationCenter();
                  }
                }}
                onClick={handleCapsuleClick}
                style={{
                  background: `linear-gradient(145deg, rgba(255,255,255,${
                    (0.08 + settings.glassStrength * 0.10).toFixed(2)
                  }) 0%, ${surfaceBg} 55%, ${hexToRgba(resolvedAccent, 0.14 * settings.glassStrength)} 100%)`,
                  backdropFilter: `blur(${activeBlurPx}px) saturate(140%)`,
                  WebkitBackdropFilter: `blur(${activeBlurPx}px) saturate(140%)`,
                  border: `1px solid ${borderRgba}`,
                  boxShadow: `0 14px 34px -6px rgba(0,0,0,0.72), 0 0 ${Math.round(
                    10 + 26 * settings.glowIntensity
                  )}px -3px ${resolvedAccent}${glowHexAlpha}, inset 0 1px 0 rgba(255,255,255,${
                    0.12 + settings.glassStrength * 0.26
                  })`,
                }}
                className="pointer-events-auto cursor-pointer overflow-hidden flex items-center justify-center px-3 text-slate-50"
              >
                <AnimatePresence mode="wait">
                  {!isExpanded ? (
                    <motion.div
                      key={`mini-${viewMode}`}
                      initial={{
                        opacity: 0,
                        scale: settings.notificationAnimStyle === 'GLOW_PULSE' ? 0.9 : 0.96,
                        y: settings.notificationAnimStyle === 'FADE_SLIDE' ? -6 : 0,
                      }}
                      animate={{ opacity: 1, scale: 1, y: 0 }}
                      exit={{ opacity: 0, scale: 0.94 }}
                      transition={{ duration: (settings.fadeDuration / 1000) / speedScale }}
                      className="w-full flex items-center justify-between gap-2 overflow-hidden"
                    >
                      {viewMode === 'notification' && activeNotification && (
                        <>
                          <div className="flex items-center gap-2 min-w-0">
                            <span
                              className="w-5 h-5 rounded-full flex items-center justify-center text-[9px] font-bold text-white shrink-0"
                              style={{ backgroundColor: activeNotification.accentColor }}
                            >
                              {activeNotification.shortLabel}
                            </span>
                            {!settings.iconOnlyMode && (
                              <span className="text-[11px] font-semibold truncate">
                                {settings.hideNotificationContent
                                  ? activeNotification.appName
                                  : activeNotification.senderName}
                              </span>
                            )}
                          </div>
                          <span
                            className="w-1.5 h-1.5 rounded-full shrink-0"
                            style={{ backgroundColor: activeNotification.accentColor }}
                          />
                        </>
                      )}

                      {viewMode === 'media' && (
                        <>
                          <div className="flex items-center gap-2 min-w-0">
                            {!albumFailed ? (
                              <img
                                src={ALBUM_ART_SRC}
                                alt={track.title}
                                referrerPolicy="no-referrer"
                                onError={() => setAlbumFailed(true)}
                                className="w-5 h-5 rounded-md object-cover shrink-0"
                              />
                            ) : (
                              <Music className="w-4 h-4 shrink-0" style={{ color: track.accentColor }} />
                            )}
                            <span className="text-[11px] font-medium truncate">{track.title}</span>
                          </div>
                          <div className="flex items-end gap-0.5 h-3 shrink-0">
                            <span
                              className={`w-0.5 h-3 rounded-full ${media.isPlaying ? 'eq-bar-1' : 'h-1'}`}
                              style={{ backgroundColor: track.accentColor }}
                            />
                            <span
                              className={`w-0.5 h-3 rounded-full ${media.isPlaying ? 'eq-bar-2' : 'h-1'}`}
                              style={{ backgroundColor: track.accentColor }}
                            />
                            <span
                              className={`w-0.5 h-3 rounded-full ${media.isPlaying ? 'eq-bar-3' : 'h-1'}`}
                              style={{ backgroundColor: track.accentColor }}
                            />
                          </div>
                        </>
                      )}

                      {viewMode === 'recording' && (
                        <>
                          <div className="flex items-center gap-1.5">
                            <span className="w-2.5 h-2.5 rounded-full bg-red-500" />
                            <span className="text-[11px] font-semibold">REC</span>
                          </div>
                          <span className="text-[11px] font-mono text-red-300 tabular-nums">
                            {formatSec(recording.elapsedSec)}
                          </span>
                        </>
                      )}

                      {viewMode === 'timer' && (
                        <>
                          <div className="flex items-center gap-1.5 min-w-0">
                            <Timer className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                            <span className="text-[11px] truncate">
                              {timer.isFinished ? 'Timer Done' : timer.label}
                            </span>
                          </div>
                          <span className="text-[11px] font-mono font-semibold text-amber-300 tabular-nums shrink-0">
                            {formatSec(timer.remainingSec)}
                          </span>
                        </>
                      )}

                      {viewMode === 'stopwatch' && (
                        <>
                          <div className="flex items-center gap-1.5">
                            <Timer className="w-3.5 h-3.5 text-sky-400" />
                            <span className="text-[11px]">Stopwatch</span>
                          </div>
                          <span className="text-[11px] font-mono font-semibold text-sky-300 tabular-nums">
                            {formatMs(stopwatch.elapsedMs)}
                          </span>
                        </>
                      )}

                      {viewMode === 'battery' && (
                        <>
                          <div className="flex items-center gap-1.5">
                            <BatteryCharging className="w-3.5 h-3.5 text-emerald-400" />
                            <span className="text-[11px]">
                              {battery.isCharging ? 'Fast Charging' : 'Battery'}
                            </span>
                          </div>
                          <span className="text-[11px] font-mono font-semibold text-emerald-300 tabular-nums">
                            {battery.levelPercent}%
                          </span>
                        </>
                      )}

                      {viewMode === 'audio' && (
                        <>
                          <div className="flex items-center gap-1.5">
                            <Volume2 className="w-3.5 h-3.5 text-sky-400" />
                            <span className="text-[11px]">Audio Active</span>
                          </div>
                          <div className="flex items-end gap-0.5 h-3">
                            <span className="w-0.5 h-3 rounded-full bg-sky-400 eq-bar-1" />
                            <span className="w-0.5 h-3 rounded-full bg-sky-400 eq-bar-2" />
                            <span className="w-0.5 h-3 rounded-full bg-sky-400 eq-bar-3" />
                          </div>
                        </>
                      )}

                      {viewMode === 'idle' && (
                        <div className="w-full flex items-center justify-between px-1">
                          <span className="w-3.5 h-3.5 rounded-full bg-black/75 border border-white/15" />
                          <span className="flex items-center gap-1 text-[10px] font-semibold tabular-nums">
                            {notificationHistory.length > 0 ? (
                              <>
                                <Bell className="w-3 h-3 text-sky-400" />
                                <span className="text-sky-400">{notificationHistory.length}</span>
                              </>
                            ) : (
                              <span className="tracking-[0.14em] opacity-70">NEXUS</span>
                            )}
                          </span>
                        </div>
                      )}
                    </motion.div>
                  ) : (
                    <motion.div
                      key={`expanded-${viewMode}`}
                      initial={{ opacity: 0, scale: 0.96 }}
                      animate={{ opacity: 1, scale: 1 }}
                      exit={{ opacity: 0, scale: 0.96 }}
                      transition={{ duration: 0.18 / settings.animationSpeed }}
                      className="w-full h-full flex flex-col justify-between py-2.5 px-1"
                    >
                      {viewMode === 'notification' && activeNotification && (
                        <>
                          <div className="flex items-center justify-between gap-2">
                            <div className="flex items-center gap-2.5 min-w-0">
                              <span
                                className="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold text-white shrink-0"
                                style={{ backgroundColor: activeNotification.accentColor }}
                              >
                                {activeNotification.shortLabel}
                              </span>
                              <div className="min-w-0">
                                <p className="text-[13px] font-semibold truncate">
                                  {settings.hideNotificationContent
                                    ? activeNotification.appName
                                    : activeNotification.senderName}
                                </p>
                                <p
                                  className="text-[10px] font-medium"
                                  style={{ color: activeNotification.accentColor }}
                                >
                                  {activeNotification.appName} · {formatRelativeTime(activeNotification.timestamp)}
                                </p>
                              </div>
                            </div>
                            <div className="flex items-center gap-0.5 shrink-0">
                              <button
                                type="button"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  onCollapse();
                                  onOpenNotificationCenter();
                                }}
                                aria-label="Open Notification Center"
                                className="p-1.5 rounded-full hover:bg-white/10 transition-colors"
                              >
                                <Layers className="w-3.5 h-3.5 text-sky-400" />
                              </button>
                              <button
                                type="button"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  onHidePopupOnly();
                                  onCollapse();
                                }}
                                aria-label="Hide Pop-up (keeps notification in Samsung panel)"
                                className="p-1.5 rounded-full hover:bg-white/10 transition-colors"
                              >
                                <X className="w-3.5 h-3.5 opacity-75" />
                              </button>
                            </div>
                          </div>
                          <p className="text-[12px] opacity-85 line-clamp-2 leading-snug">
                            {settings.hideNotificationContent
                              ? 'Notification preview hidden by Privacy mode'
                              : activeNotification.messageBody}
                          </p>
                          <div className="flex items-center justify-between gap-1.5 flex-wrap">
                            <div className="flex items-center gap-1.5">
                              {activeNotification.actions.map((action) => (
                                <button
                                  key={action.id}
                                  type="button"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    showToast(`${action.label} · ${activeNotification.appName}`);
                                    onHidePopupOnly();
                                    onCollapse();
                                  }}
                                  className="text-[10px] font-medium px-2 py-1 rounded-lg bg-white/10 hover:bg-white/20 transition-colors"
                                >
                                  {action.label}
                                </button>
                              ))}
                            </div>
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                showToast(`Opening ${activeNotification.appName}`);
                                onCollapse();
                              }}
                              className="text-[10px] font-semibold px-2.5 py-1 rounded-lg bg-white/10 hover:bg-white/20 transition-colors"
                              style={{ color: activeNotification.accentColor }}
                            >
                              Open
                            </button>
                          </div>
                        </>
                      )}

                      {viewMode === 'media' && (
                        <>
                          <div className="flex items-center gap-3">
                            {!albumFailed ? (
                              <img
                                src={ALBUM_ART_SRC}
                                alt={track.title}
                                referrerPolicy="no-referrer"
                                onError={() => setAlbumFailed(true)}
                                className="w-11 h-11 rounded-xl object-cover shrink-0"
                              />
                            ) : (
                              <div className="w-11 h-11 rounded-xl bg-white/10 flex items-center justify-center shrink-0">
                                <Music className="w-5 h-5" style={{ color: track.accentColor }} />
                              </div>
                            )}
                            <div className="flex-1 min-w-0">
                              <p className="text-[13px] font-semibold truncate">{track.title}</p>
                              <p className="text-[11px] opacity-70 truncate">{track.artist}</p>
                              <div className="flex items-center gap-1 mt-0.5 text-[10px]" style={{ color: track.accentColor }}>
                                <Headphones className="w-3 h-3" />
                                <span className="truncate">{media.audioOutputDevice}</span>
                              </div>
                            </div>
                            <div className="flex items-end gap-0.5 h-4 shrink-0">
                              <span
                                className={`w-1 h-4 rounded-full ${media.isPlaying ? 'eq-bar-1' : 'h-1.5'}`}
                                style={{ backgroundColor: track.accentColor }}
                              />
                              <span
                                className={`w-1 h-4 rounded-full ${media.isPlaying ? 'eq-bar-2' : 'h-1.5'}`}
                                style={{ backgroundColor: track.accentColor }}
                              />
                              <span
                                className={`w-1 h-4 rounded-full ${media.isPlaying ? 'eq-bar-3' : 'h-1.5'}`}
                                style={{ backgroundColor: track.accentColor }}
                              />
                            </div>
                          </div>

                          <div className="space-y-1">
                            <input
                              type="range"
                              min={0}
                              max={track.durationSec}
                              value={media.positionSec}
                              onClick={(e) => e.stopPropagation()}
                              onChange={(e) => onSeekMedia(Number(e.target.value))}
                              className="w-full h-1 accent-sky-400 cursor-pointer"
                            />
                            <div className="flex justify-between text-[10px] opacity-65 font-mono tabular-nums">
                              <span>{formatSec(media.positionSec)}</span>
                              <span>{formatSec(track.durationSec)}</span>
                            </div>
                          </div>

                          <div className="flex items-center justify-between px-4">
                            <button
                              type="button"
                              aria-label="Previous track"
                              onClick={(e) => {
                                e.stopPropagation();
                                onPrevTrack();
                              }}
                              className="p-1.5 rounded-full hover:bg-white/10 transition-colors"
                            >
                              <SkipBack className="w-4 h-4" />
                            </button>
                            <button
                              type="button"
                              aria-label={media.isPlaying ? 'Pause' : 'Play'}
                              onClick={(e) => {
                                e.stopPropagation();
                                onToggleMediaPlay();
                              }}
                              className="p-2 rounded-full bg-white/15 hover:bg-white/25 transition-colors"
                            >
                              {media.isPlaying ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
                            </button>
                            <button
                              type="button"
                              aria-label="Next track"
                              onClick={(e) => {
                                e.stopPropagation();
                                onNextTrack();
                              }}
                              className="p-1.5 rounded-full hover:bg-white/10 transition-colors"
                            >
                              <SkipForward className="w-4 h-4" />
                            </button>
                            <button
                              type="button"
                              aria-label="Notification Center"
                              onClick={(e) => {
                                e.stopPropagation();
                                onCollapse();
                                onOpenNotificationCenter();
                              }}
                              className="p-1.5 rounded-full hover:bg-white/10 transition-colors text-sky-400"
                            >
                              <Bell className="w-4 h-4" />
                            </button>
                          </div>
                        </>
                      )}

                      {viewMode === 'recording' && (
                        <div className="flex items-center justify-between h-full px-1">
                          <div className="flex items-center gap-3">
                            <span className="w-3.5 h-3.5 rounded-full bg-red-500" />
                            <div>
                              <p className="text-[13px] font-semibold">Screen Recording</p>
                              <p className="text-[12px] font-mono text-red-300 tabular-nums">
                                {formatSec(recording.elapsedSec)}
                              </p>
                            </div>
                          </div>
                          <button
                            type="button"
                            onClick={(e) => {
                              e.stopPropagation();
                              onStopRecording();
                              onCollapse();
                            }}
                            className="px-3 py-1.5 rounded-lg bg-red-500/20 text-red-300 hover:bg-red-500/30 text-xs font-semibold flex items-center gap-1.5"
                          >
                            <Square className="w-3 h-3 fill-current" />
                            Stop
                          </button>
                        </div>
                      )}

                      {viewMode === 'timer' && (
                        <div className="flex items-center justify-between h-full px-1">
                          <div>
                            <p className="text-[11px] opacity-70">
                              {timer.isFinished ? 'Timer Finished' : timer.label}
                            </p>
                            <p className="text-xl font-bold font-mono text-amber-300 tabular-nums">
                              {formatSec(timer.remainingSec)}
                            </p>
                          </div>
                          <div className="flex items-center gap-2">
                            {!timer.isFinished && (
                              <button
                                type="button"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  onToggleTimerPause();
                                }}
                                className="p-2 rounded-lg bg-white/10 hover:bg-white/20"
                              >
                                {timer.isPaused ? <Play className="w-4 h-4" /> : <Pause className="w-4 h-4" />}
                              </button>
                            )}
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                onStopTimer();
                                onCollapse();
                              }}
                              className="p-2 rounded-lg bg-red-500/20 text-red-300 hover:bg-red-500/30"
                            >
                              <Square className="w-4 h-4" />
                            </button>
                          </div>
                        </div>
                      )}

                      {viewMode === 'stopwatch' && (
                        <div className="flex items-center justify-between h-full px-1">
                          <div>
                            <p className="text-[11px] opacity-70">Stopwatch</p>
                            <p className="text-xl font-bold font-mono text-sky-300 tabular-nums">
                              {formatMs(stopwatch.elapsedMs)}
                            </p>
                          </div>
                          <div className="flex items-center gap-2">
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                onToggleStopwatch();
                              }}
                              className="p-2 rounded-lg bg-white/10 hover:bg-white/20"
                            >
                              {stopwatch.isRunning ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
                            </button>
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                onResetStopwatch();
                                onCollapse();
                              }}
                              className="p-2 rounded-lg bg-red-500/20 text-red-300 hover:bg-red-500/30"
                            >
                              <Square className="w-4 h-4" />
                            </button>
                          </div>
                        </div>
                      )}

                      {(viewMode === 'idle' || viewMode === 'battery' || viewMode === 'audio') && (
                        <div className="flex items-center justify-between h-full px-1 gap-2">
                          <div className="min-w-0">
                            <p className="text-[13px] font-semibold">NEXUS LIQUID</p>
                            <p className="text-[11px] opacity-70 truncate">
                              {viewMode === 'battery'
                                ? `Galaxy Battery · ${battery.levelPercent}%`
                                : viewMode === 'audio'
                                ? 'Audio output stream active'
                                : `${notificationHistory.length} in Samsung panel`}
                            </p>
                          </div>
                          <div className="flex items-center gap-1.5 shrink-0">
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                onCollapse();
                                onOpenNotificationCenter();
                              }}
                              className="px-2.5 py-1.5 rounded-lg bg-sky-500/20 text-sky-400 hover:bg-sky-500/30 text-[11px] font-semibold"
                            >
                              Center ({notificationHistory.length})
                            </button>
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                onCollapse();
                              }}
                              className="p-1.5 rounded-full bg-white/10 hover:bg-white/20"
                            >
                              <X className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </div>
                      )}
                    </motion.div>
                  )}
                </AnimatePresence>
              </motion.div>

              {/* Custom Liquid Glass Notification Center Drawer */}
              <AnimatePresence>
                {isNotificationCenterOpen && (
                  <motion.div
                    initial={{ opacity: 0, y: -12, scale: 0.95 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: -12, scale: 0.95 }}
                    transition={{ type: 'spring', stiffness: 360, damping: 28 }}
                    onClick={(e) => e.stopPropagation()}
                    style={{
                      background: `linear-gradient(155deg, rgba(255,255,255,0.10) 0%, ${hexToRgba(
                        settings.backgroundColor,
                        Math.max(0.76, effectiveAlpha)
                      )} 55%, ${hexToRgba(settings.glowColor, 0.12)} 100%)`,
                      backdropFilter: `blur(${Math.max(22, activeBlurPx)}px) saturate(140%)`,
                      WebkitBackdropFilter: `blur(${Math.max(22, activeBlurPx)}px) saturate(140%)`,
                      border: `1px solid ${borderRgba}`,
                      borderRadius: `${settings.cornerRadius + 4}px`,
                      boxShadow: `0 20px 44px -8px rgba(0,0,0,0.78), 0 0 ${Math.round(
                        12 + 22 * settings.glowIntensity
                      )}px -6px ${settings.glowColor}${glowHexAlpha}, inset 0 1px 0 rgba(255,255,255,0.28)`,
                    }}
                    className="pointer-events-auto w-[316px] max-h-[455px] flex flex-col overflow-hidden text-slate-50"
                  >
                    <div className="flex items-center justify-between px-4 py-3 border-b border-white/10">
                      <div>
                        <p className="text-xs font-display font-semibold">
                          Liquid Glass Notification Center
                        </p>
                        <p className="text-[10px] opacity-65 tabular-nums">
                          {notificationHistory.length} synced · Samsung panel intact
                        </p>
                      </div>
                      <div className="flex items-center gap-1">
                        {hasClearable && (
                          <button
                            type="button"
                            onClick={onClearAllDismissible}
                            className="px-2 py-1 rounded-lg bg-white/10 hover:bg-white/20 text-[10px] font-semibold text-sky-400 transition-colors"
                          >
                            Clear All
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={onCloseNotificationCenter}
                          aria-label="Close Notification Center"
                          className="p-1.5 rounded-full hover:bg-white/10"
                        >
                          <X className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </div>

                    <div className="overflow-y-auto p-3 space-y-2.5 flex-1">
                      {groupedNotifications.length === 0 ? (
                        <div className="py-10 text-center text-xs opacity-60">
                          No active notifications
                        </div>
                      ) : (
                        groupedNotifications.map(([pkg, items]) => {
                          const first = items[0];
                          return (
                            <div
                              key={pkg}
                              className="rounded-2xl p-2.5 space-y-2 bg-white/5 border border-white/10"
                            >
                              <div className="flex items-center justify-between px-0.5">
                                <div className="flex items-center gap-2">
                                  <span
                                    className="w-5 h-5 rounded-md flex items-center justify-center text-[9px] font-bold text-white"
                                    style={{ backgroundColor: first.accentColor }}
                                  >
                                    {first.shortLabel}
                                  </span>
                                  <span
                                    className="text-[11px] font-semibold"
                                    style={{ color: first.accentColor }}
                                  >
                                    {first.appName}
                                  </span>
                                </div>
                                <span className="text-[10px] opacity-60 tabular-nums">
                                  {items.length}
                                </span>
                              </div>

                              {items.map((item) => (
                                <div
                                  key={item.id}
                                  className="rounded-xl p-2.5 bg-black/25 space-y-1.5"
                                >
                                  <div className="flex items-center justify-between gap-2">
                                    <span className="text-[12px] font-semibold truncate">
                                      {settings.hideNotificationContent
                                        ? item.appName
                                        : item.senderName}
                                    </span>
                                    <span className="text-[10px] opacity-55 tabular-nums shrink-0">
                                      {formatRelativeTime(item.timestamp)}
                                    </span>
                                  </div>
                                  <p className="text-[11px] opacity-80 line-clamp-2">
                                    {settings.hideNotificationContent
                                      ? 'Preview hidden by Privacy mode'
                                      : item.messageBody}
                                  </p>
                                  <div className="flex items-center justify-between gap-1.5 pt-1 flex-wrap">
                                    <div className="flex items-center gap-1 flex-wrap">
                                      {item.actions.map((act) => (
                                        <button
                                          key={act.id}
                                          type="button"
                                          onClick={() => {
                                            showToast(`${act.label} · ${item.appName}`);
                                            onCloseNotificationCenter();
                                          }}
                                          className="text-[10px] px-2 py-0.5 rounded-md bg-white/10 hover:bg-white/20"
                                        >
                                          {act.label}
                                        </button>
                                      ))}
                                      <button
                                        type="button"
                                        onClick={() => {
                                          showToast(`Opening ${item.appName}`);
                                          onCloseNotificationCenter();
                                        }}
                                        className="text-[10px] font-semibold px-2 py-0.5 rounded-md bg-white/10 hover:bg-white/20"
                                        style={{ color: item.accentColor }}
                                      >
                                        Open
                                      </button>
                                    </div>
                                    {item.isClearable ? (
                                      <button
                                        type="button"
                                        onClick={() => onDismissSingleNotification(item.id)}
                                        aria-label="Remove notification"
                                        className="p-1 rounded-md text-red-400 hover:bg-red-500/15"
                                      >
                                        <Trash2 className="w-3 h-3" />
                                      </button>
                                    ) : (
                                      <span className="text-[9px] opacity-50">Ongoing</span>
                                    )}
                                  </div>
                                </div>
                              ))}
                            </div>
                          );
                        })
                      )}
                    </div>
                  </motion.div>
                )}
              </AnimatePresence>
            </div>
          )}

          {/* Native Samsung One UI Notification Panel & Quick Settings Verification Overlay */}
          <AnimatePresence>
            {showSamsungShade && (
              <motion.div
                initial={{ opacity: 0, y: -24 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -24 }}
                onClick={(e) => e.stopPropagation()}
                className="absolute inset-0 z-40 bg-[#0A0E17]/95 backdrop-blur-xl text-white p-4 flex flex-col justify-between"
              >
                <div className="space-y-3 overflow-y-auto">
                  <div className="flex items-center justify-between pt-2">
                    <span className="text-xs font-display font-semibold">
                      Samsung One UI Panel (Untouched)
                    </span>
                    <button
                      type="button"
                      onClick={() => setShowSamsungShade(false)}
                      className="p-1.5 rounded-full bg-white/10 hover:bg-white/20"
                    >
                      <X className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  {/* Quick Settings Row */}
                  <div className="grid grid-cols-4 gap-2 p-2.5 rounded-2xl bg-white/5 border border-white/10">
                    {[
                      { icon: <Wifi className="w-3.5 h-3.5" />, label: 'Wi-Fi' },
                      { icon: <Bluetooth className="w-3.5 h-3.5" />, label: 'Bluetooth' },
                      { icon: <Volume2 className="w-3.5 h-3.5" />, label: 'Sound' },
                      { icon: <SlidersHorizontal className="w-3.5 h-3.5" />, label: 'Quick' },
                    ].map((tile) => (
                      <div
                        key={tile.label}
                        className="flex flex-col items-center gap-1 py-1.5 rounded-xl bg-sky-500/20 text-sky-300"
                      >
                        {tile.icon}
                        <span className="text-[9px]">{tile.label}</span>
                      </div>
                    ))}
                  </div>

                  <p className="text-[11px] text-slate-400">
                    Original notifications preserved ({notificationHistory.length}):
                  </p>
                  <div className="space-y-2">
                    {notificationHistory.map((item) => (
                      <div
                        key={`samsung-${item.id}`}
                        className="rounded-xl bg-white/10 p-2.5 text-xs space-y-0.5"
                      >
                        <div className="flex items-center justify-between">
                          <span className="font-semibold" style={{ color: item.accentColor }}>
                            {item.appName} · {item.senderName}
                          </span>
                          <span className="text-[10px] text-slate-400 tabular-nums">
                            {formatRelativeTime(item.timestamp)}
                          </span>
                        </div>
                        <p className="text-[11px] text-slate-300 line-clamp-1">{item.messageBody}</p>
                      </div>
                    ))}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => setShowSamsungShade(false)}
                  className="w-full py-2 rounded-xl bg-white/15 hover:bg-white/25 text-xs font-semibold"
                >
                  Close Samsung Panel
                </button>
              </motion.div>
            )}
          </AnimatePresence>

          {/* Launch Toast Feedback */}
          <AnimatePresence>
            {launchToast && (
              <motion.div
                initial={{ opacity: 0, y: -8 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -8 }}
                className="absolute top-20 left-6 right-6 z-50 rounded-2xl bg-slate-900/90 backdrop-blur-md border border-white/15 px-3.5 py-2 text-center text-xs text-white shadow-xl"
              >
                {launchToast}
              </motion.div>
            )}
          </AnimatePresence>

          {/* One UI Home Screen Clock & Quick Trigger Dock */}
          <div className="relative z-10 px-5 pt-16 pb-4 flex flex-col justify-between flex-1">
            <div className="text-center mt-8">
              <p className="text-5xl font-display font-semibold tracking-tight text-white/95 tabular-nums">
                22:32
              </p>
              <p className="text-xs text-white/65 mt-1">
                Galaxy S24 · One UI 7 · {settings.isServiceEnabled ? 'Island Active' : 'Island Paused'}
              </p>
            </div>

            <div className="space-y-2.5">
              {/* Two quick drawer launchers: Liquid Glass Center vs Samsung Native Shade */}
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  disabled={!settings.isServiceEnabled}
                  onClick={(e) => {
                    e.stopPropagation();
                    onOpenNotificationCenter();
                  }}
                  className="py-2 px-2.5 rounded-xl bg-sky-500/20 hover:bg-sky-500/30 border border-sky-400/30 text-[11px] font-semibold text-sky-200 disabled:opacity-40 transition-colors"
                >
                  Liquid Center ({notificationHistory.length})
                </button>
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    setShowSamsungShade(true);
                  }}
                  className="py-2 px-2.5 rounded-xl bg-white/10 hover:bg-white/20 border border-white/15 text-[11px] font-semibold text-white/90 transition-colors"
                >
                  Samsung Panel ({notificationHistory.length})
                </button>
              </div>

              <div className="rounded-2xl bg-black/35 backdrop-blur-md border border-white/10 p-3">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-[11px] font-medium text-white/80 flex items-center gap-1.5">
                    <Bell className="w-3.5 h-3.5 text-sky-400" />
                    Tap app to test pop-up & center
                  </span>
                </div>
                <div className="grid grid-cols-4 gap-2">
                  {SUPPORTED_APPS.slice(0, 4).map((app) => (
                    <button
                      key={app.packageName}
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onTriggerNotification(app.packageName);
                      }}
                      className="flex flex-col items-center gap-1 p-1.5 rounded-xl hover:bg-white/10 transition-colors"
                    >
                      <span
                        className="w-9 h-9 rounded-xl flex items-center justify-center text-[11px] font-bold text-white shadow-sm"
                        style={{ backgroundColor: app.accentColor }}
                      >
                        {app.shortLabel}
                      </span>
                      <span className="text-[10px] text-white/80 truncate w-full text-center">
                        {app.name}
                      </span>
                    </button>
                  ))}
                </div>
              </div>

              <div className="flex justify-center pt-1">
                <div className="w-28 h-1 rounded-full bg-white/45" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <p className="mt-3 text-xs text-slate-500 dark:text-slate-400 text-center">
        Tap capsule to expand · Swipe down for Notification Center · Swipe up to hide pop-up
      </p>
    </div>
  );
};
