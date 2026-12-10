import {
  DesignPreset,
  GlassThemeMode,
  IslandSettings,
  MediaTrack,
  NotificationAlert,
  SimulatedApp,
} from '../types/nexus';

export const DEFAULT_SETTINGS: IslandSettings = {
  isServiceEnabled: true,
  autoStartOnBoot: true,
  designPreset: 'PREMIUM_FROSTED',
  glassTheme: 'PURE_LIQUID_GLASS',

  // A. Size
  capsuleWidth: 184,
  capsuleHeight: 36,
  expandedWidth: 320,
  expandedHeight: 150,
  cornerRadius: 24,

  // B. Position
  offsetX: 0,
  offsetY: 8,
  statusBarMargin: 4,
  punchHoleOffset: 0,

  // C. Transparency & Border Intensity
  backgroundAlpha: 0.68,
  transparency: 0.88,
  borderAlpha: 0.45,
  borderIntensity: 0.72,
  glassStrength: 0.8,

  // D. Blur
  blurIntensity: 26,
  frostedStrength: 0.75,
  miniBlur: 22,
  expandedBlur: 30,

  // E. Color & Glow
  backgroundColor: '#0A1020',
  borderColor: '#FFFFFF',
  glowColor: '#38BDF8',
  glowIntensity: 0.68,
  adaptiveGlowFromApp: true,

  // F. Animation
  animationSpeed: 1.0,
  springDamping: 0.76,
  fadeDuration: 180,
  expandStyle: 'SPRING',
  collapseSpeed: 1.0,
  animationIntensity: 1.0,
  notificationAnimStyle: 'SPRING_MORPH',

  // Notification & Privacy
  notificationDuration: 6,
  showNotificationPreview: true,
  hideNotificationContent: false,
  iconOnlyMode: false,
  priorityFilter: 'ALL',
  enabledApps: [
    'com.whatsapp',
    'com.instagram.android',
    'org.telegram.messenger',
    'com.facebook.katana',
    'com.facebook.orca',
    'com.zhiliaoapp.musically',
    'com.google.android.gm',
  ],
};

export const DESIGN_PRESET_CONFIGS: Record<
  DesignPreset,
  {
    label: string;
    description: string;
    patch: Partial<IslandSettings>;
  }
> = {
  IOS_INSPIRED: {
    label: 'iOS Inspired',
    description: 'Obsidian smoked glass with razor-sharp specular edge',
    patch: {
      designPreset: 'IOS_INSPIRED',
      capsuleWidth: 164,
      capsuleHeight: 34,
      expandedWidth: 316,
      expandedHeight: 146,
      cornerRadius: 26,
      backgroundAlpha: 0.88,
      transparency: 0.94,
      borderAlpha: 0.28,
      borderIntensity: 0.55,
      miniBlur: 14,
      expandedBlur: 20,
      backgroundColor: '#050609',
      glowColor: '#38BDF8',
      glowIntensity: 0.35,
      adaptiveGlowFromApp: false,
    },
  },
  ULTRA_MINIMAL: {
    label: 'Ultra Minimal',
    description: 'Sleek frameless glass capsule shaped around punch-hole',
    patch: {
      designPreset: 'ULTRA_MINIMAL',
      capsuleWidth: 152,
      capsuleHeight: 32,
      expandedWidth: 306,
      expandedHeight: 136,
      cornerRadius: 20,
      backgroundAlpha: 0.78,
      transparency: 0.9,
      borderAlpha: 0.22,
      borderIntensity: 0.42,
      miniBlur: 12,
      expandedBlur: 18,
      backgroundColor: '#090B10',
      glowColor: '#94A3B8',
      glowIntensity: 0.28,
      adaptiveGlowFromApp: false,
    },
  },
  PREMIUM_FROSTED: {
    label: 'Premium Frosted',
    description: 'Balanced Liquid Glass diffusion with adaptive app-tinted glow',
    patch: {
      designPreset: 'PREMIUM_FROSTED',
      capsuleWidth: 184,
      capsuleHeight: 36,
      expandedWidth: 320,
      expandedHeight: 150,
      cornerRadius: 24,
      backgroundAlpha: 0.68,
      transparency: 0.88,
      borderAlpha: 0.45,
      borderIntensity: 0.72,
      miniBlur: 22,
      expandedBlur: 30,
      backgroundColor: '#0A1020',
      glowColor: '#38BDF8',
      glowIntensity: 0.68,
      adaptiveGlowFromApp: true,
    },
  },
  NEON_GLASS: {
    label: 'Neon Glass',
    description: 'High-luminance prism edge with atmospheric bloom',
    patch: {
      designPreset: 'NEON_GLASS',
      capsuleWidth: 190,
      capsuleHeight: 38,
      expandedWidth: 324,
      expandedHeight: 158,
      cornerRadius: 26,
      backgroundAlpha: 0.6,
      transparency: 0.85,
      borderAlpha: 0.74,
      borderIntensity: 0.96,
      miniBlur: 26,
      expandedBlur: 34,
      backgroundColor: '#0A1224',
      glowColor: '#A855F7',
      glowIntensity: 0.94,
      adaptiveGlowFromApp: true,
    },
  },
};

