import React, { useMemo, useState } from 'react';
import { Check, Copy, Download, FileCode2, GitBranch, Search } from 'lucide-react';
import { downloadAndroidProjectZip, getAndroidProjectFiles } from '../utils/androidZip';
import { GlassCard, GlassPanelHeader } from './GlassUI';

interface AndroidSourceExplorerProps {
  onBack: () => void;
}

export const AndroidSourceExplorer: React.FC<AndroidSourceExplorerProps> = ({ onBack }) => {
  const files = useMemo(() => getAndroidProjectFiles(), []);
  const [search, setSearch] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>(
    () =>
      files.find((f) => f.path.endsWith('LiquidGlassIsland.kt'))?.path ??
      files[0]?.path ??
      ''
  );
  const [copied, setCopied] = useState(false);
  const [downloading, setDownloading] = useState(false);

  const filteredFiles = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return files;
    return files.filter((f) => f.path.toLowerCase().includes(q));
  }, [files, search]);

  const activeFile = useMemo(
    () => files.find((f) => f.path === selectedPath) ?? filteredFiles[0] ?? null,
    [files, filteredFiles, selectedPath]
  );

  const handleCopy = async () => {
    if (!activeFile) return;
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard blocked in some iframe contexts
    }
  };

  const handleDownload = async () => {
    setDownloading(true);
    try {
      await downloadAndroidProjectZip();
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-5">
      <GlassPanelHeader
        title="Android Studio Kotlin Project"
        subtitle={`${files.length} complete files · Min API 26 · Target API 35 · Jetpack Compose + Gradle Kotlin DSL`}
        onBack={onBack}
        rightSlot={
          <button
            type="button"
            onClick={handleDownload}
            disabled={downloading}
            className="px-4 py-2 rounded-2xl border border-sky-400/60 bg-sky-500/30 hover:bg-sky-500/40 text-white text-xs font-semibold flex items-center gap-2 shrink-0 transition-colors cursor-pointer"
          >
            <Download className="w-4 h-4" />
            <span>{downloading ? 'Packaging ZIP...' : 'Download Android Project ZIP'}</span>
          </button>
        }
      />

      {/* GitHub Sync & APK CI Build Note */}
      <GlassCard className="p-4 text-xs text-slate-300/85 leading-relaxed space-y-2">
        <div className="flex items-center gap-2 text-white font-semibold">
          <GitBranch className="w-4 h-4 text-sky-400" />
          <span>Ready for AI Studio → GitHub Sync & Automated APK Builds</span>
        </div>
        <p>
          When synced from AI Studio to GitHub, the root workflow{' '}
          <code className="font-mono text-sky-300">.github/workflows/android-apk.yml</code>{' '}
          automatically compiles <code className="font-mono text-sky-300">android/</code> with JDK 17 &
          Gradle 8.9 and uploads both Debug & Release APKs. If downloading the ZIP instead,{' '}
          <code className="font-mono text-sky-300">.github/workflows/build-apk.yml</code> is also
          preconfigured inside the archive.
        </p>
      </GlassCard>

      {/* File Tree + Code Viewer */}
      <div className="grid grid-cols-1 xl:grid-cols-12 gap-4">
        <GlassCard className="xl:col-span-4 p-3 flex flex-col max-h-[540px]">
          <div className="relative mb-2.5">
            <Search className="w-3.5 h-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Filter Kotlin / XML / Gradle files..."
              className="w-full pl-8 pr-3 py-2 text-xs rounded-xl glass-subcard text-white placeholder:text-slate-400 focus:outline-none focus:border-sky-400/60"
            />
          </div>
          <div className="overflow-y-auto space-y-1 pr-1">
            {filteredFiles.map((file) => {
              const selected = activeFile?.path === file.path;
              const fileName = file.path.split('/').pop() ?? file.path;
              const folder = file.path.includes('/')
                ? file.path.slice(0, file.path.lastIndexOf('/'))
                : '';
              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full flex items-start gap-2 px-2.5 py-2 rounded-xl text-left transition-colors cursor-pointer ${
                    selected
                      ? 'bg-sky-400/20 text-sky-200 border border-sky-400/35'
                      : 'hover:bg-white/8 text-slate-300'
                  }`}
                >
                  <FileCode2 className="w-3.5 h-3.5 mt-0.5 shrink-0 opacity-75" />
                  <div className="min-w-0">
                    <p className="text-xs font-mono font-medium truncate">{fileName}</p>
                    {folder && (
                      <p className="text-[10px] font-mono text-slate-400 truncate">{folder}</p>
                    )}
                  </div>
                </button>
              );
            })}
          </div>
        </GlassCard>

        <GlassCard className="xl:col-span-8 flex flex-col max-h-[540px] overflow-hidden">
          <div className="flex items-center justify-between px-4 py-2.5 border-b border-white/10 bg-black/25">
            <span className="text-xs font-mono text-slate-300 truncate">
              {activeFile?.path ?? 'No file selected'}
            </span>
            <button
              type="button"
              onClick={handleCopy}
              className="flex items-center gap-1.5 px-2.5 py-1 rounded-lg glass-subcard hover:bg-white/15 text-xs text-slate-200 transition-colors shrink-0 cursor-pointer"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Copied' : 'Copy'}</span>
            </button>
          </div>
          <pre className="p-4 text-[12px] leading-relaxed font-mono overflow-auto flex-1 text-slate-200 bg-black/20">
            <code>{activeFile?.content ?? ''}</code>
          </pre>
        </GlassCard>
      </div>
    </div>
  );
};
