export type DesignPreset =
  | 'IOS_INSPIRED'
  | 'ULTRA_MINIMAL'
  | 'PREMIUM_FROSTED'
  | 'NEON_GLASS';

export type GlassThemeMode =
  | 'PURE_LIQUID_GLASS'
  | 'PURPLE_GLASS'
  | 'PINK_GLASS'
  | 'BLUE_GLASS'
  | 'CRYSTAL_GLASS';

export type PriorityFilter = 'ALL' | 'HIGH_AND_DEFAULT' | 'IMPORTANT_ONLY';

export type ExpandAnimationStyle = 'SPRING' | 'SMOOTH_EASE' | 'SNAPPY';

export type NotificationAnimStyle = 'SPRING_MORPH' | 'FADE_SLIDE' | 'GLOW_PULSE';

export type PrimaryNavTab =
  | 'home'
  | 'island'
  | 'notifications'
  | 'appearance'
  | 'settings';

export type DashboardTab =
  | PrimaryNavTab
  | 'music'
  | 'live'
  | 'privacy'
  | 'permissions'
  | 'about'
  | 'source';

export interface IslandSettings {
  isServiceEnabled: boolean;
  autoStartOnBoot: boolean;
  designPreset: DesignPreset;
  glassTheme: GlassThemeMode;

  // A. Size
  capsuleWidth: number;
  capsuleHeight: number;
  expandedWidth: number;
  expandedHeight: number;
  cornerRadius: number;

  // B. Position
  offsetX: number;
  offsetY: number;
  statusBarMargin: number;
  punchHoleOffset: number;

  // C. Transparency & Border Intensity
  backgroundAlpha: number;
  transparency: number;
  borderAlpha: number;
  borderIntensity: number;
  glassStrength: number;

  // D. Blur
  blurIntensity: number;
  frostedStrength: number;
  miniBlur: number;
  expandedBlur: number;

  // E. Color & Glow
  backgroundColor: string;
  borderColor: string;
  glowColor: string;
  glowIntensity: number;
  adaptiveGlowFromApp: boolean;

  // F. Animation
  animationSpeed: number;
  springDamping: number;
  fadeDuration: number;
  expandStyle: ExpandAnimationStyle;
  collapseSpeed: number;
  animationIntensity: number;
  notificationAnimStyle: NotificationAnimStyle;

  // Notification & Privacy
  notificationDuration: number;
  showNotificationPreview: boolean;
  hideNotificationContent: boolean;
  iconOnlyMode: boolean;
  priorityFilter: PriorityFilter;
  enabledApps: string[];
}

export interface NotificationAction {
  id: string;
  label: string;
}

export interface SimulatedApp {
  packageName: string;
  name: string;
  accentColor: string;
  shortLabel: string;
  sampleSender: string;
  sampleMessage: string;
  sampleActions: NotificationAction[];
  priority: 'HIGH' | 'DEFAULT' | 'LOW';
}

export interface NotificationAlert {
  id: string;
  packageName: string;
  appName: string;
  shortLabel: string;
  senderName: string;
  messageBody: string;
  accentColor: string;
  actions: NotificationAction[];
  isClearable: boolean;
  timestamp: number;
}

export interface MediaTrack {
  id: string;
  title: string;
  artist: string;
  appName: string;
  accentColor: string;
  durationSec: number;
  baseFreqHz: number;
}

export interface MediaPlayerState {
  isActive: boolean;
  isPlaying: boolean;
  trackIndex: number;
  positionSec: number;
  audioOutputDevice: string;
  soundEnabled: boolean;
}

export interface ScreenRecordingState {
  isRecording: boolean;
  elapsedSec: number;
}

export interface TimerState {
  isActive: boolean;
  isPaused: boolean;
  isFinished: boolean;
  label: string;
  totalSec: number;
  remainingSec: number;
}

export interface StopwatchState {
  isActive: boolean;
  isRunning: boolean;
  elapsedMs: number;
}

export interface BatteryState {
  levelPercent: number;
  isCharging: boolean;
  showBannerUntil: number;
}

export interface PermissionChecklistState {
  overlayGranted: boolean;
  notificationAccessGranted: boolean;
  postNotificationsGranted: boolean;
  batteryUnrestricted: boolean;
}