export interface GlassThemePalette {
  label: string;
  subtitle: string;
  backdropGradient: string;
  orbPrimary: string;
  orbSecondary: string;
  accentHex: string;
  islandBg: string;
  islandBorder: string;
  swatchGradient: string;
}

export const GLASS_THEME_CONFIGS: Record<GlassThemeMode, GlassThemePalette> = {
  PURE_LIQUID_GLASS: {
    label: 'Pure Liquid Glass',
    subtitle: 'Deep obsidian glass with crystal icy highlights & soft violet depth',
    backdropGradient: 'linear-gradient(160deg, #04060F 0%, #0B0F23 52%, #05070E 100%)',
    orbPrimary: '#7C3AED',
    orbSecondary: '#0284C7',
    accentHex: '#38BDF8',
    islandBg: '#0A1020',
    islandBorder: '#FFFFFF',
    swatchGradient: 'linear-gradient(135deg, #0A1020, #7C3AED, #38BDF8)',
  },
  PURPLE_GLASS: {
    label: 'Purple Glass',
    subtitle: 'Cosmic amethyst depth with luminous violet refraction',
    backdropGradient: 'linear-gradient(160deg, #070414 0%, #140A2E 52%, #080512 100%)',
    orbPrimary: '#A855F7',
    orbSecondary: '#6366F1',
    accentHex: '#A855F7',
    islandBg: '#140E26',
    islandBorder: '#D8B4FE',
    swatchGradient: 'linear-gradient(135deg, #140E26, #A855F7)',
  },
  PINK_GLASS: {
    label: 'Pink Glass',
    subtitle: 'Velvet rose-quartz glass with translucent magenta perimeter',
    backdropGradient: 'linear-gradient(160deg, #10040E 0%, #220A1E 52%, #0B040A 100%)',
    orbPrimary: '#EC4899',
    orbSecondary: '#A855F7',
    accentHex: '#EC4899',
    islandBg: '#1E0F1D',
    islandBorder: '#F9A8D4',
    swatchGradient: 'linear-gradient(135deg, #1E0F1D, #EC4899)',
  },
  BLUE_GLASS: {
    label: 'Blue Glass',
    subtitle: 'Abyssal sapphire depth with electric cerulean bloom',
    backdropGradient: 'linear-gradient(160deg, #030712 0%, #0A1938 52%, #040814 100%)',
    orbPrimary: '#3B82F6',
    orbSecondary: '#0EA5E9',
    accentHex: '#3B82F6',
    islandBg: '#09152A',
    islandBorder: '#93C5FD',
    swatchGradient: 'linear-gradient(135deg, #09152A, #3B82F6)',
  },
  CRYSTAL_GLASS: {
    label: 'Crystal Glass',
    subtitle: 'High-clarity diamond frost with prismatic ice refraction',
    backdropGradient: 'linear-gradient(160deg, #070C17 0%, #13203A 52%, #090E1B 100%)',
    orbPrimary: '#7DD3FC',
    orbSecondary: '#A78BFA',
    accentHex: '#7DD3FC',
    islandBg: '#142138',
    islandBorder: '#E0F2FE',
    swatchGradient: 'linear-gradient(135deg, #142138, #7DD3FC, #E0F2FE)',
  },
};

export const SUPPORTED_APPS: SimulatedApp[] = [
  {
    packageName: 'com.whatsapp',
    name: 'WhatsApp',
    accentColor: '#25D366',
    shortLabel: 'WA',
    sampleSender: 'Raka Pratama',
    sampleMessage: 'Meeting pindah ke jam 14:00 WIB ya, link sudah dikirim.',
    sampleActions: [
      { id: 'reply', label: 'Reply' },
      { id: 'mark-read', label: 'Mark Read' },
    ],
    priority: 'HIGH',
  },
  {
    packageName: 'com.instagram.android',
    name: 'Instagram',
    accentColor: '#E1306C',
    shortLabel: 'IG',
    sampleSender: 'nadia.studio',
    sampleMessage: 'Replied to your story: Liquid Glass animation looks clean!',
    sampleActions: [
      { id: 'like', label: 'Like' },
      { id: 'reply', label: 'Reply' },
    ],
    priority: 'DEFAULT',
  },
  {
    packageName: 'org.telegram.messenger',
    name: 'Telegram',
    accentColor: '#229ED9',
    shortLabel: 'TG',
    sampleSender: 'Android Devs ID',
    sampleMessage: 'One UI 7 cutout alignment patch merged into release branch.',
    sampleActions: [
      { id: 'reply', label: 'Reply' },
      { id: 'mute', label: 'Mark Read' },
    ],
    priority: 'HIGH',
  },
  {
    packageName: 'com.facebook.orca',
    name: 'Messenger',
    accentColor: '#00B2FF',
    shortLabel: 'MS',
    sampleSender: 'Dimas Wijaya',
    sampleMessage: 'Are you testing the Galaxy S24 build tonight?',
    sampleActions: [
      { id: 'reply', label: 'Reply' },
      { id: 'like', label: 'Thumbs Up' },
    ],
    priority: 'HIGH',
  },
  {
    packageName: 'com.facebook.katana',
    name: 'Facebook',
    accentColor: '#1877F2',
    shortLabel: 'FB',
    sampleSender: 'Kotlin Community',
    sampleMessage: 'New comment on your Jetpack Compose WindowManager post.',
    sampleActions: [{ id: 'view', label: 'View Post' }],
    priority: 'LOW',
  },
  {
    packageName: 'com.zhiliaoapp.musically',
    name: 'TikTok',
    accentColor: '#FF0050',
    shortLabel: 'TT',
    sampleSender: '@ui.motion',
    sampleMessage: 'Mentioned you in a comment: Spring damping 0.76 feels native.',
    sampleActions: [{ id: 'like', label: 'Like' }],
    priority: 'DEFAULT',
  },
  {
    packageName: 'com.google.android.gm',
    name: 'Gmail',
    accentColor: '#EA4335',
    shortLabel: 'GM',
    sampleSender: 'Google Play Console',
    sampleMessage: 'Your internal test track bundle passed pre-launch checks.',
    sampleActions: [{ id: 'archive', label: 'Archive' }],
    priority: 'HIGH',
  },
];

