import React, { useState } from 'react';
import { motion } from 'motion/react';
import {
  Bell,
  Check,
  Music,
  RotateCcw,
  Save,
  Wifi,
} from 'lucide-react';
import {
  ExpandAnimationStyle,
  IslandSettings,
  NotificationAlert,
  NotificationAnimStyle,
} from '../types/nexus';
import {
  BACKGROUND_SWATCHES,
  BORDER_SWATCHES,
  GLOW_SWATCHES,
} from '../data/presets';
import {
  GlassCard,
  GlassChip,
  GlassDialog,
  GlassSlider,
  GlassSwitch,
} from './GlassUI';

interface IslandCustomizerPanelProps {
  settings: IslandSettings;
  activeNotification: NotificationAlert | null;
  notificationCount: number;
  hasSavedPreset: boolean;
  onUpdate: (patch: Partial<IslandSettings>) => void;
  onResetDefault: () => void;
  onSavePreset: () => void;
  onLoadSavedPreset: () => void;
}

type CustomizerSectionKey =
  | 'size'
  | 'position'
  | 'transparency'
  | 'blur'
  | 'color'
  | 'animation';

function hexToRgba(hex: string, alpha: number): string {
  const clean = hex.replace('#', '');
  if (clean.length !== 6) return `rgba(10, 16, 32, ${alpha})`;
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export const IslandCustomizerPanel: React.FC<IslandCustomizerPanelProps> = ({
  settings,
  activeNotification,
  notificationCount,
  hasSavedPreset,
  onUpdate,
  onResetDefault,
  onSavePreset,
  onLoadSavedPreset,
}) => {
  const [section, setSection] = useState<CustomizerSectionKey>('size');
  const [previewExpanded, setPreviewExpanded] = useState(false);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [resetDialogOpen, setResetDialogOpen] = useState(false);

  const showToast = (msg: string) => {
    setFeedback(msg);
    window.setTimeout(() => setFeedback(null), 2200);
  };

  const activeBlur = previewExpanded
    ? settings.expandedBlur * settings.frostedStrength
    : settings.miniBlur * settings.frostedStrength;

  const effectiveAlpha = Math.max(
    0.3,
    Math.min(0.96, settings.backgroundAlpha * settings.transparency)
  );

  const bgSurface =
    settings.designPreset === 'IOS_INSPIRED'
      ? hexToRgba('#050609', Math.max(0.84, effectiveAlpha))
      : settings.designPreset === 'ULTRA_MINIMAL'
      ? hexToRgba('#090B10', Math.max(0.8, effectiveAlpha))
      : hexToRgba(settings.backgroundColor, effectiveAlpha);

  const borderRgba = hexToRgba(
    settings.borderColor,
    Math.min(0.95, Math.max(0.08, settings.borderAlpha * settings.borderIntensity))
  );
  const accentColor =
    settings.adaptiveGlowFromApp && activeNotification
      ? activeNotification.accentColor
      : settings.glowColor;

  const previewWidth = previewExpanded
    ? Math.min(340, settings.expandedWidth)
    : settings.capsuleWidth;
  const previewHeight = previewExpanded
    ? Math.min(168, Math.max(108, settings.expandedHeight))
    : settings.capsuleHeight;

  const speedScale = Math.max(
    0.5,
    (previewExpanded ? settings.animationSpeed : settings.collapseSpeed) *
      settings.animationIntensity
  );

  const sectionTabs: Array<{ key: CustomizerSectionKey; label: string }> = [
    { key: 'size', label: 'A. Size' },
    { key: 'position', label: 'B. Position' },
    { key: 'transparency', label: 'C. Transparency' },
    { key: 'blur', label: 'D. Blur' },
    { key: 'color', label: 'E. Color & Glow' },
    { key: 'animation', label: 'F. Animation' },
  ];

  return (
    <div className="space-y-5">
      {/* Always-Visible Sticky Live Preview Stage */}
      <GlassCard accentHex={accentColor} className="p-5 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="text-lg font-display font-semibold text-white">
              Advanced Dynamic Island Customizer
            </h2>
            <p className="text-xs text-slate-300/75">
              Changes reflect live on both this preview and the Samsung S24 overlay
            </p>
          </div>
          <button
            type="button"
            onClick={() => setPreviewExpanded((p) => !p)}
            className="px-3.5 py-1.5 rounded-2xl text-xs font-semibold glass-subcard hover:bg-white/14 transition-colors cursor-pointer"
            style={{ color: accentColor }}
          >
            {previewExpanded ? 'Preview Mini Pill' : 'Preview Expanded'}
          </button>
        </div>

        {/* Simulated Samsung Cutout Bar Stage */}
        <div className="relative rounded-2xl overflow-hidden bg-gradient-to-br from-[#060C1C] via-[#131F44] to-[#070A14] border border-white/15 min-h-[195px] flex flex-col justify-between p-4 select-none">
          <div className="flex items-center justify-between text-[11px] text-white/85 font-medium px-2 tabular-nums">
            <span>22:32</span>
            <span
              aria-hidden="true"
              className="w-3.5 h-3.5 rounded-full bg-black ring-1 ring-white/15"
            />
            <span className="flex items-center gap-1.5">
              <span>5G</span>
              <Wifi className="w-3 h-3" />
              <span>88%</span>
            </span>
          </div>

          <div
            className="flex justify-center items-start pt-1 transition-all"
            style={{
              marginTop: `${settings.statusBarMargin + settings.offsetY * 0.4}px`,
              transform: `translateX(${(settings.offsetX + settings.punchHoleOffset) * 0.6}px)`,
            }}
          >
            <motion.div
              layout
              animate={{
                width: previewWidth,
                height: previewHeight,
                borderRadius: previewExpanded
                  ? settings.cornerRadius + 6
                  : settings.cornerRadius,
              }}
              transition={
                settings.expandStyle === 'SMOOTH_EASE'
                  ? { duration: 0.28 / speedScale, ease: 'easeInOut' }
                  : {
                      type: 'spring',
                      stiffness:
                        (settings.expandStyle === 'SNAPPY' ? 500 : 340) * speedScale,
                      damping: Math.round(14 + settings.springDamping * 20),
                    }
              }
              onClick={() => setPreviewExpanded((p) => !p)}
              style={{
                background: `linear-gradient(145deg, rgba(255,255,255,${
                  (0.08 + settings.glassStrength * 0.1).toFixed(2)
                }) 0%, ${bgSurface} 55%, ${hexToRgba(accentColor, 0.14 * settings.glassStrength)} 100%)`,
                backdropFilter: `blur(${activeBlur}px) saturate(140%)`,
                WebkitBackdropFilter: `blur(${activeBlur}px) saturate(140%)`,
                border: `1px solid ${borderRgba}`,
                boxShadow: `0 12px 32px -6px rgba(0,0,0,0.72), 0 0 ${Math.round(
                  12 + 24 * settings.glowIntensity
                )}px -2px ${accentColor}${Math.round(
                  Math.max(15, settings.glowIntensity * 90)
                )
                  .toString(16)
                  .padStart(2, '0')}, inset 0 1px 0 rgba(255,255,255,${
                  0.12 + settings.glassStrength * 0.26
                })`,
              }}
              className="cursor-pointer overflow-hidden flex items-center justify-center px-3.5 text-slate-50"
            >
              {!previewExpanded ? (
                <div className="w-full flex items-center justify-between gap-2 text-xs">
                  <div className="flex items-center gap-2 min-w-0">
                    <span
                      className="w-4 h-4 rounded-full flex items-center justify-center shrink-0"
                      style={{ backgroundColor: `${accentColor}30`, color: accentColor }}
                    >
                      <Music className="w-2.5 h-2.5" />
                    </span>
                    <span className="truncate font-medium">
                      {activeNotification ? activeNotification.senderName : 'Glass Horizon'}
                    </span>
                  </div>
                  <span
                    className="text-[10px] font-mono tabular-nums shrink-0"
                    style={{ color: accentColor }}
                  >
                    {notificationCount > 0 ? `${notificationCount}` : 'LIVE'}
                  </span>
                </div>
              ) : (
                <div className="w-full h-full flex flex-col justify-between py-2.5">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2.5">
                      <span
                        className="w-8 h-8 rounded-xl flex items-center justify-center"
                        style={{ backgroundColor: `${accentColor}25`, color: accentColor }}
                      >
                        <Bell className="w-4 h-4" />
                      </span>
                      <div>
                        <p className="text-xs font-semibold">Liquid Glass Live Preview</p>
                        <p className="text-[10px] opacity-70 tabular-nums">
                          {settings.capsuleWidth}×{settings.capsuleHeight}dp · Blur{' '}
                          {Math.round(activeBlur)}px · Alpha{' '}
                          {Math.round(effectiveAlpha * 100)}%
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="flex items-center justify-between text-[11px] opacity-80">
                    <span>Theme: {settings.glassTheme.replaceAll('_', ' ')}</span>
                    <span style={{ color: accentColor }}>Tap to collapse</span>
                  </div>
                </div>
              )}
            </motion.div>
          </div>

          <p className="text-[10px] text-center text-white/60">
            Tap capsule above to switch Mini / Expanded preview · Preset:{' '}
            {settings.designPreset.replaceAll('_', ' ')}
          </p>
        </div>

        {feedback && (
          <div
            className="text-xs font-medium px-3.5 py-2 rounded-2xl border flex items-center gap-1.5"
            style={{
              backgroundColor: `${accentColor}20`,
              borderColor: `${accentColor}50`,
              color: accentColor,
            }}
          >
            <Check className="w-3.5 h-3.5" />
            <span>{feedback}</span>
          </div>
        )}
      </GlassCard>

      {/* Category Switcher Tabs (A - F) */}
      <div className="flex flex-wrap gap-2">
        {sectionTabs.map((item) => (
          <GlassChip
            key={item.key}
            label={item.label}
            selected={section === item.key}
            onClick={() => setSection(item.key)}
            accentHex={accentColor}
          />
        ))}
      </div>

      {/* Active Parameter Group Card */}
      <GlassCard accentHex={accentColor} className="p-5 divide-y divide-white/10">
        {section === 'size' && (
          <>
            <GlassSlider
              label="Width"
              valueLabel={`${settings.capsuleWidth} dp`}
              min={120}
              max={250}
              step={2}
              value={settings.capsuleWidth}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ capsuleWidth: v })}
            />
            <GlassSlider
              label="Height"
              valueLabel={`${settings.capsuleHeight} dp`}
              min={28}
              max={52}
              step={1}
              value={settings.capsuleHeight}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ capsuleHeight: v })}
            />
            <GlassSlider
              label="Expanded Width"
              valueLabel={`${settings.expandedWidth} dp`}
              min={280}
              max={340}
              step={2}
              value={settings.expandedWidth}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ expandedWidth: v })}
            />
            <GlassSlider
              label="Expanded Height"
              valueLabel={`${settings.expandedHeight} dp`}
              min={116}
              max={200}
              step={2}
              value={settings.expandedHeight}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ expandedHeight: v })}
            />
            <GlassSlider
              label="Corner Radius"
              valueLabel={`${settings.cornerRadius} dp`}
              min={12}
              max={32}
              step={1}
              value={settings.cornerRadius}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ cornerRadius: v })}
            />
          </>
        )}

        {section === 'position' && (
          <>
            <GlassSlider
              label="Position X"
              valueLabel={`${settings.offsetX} dp`}
              min={-48}
              max={48}
              step={1}
              value={settings.offsetX}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ offsetX: v })}
            />
            <GlassSlider
              label="Position Y"
              valueLabel={`${settings.offsetY} dp`}
              min={0}
              max={36}
              step={1}
              value={settings.offsetY}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ offsetY: v })}
            />
            <GlassSlider
              label="Distance From Status Bar"
              valueLabel={`${settings.statusBarMargin} dp`}
              min={0}
              max={22}
              step={1}
              value={settings.statusBarMargin}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ statusBarMargin: v })}
            />
            <GlassSlider
              label="Samsung Punch-Hole Camera Calibration"
              valueLabel={`${settings.punchHoleOffset} dp`}
              min={-30}
              max={30}
              step={1}
              value={settings.punchHoleOffset}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ punchHoleOffset: v })}
            />
          </>
        )}

        {section === 'transparency' && (
          <>
            <GlassSlider
              label="Transparency"
              valueLabel={`${Math.round(settings.backgroundAlpha * 100)}%`}
              min={0.35}
              max={0.98}
              step={0.02}
              value={settings.backgroundAlpha}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ backgroundAlpha: v })}
            />
            <GlassSlider
              label="Opacity"
              valueLabel={`${Math.round(settings.transparency * 100)}%`}
              min={0.45}
              max={1.0}
              step={0.02}
              value={settings.transparency}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ transparency: v })}
            />
            <GlassSlider
              label="Border Transparency"
              valueLabel={`${Math.round(settings.borderAlpha * 100)}%`}
              min={0.08}
              max={0.9}
              step={0.02}
              value={settings.borderAlpha}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ borderAlpha: v })}
            />
            <GlassSlider
              label="Border Intensity"
              valueLabel={`${Math.round(settings.borderIntensity * 100)}%`}
              min={0.25}
              max={1.25}
              step={0.05}
              value={settings.borderIntensity}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ borderIntensity: v })}
            />
            <GlassSlider
              label="Glass Refraction Intensity"
              valueLabel={`${Math.round(settings.glassStrength * 100)}%`}
              min={0}
              max={1}
              step={0.05}
              value={settings.glassStrength}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ glassStrength: v })}
            />
          </>
        )}

        {section === 'blur' && (
          <>
            <GlassSlider
              label="Glass Blur"
              valueLabel={`${settings.blurIntensity} px`}
              min={0}
              max={36}
              step={1}
              value={settings.blurIntensity}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ blurIntensity: v })}
            />
            <GlassSlider
              label="Frosted Glass Strength"
              valueLabel={`${Math.round(settings.frostedStrength * 100)}%`}
              min={0.1}
              max={1.0}
              step={0.05}
              value={settings.frostedStrength}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ frostedStrength: v })}
            />
            <GlassSlider
              label="Mini Capsule Blur"
              valueLabel={`${settings.miniBlur} px`}
              min={0}
              max={36}
              step={1}
              value={settings.miniBlur}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ miniBlur: v })}
            />
            <GlassSlider
              label="Expanded Panel Blur"
              valueLabel={`${settings.expandedBlur} px`}
              min={0}
              max={36}
              step={1}
              value={settings.expandedBlur}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ expandedBlur: v })}
            />
          </>
        )}

        {section === 'color' && (
          <div className="space-y-5 py-2">
            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-white">Background Color</span>
                <input
                  type="color"
                  aria-label="Custom Background Color"
                  value={settings.backgroundColor}
                  onChange={(e) => onUpdate({ backgroundColor: e.target.value })}
                  className="w-8 h-7 rounded border-0 bg-transparent cursor-pointer"
                />
              </div>
              <div className="flex flex-wrap gap-2.5">
                {BACKGROUND_SWATCHES.map((s) => (
                  <button
                    key={s.hex}
                    type="button"
                    aria-label={s.label}
                    onClick={() => onUpdate({ backgroundColor: s.hex })}
                    className={`w-8 h-8 rounded-full border-2 transition-transform cursor-pointer ${
                      settings.backgroundColor.toLowerCase() === s.hex.toLowerCase()
                        ? 'scale-110 border-sky-400'
                        : 'border-white/25'
                    }`}
                    style={{ backgroundColor: s.hex }}
                  />
                ))}
              </div>
            </div>

            <div className="space-y-2 pt-3 border-t border-white/10">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-white">Border Color</span>
                <input
                  type="color"
                  aria-label="Custom Border Color"
                  value={settings.borderColor}
                  onChange={(e) => onUpdate({ borderColor: e.target.value })}
                  className="w-8 h-7 rounded border-0 bg-transparent cursor-pointer"
                />
              </div>
              <div className="flex flex-wrap gap-2.5">
                {BORDER_SWATCHES.map((s) => (
                  <button
                    key={s.hex}
                    type="button"
                    aria-label={s.label}
                    onClick={() => onUpdate({ borderColor: s.hex })}
                    className={`w-8 h-8 rounded-full border-2 transition-transform cursor-pointer ${
                      settings.borderColor.toLowerCase() === s.hex.toLowerCase()
                        ? 'scale-110 border-sky-400'
                        : 'border-white/25'
                    }`}
                    style={{ backgroundColor: s.hex }}
                  />
                ))}
              </div>
            </div>

            <div className="space-y-2 pt-3 border-t border-white/10">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-white">Glow Color</span>
                <input
                  type="color"
                  aria-label="Custom Glow Color"
                  value={settings.glowColor}
                  onChange={(e) => onUpdate({ glowColor: e.target.value })}
                  className="w-8 h-7 rounded border-0 bg-transparent cursor-pointer"
                />
              </div>
              <div className="flex flex-wrap gap-2.5">
                {GLOW_SWATCHES.map((s) => (
                  <button
                    key={s.hex}
                    type="button"
                    aria-label={s.label}
                    onClick={() => onUpdate({ glowColor: s.hex })}
                    className={`w-8 h-8 rounded-full border-2 transition-transform cursor-pointer ${
                      settings.glowColor.toLowerCase() === s.hex.toLowerCase()
                        ? 'scale-110 border-white'
                        : 'border-transparent'
                    }`}
                    style={{ backgroundColor: s.hex }}
                  />
                ))}
              </div>
            </div>

            <GlassSlider
              label="Glow Intensity"
              valueLabel={`${Math.round(settings.glowIntensity * 100)}%`}
              min={0}
              max={1}
              step={0.05}
              value={settings.glowIntensity}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ glowIntensity: v })}
            />

            <div className="flex items-center justify-between pt-2">
              <div>
                <p className="text-sm font-medium text-white">Adaptive App Glow</p>
                <p className="text-xs text-slate-300/75">
                  Match WhatsApp, Spotify, Instagram edge glow dynamically
                </p>
              </div>
              <GlassSwitch
                checked={settings.adaptiveGlowFromApp}
                onChange={(v) => onUpdate({ adaptiveGlowFromApp: v })}
                accentHex={accentColor}
              />
            </div>
          </div>
        )}

        {section === 'animation' && (
          <div className="space-y-2 py-1">
            <GlassSlider
              label="Animation Speed"
              valueLabel={`${settings.animationSpeed.toFixed(1)}x`}
              min={0.6}
              max={1.8}
              step={0.1}
              value={settings.animationSpeed}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ animationSpeed: v })}
            />
            <GlassSlider
              label="Spring Bounce (Damping)"
              valueLabel={settings.springDamping.toFixed(2)}
              min={0.45}
              max={0.95}
              step={0.01}
              value={settings.springDamping}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ springDamping: v })}
            />
            <GlassSlider
              label="Fade Transition"
              valueLabel={`${settings.fadeDuration} ms`}
              min={80}
              max={360}
              step={10}
              value={settings.fadeDuration}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ fadeDuration: v })}
            />
            <GlassSlider
              label="Collapse Animation Speed"
              valueLabel={`${settings.collapseSpeed.toFixed(1)}x`}
              min={0.6}
              max={1.8}
              step={0.1}
              value={settings.collapseSpeed}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ collapseSpeed: v })}
            />
            <GlassSlider
              label="Animation Intensity"
              valueLabel={`${Math.round(settings.animationIntensity * 100)}%`}
              min={0.5}
              max={1.5}
              step={0.05}
              value={settings.animationIntensity}
              accentHex={accentColor}
              onChange={(v) => onUpdate({ animationIntensity: v })}
            />

            <div className="pt-3 space-y-2 border-t border-white/10">
              <p className="text-xs font-medium text-slate-300/80">
                Expand Animation Curve
              </p>
              <div className="grid grid-cols-3 gap-2">
                {(
                  [
                    ['SPRING', 'Spring Physics'],
                    ['SMOOTH_EASE', 'Smooth Ease'],
                    ['SNAPPY', 'Snappy Pop'],
                  ] as Array<[ExpandAnimationStyle, string]>
                ).map(([key, label]) => (
                  <GlassChip
                    key={key}
                    label={label}
                    selected={settings.expandStyle === key}
                    onClick={() => onUpdate({ expandStyle: key })}
                    accentHex={accentColor}
                  />
                ))}
              </div>
            </div>

            <div className="pt-3 space-y-2">
              <p className="text-xs font-medium text-slate-300/80">
                Notification Animation Style
              </p>
              <div className="grid grid-cols-3 gap-2">
                {(
                  [
                    ['SPRING_MORPH', 'Spring Morph'],
                    ['FADE_SLIDE', 'Fade & Slide'],
                    ['GLOW_PULSE', 'Liquid Pulse'],
                  ] as Array<[NotificationAnimStyle, string]>
                ).map(([key, label]) => (
                  <GlassChip
                    key={key}
                    label={label}
                    selected={settings.notificationAnimStyle === key}
                    onClick={() => onUpdate({ notificationAnimStyle: key })}
                    accentHex={accentColor}
                  />
                ))}
              </div>
            </div>
          </div>
        )}
      </GlassCard>

      {/* Bottom Action Bar: Reset Default · Save Preset · Apply Changes */}
      <div className="flex flex-wrap items-center gap-2.5">
        <button
          type="button"
          onClick={() => setResetDialogOpen(true)}
          className="flex-1 min-w-[120px] py-2.5 px-4 rounded-2xl glass-subcard hover:bg-white/14 text-xs font-semibold text-white flex items-center justify-center gap-1.5 transition-colors cursor-pointer"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          <span>Reset Default</span>
        </button>

        <button
          type="button"
          onClick={() => {
            onSavePreset();
            showToast('Custom preset saved to browser storage');
          }}
          className="flex-1 min-w-[120px] py-2.5 px-4 rounded-2xl glass-subcard hover:bg-white/14 text-xs font-semibold text-white flex items-center justify-center gap-1.5 transition-colors cursor-pointer"
        >
          <Save className="w-3.5 h-3.5" />
          <span>Save Preset</span>
        </button>

        {hasSavedPreset && (
          <button
            type="button"
            onClick={() => {
              onLoadSavedPreset();
              showToast('Loaded your saved custom preset');
            }}
            className="py-2.5 px-3.5 rounded-2xl glass-subcard hover:bg-white/14 text-xs font-semibold text-white transition-colors cursor-pointer"
          >
            Load Saved
          </button>
        )}

        <button
          type="button"
          onClick={() => showToast('All customizer changes synced to live overlay')}
          style={{
            backgroundColor: `${accentColor}4D`,
            borderColor: `${accentColor}99`,
            boxShadow: `0 10px 26px -8px ${accentColor}88`,
          }}
          className="flex-1 min-w-[130px] py-2.5 px-4 rounded-2xl border text-white text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer hover:opacity-90 transition-opacity"
        >
          <Check className="w-3.5 h-3.5" />
          <span>Apply Changes</span>
        </button>
      </div>

      <GlassDialog
        open={resetDialogOpen}
        title="Reset Dynamic Island Defaults?"
        message="All size, Samsung cutout alignment, blur, border intensity, and animation sliders will restore to the Pure Liquid Glass defaults."
        confirmLabel="Reset Defaults"
        cancelLabel="Keep Current"
        accentHex={accentColor}
        onConfirm={() => {
          setResetDialogOpen(false);
          onResetDefault();
          showToast('Restored factory defaults');
        }}
        onClose={() => setResetDialogOpen(false)}
      />
    </div>
  );
};
