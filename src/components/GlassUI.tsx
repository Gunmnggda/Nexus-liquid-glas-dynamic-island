import React from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { ArrowLeft } from 'lucide-react';

export const GlassCard: React.FC<{
  children: React.ReactNode;
  className?: string;
  accentHex?: string;
}> = ({ children, className = '', accentHex }) => (
  <div
    style={
      accentHex
        ? {
            boxShadow: `0 20px 44px -16px rgba(0,0,0,0.62), 0 0 28px -18px ${accentHex}60, inset 0 1px 0 rgba(255,255,255,0.26)`,
          }
        : undefined
    }
    className={`glass-panel rounded-3xl ${className}`}
  >
    {children}
  </div>
);

export const GlassPanelHeader: React.FC<{
  title: string;
  subtitle: string;
  onBack?: () => void;
  rightSlot?: React.ReactNode;
}> = ({ title, subtitle, onBack, rightSlot }) => (
  <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-white/12">
    <div className="flex items-start gap-3">
      {onBack && (
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="mt-0.5 p-2.5 rounded-2xl glass-subcard text-white/85 hover:bg-white/14 transition-colors cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" />
        </button>
      )}
      <div>
        <h2 className="text-xl font-display font-semibold text-white">{title}</h2>
        <p className="text-sm text-slate-300/80 mt-0.5">{subtitle}</p>
      </div>
    </div>
    {rightSlot}
  </div>
);

export const GlassSwitch: React.FC<{
  checked: boolean;
  onChange: (next: boolean) => void;
  accentHex?: string;
  size?: 'md' | 'lg';
}> = ({ checked, onChange, accentHex = '#38BDF8', size = 'md' }) => {
  const isLg = size === 'lg';
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      onClick={() => onChange(!checked)}
      style={{
        backgroundColor: checked ? `${accentHex}55` : 'rgba(255,255,255,0.10)',
        borderColor: checked ? `${accentHex}CC` : 'rgba(255,255,255,0.26)',
        boxShadow: checked ? `0 0 18px -4px ${accentHex}88` : undefined,
      }}
      className={`relative inline-flex shrink-0 cursor-pointer items-center rounded-full border transition-all duration-200 ${
        isLg ? 'h-8 w-14' : 'h-6 w-11'
      }`}
    >
      <span
        className={`inline-block transform rounded-full bg-white shadow-md transition-transform duration-200 ${
          isLg
            ? `h-6 w-6 ${checked ? 'translate-x-7' : 'translate-x-1'}`
            : `h-4 w-4 ${checked ? 'translate-x-6' : 'translate-x-1'}`
        }`}
      />
    </button>
  );
};

export const GlassToggleRow: React.FC<{
  title: string;
  description: string;
  checked: boolean;
  accentHex?: string;
  onChange: (checked: boolean) => void;
}> = ({ title, description, checked, accentHex = '#38BDF8', onChange }) => (
  <div className="flex items-center justify-between gap-4 py-3.5">
    <div className="min-w-0">
      <p className="text-sm font-medium text-white">{title}</p>
      <p className="text-xs text-slate-300/75 mt-0.5">{description}</p>
    </div>
    <GlassSwitch checked={checked} onChange={onChange} accentHex={accentHex} />
  </div>
);

export const GlassSlider: React.FC<{
  label: string;
  valueLabel: string;
  min: number;
  max: number;
  step: number;
  value: number;
  accentHex?: string;
  onChange: (value: number) => void;
}> = ({
  label,
  valueLabel,
  min,
  max,
  step,
  value,
  accentHex = '#38BDF8',
  onChange,
}) => {
  const pct = Math.max(0, Math.min(100, ((value - min) / Math.max(0.0001, max - min)) * 100));
  return (
    <div className="space-y-2 py-2.5">
      <div className="flex items-center justify-between text-sm">
        <span className="font-medium text-slate-100">{label}</span>
        <span
          className="font-mono text-xs font-semibold tabular-nums"
          style={{ color: accentHex }}
        >
          {valueLabel}
        </span>
      </div>
      <input
        type="range"
        min={min}
        max={max}
        step={step}
        value={value}
        onChange={(e) => onChange(Number(e.target.value))}
        style={
          {
            '--slider-pct': `${pct}%`,
            '--glass-accent': accentHex,
          } as React.CSSProperties
        }
        className="glass-slider"
      />
    </div>
  );
};

export const GlassChip: React.FC<{
  label: string;
  selected: boolean;
  onClick: () => void;
  accentHex?: string;
}> = ({ label, selected, onClick, accentHex = '#38BDF8' }) => (
  <button
    type="button"
    onClick={onClick}
    style={
      selected
        ? {
            backgroundColor: `${accentHex}33`,
            borderColor: `${accentHex}BB`,
            boxShadow: `0 0 20px -6px ${accentHex}70`,
          }
        : undefined
    }
    className={`px-3.5 py-2 rounded-2xl text-xs font-semibold border transition-all cursor-pointer whitespace-nowrap ${
      selected
        ? 'text-white'
        : 'border-white/15 bg-white/6 text-slate-300 hover:bg-white/12 hover:text-white'
    }`}
  >
    {label}
  </button>
);

export const GlassDialog: React.FC<{
  open: boolean;
  title: string;
  message: string;
  confirmLabel: string;
  cancelLabel?: string;
  accentHex?: string;
  onConfirm: () => void;
  onClose: () => void;
}> = ({
  open,
  title,
  message,
  confirmLabel,
  cancelLabel = 'Cancel',
  accentHex = '#38BDF8',
  onConfirm,
  onClose,
}) => (
  <AnimatePresence>
    {open && (
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        onClick={onClose}
        className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-md p-4"
      >
        <motion.div
          initial={{ opacity: 0, scale: 0.94, y: 8 }}
          animate={{ opacity: 1, scale: 1, y: 0 }}
          exit={{ opacity: 0, scale: 0.94, y: 8 }}
          transition={{ type: 'spring', stiffness: 380, damping: 28 }}
          onClick={(e) => e.stopPropagation()}
          className="glass-panel rounded-3xl max-w-md w-full p-6 space-y-4"
        >
          <h3 className="text-lg font-display font-semibold text-white">{title}</h3>
          <p className="text-sm text-slate-300 leading-relaxed">{message}</p>
          <div className="flex items-center justify-end gap-2.5 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-2xl glass-subcard text-xs font-semibold text-slate-200 hover:bg-white/14 transition-colors cursor-pointer"
            >
              {cancelLabel}
            </button>
            <button
              type="button"
              onClick={onConfirm}
              style={{
                backgroundColor: `${accentHex}52`,
                borderColor: `${accentHex}AA`,
                boxShadow: `0 8px 24px -6px ${accentHex}75`,
              }}
              className="px-4 py-2 rounded-2xl border text-xs font-semibold text-white hover:opacity-90 transition-opacity cursor-pointer"
            >
              {confirmLabel}
            </button>
          </div>
        </motion.div>
      </motion.div>
    )}
  </AnimatePresence>
);