export const INITIAL_NOTIFICATION_HISTORY: NotificationAlert[] = [
  {
    id: 'init-wa-1',
    packageName: 'com.whatsapp',
    appName: 'WhatsApp',
    shortLabel: 'WA',
    senderName: 'Raka Pratama',
    messageBody: 'Meeting pindah ke jam 14:00 WIB ya, link sudah dikirim.',
    accentColor: '#25D366',
    actions: [
      { id: 'reply', label: 'Reply' },
      { id: 'mark-read', label: 'Mark Read' },
    ],
    isClearable: true,
    timestamp: Date.now() - 120_000,
  },
  {
    id: 'init-tg-1',
    packageName: 'org.telegram.messenger',
    appName: 'Telegram',
    shortLabel: 'TG',
    senderName: 'Android Devs ID',
    messageBody: 'One UI 7 cutout alignment patch merged into release branch.',
    accentColor: '#229ED9',
    actions: [{ id: 'reply', label: 'Reply' }],
    isClearable: true,
    timestamp: Date.now() - 360_000,
  },
  {
    id: 'init-sys-1',
    packageName: 'com.android.systemui',
    appName: 'Samsung System',
    shortLabel: 'UI',
    senderName: 'USB & Device Protection',
    messageBody: 'Ongoing system status stays protected in Samsung panel.',
    accentColor: '#64748B',
    actions: [],
    isClearable: false,
    timestamp: Date.now() - 900_000,
  },
];

export const SAMPLE_TRACKS: MediaTrack[] = [
  {
    id: 'track-1',
    title: 'Glass Horizon',
    artist: 'Kiasmos · Spotify',
    appName: 'Spotify',
    accentColor: '#1DB954',
    durationSec: 214,
    baseFreqHz: 220,
  },
  {
    id: 'track-2',
    title: 'Sapphire Nocturne',
    artist: 'Ólafur Arnalds · YouTube Music',
    appName: 'YouTube Music',
    accentColor: '#FF0033',
    durationSec: 186,
    baseFreqHz: 261.63,
  },
  {
    id: 'track-3',
    title: 'Midnight Refraction',
    artist: 'Nils Frahm · Samsung Music',
    appName: 'Samsung Music',
    accentColor: '#38BDF8',
    durationSec: 242,
    baseFreqHz: 196,
  },
];

export const BACKGROUND_SWATCHES = [
  { label: 'Pure Night', hex: '#0A1020' },
  { label: 'Obsidian', hex: '#050609' },
  { label: 'Purple Glass', hex: '#140E26' },
  { label: 'Pink Velvet', hex: '#1E0F1D' },
  { label: 'Blue Abyss', hex: '#09152A' },
  { label: 'Crystal Ice', hex: '#142138' },
];

export const BORDER_SWATCHES = [
  { label: 'Frost White', hex: '#FFFFFF' },
  { label: 'Crystal Ice', hex: '#E0F2FE' },
  { label: 'Sky Rim', hex: '#38BDF8' },
  { label: 'Violet Halo', hex: '#D8B4FE' },
  { label: 'Pink Halo', hex: '#F9A8D4' },
];

export const GLOW_SWATCHES = [
  { label: 'Pure Ice', hex: '#38BDF8' },
  { label: 'Amethyst', hex: '#A855F7' },
  { label: 'Rose Pink', hex: '#EC4899' },
  { label: 'Cobalt Blue', hex: '#3B82F6' },
  { label: 'Crystal Diamond', hex: '#7DD3FC' },
  { label: 'Cyan Aurora', hex: '#22D3EE' },
];
