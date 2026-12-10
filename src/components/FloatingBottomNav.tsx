import React from 'react';
import { motion, AnimatePresence } from 'motion/react';
import {
  Bell,
  Home,
  Palette,
  SlidersHorizontal,
  Sparkles,
} from 'lucide-react';
import { PrimaryNavTab } from '../types/nexus';

interface FloatingBottomNavProps {
  activePrimaryTab: PrimaryNavTab;
  accentColor: string;
  onSelect: (tab: PrimaryNavTab) => void;
}

const NAV_ITEMS: Array<{
  id: PrimaryNavTab;
  label: string;
  icon: React.FC<{ className?: string }>;
}> = [
  { id: 'home', label: 'Home', icon: Home },
  { id: 'island', label: 'Island', icon: Sparkles },
  { id: 'notifications', label: 'Alerts', icon: Bell },
  { id: 'appearance', label: 'Theme', icon: Palette },
  { id: 'settings', label: 'Settings', icon: SlidersHorizontal },
];

export const FloatingBottomNav: React.FC<FloatingBottomNavProps> = ({
  activePrimaryTab,
  accentColor,
  onSelect,
}) => {
  return (
    <div className="fixed bottom-4 left-1/2 -translate-x-1/2 z-40 w-fit max-w-[94vw] pb-[env(safe-area-inset-bottom)] pointer-events-none">
      <nav
        aria-label="Primary Liquid Glass Navigation"
        style={{
          background:
            'linear-gradient(145deg, rgba(255,255,255,0.14) 0%, rgba(15,23,46,0.58) 55%, rgba(10,15,30,0.48) 100%)',
          backdropFilter: 'blur(30px) saturate(150%)',
          WebkitBackdropFilter: 'blur(30px) saturate(150%)',
          border: '1px solid rgba(255, 255, 255, 0.28)',
          boxShadow: `0 18px 42px -10px rgba(0, 0, 0, 0.7), 0 0 30px -8px ${accentColor}58, inset 0 1px 0 rgba(255, 255, 255, 0.34)`,
        }}
        className="pointer-events-auto flex items-center gap-1 sm:gap-1.5 px-2 py-1.5 rounded-full"
      >
        {NAV_ITEMS.map((item) => {
          const selected = activePrimaryTab === item.id;
          const Icon = item.icon;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelect(item.id)}
              aria-current={selected ? 'page' : undefined}
              className={`relative flex items-center justify-center gap-1.5 rounded-full transition-colors cursor-pointer ${
                selected ? 'px-3.5 py-2' : 'px-3 py-2 hover:bg-white/10'
              }`}
              style={{
                color: selected ? '#FFFFFF' : 'rgba(226, 232, 240, 0.72)',
              }}
            >
              {selected && (
                <motion.span
                  layoutId="liquid-nav-pill"
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                  className="absolute inset-0 rounded-full"
                  style={{
                    background: `linear-gradient(135deg, ${accentColor}40, rgba(255,255,255,0.12))`,
                    border: `1px solid ${accentColor}75`,
                    boxShadow: `0 0 18px -4px ${accentColor}80`,
                  }}
                />
              )}
              <Icon
                className={`relative z-10 w-[18px] h-[18px] shrink-0 transition-transform ${
                  selected ? 'scale-110' : ''
                }`}
              />
              <AnimatePresence initial={false}>
                {selected && (
                  <motion.span
                    initial={{ opacity: 0, width: 0 }}
                    animate={{ opacity: 1, width: 'auto' }}
                    exit={{ opacity: 0, width: 0 }}
                    transition={{ duration: 0.18 }}
                    className="relative z-10 text-xs font-display font-semibold whitespace-nowrap overflow-hidden"
                  >
                    {item.label}
                  </motion.span>
                )}
              </AnimatePresence>
            </button>
          );
        })}
      </nav>
    </div>
  );
};
