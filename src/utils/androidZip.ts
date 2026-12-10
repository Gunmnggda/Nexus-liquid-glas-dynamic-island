import JSZip from 'jszip';

export interface AndroidSourceFile {
  path: string;
  content: string;
  language: 'kotlin' | 'xml' | 'gradle' | 'yaml' | 'markdown' | 'text';
}

const rawStandardFiles = import.meta.glob('/android/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

const rawWorkflowFiles = import.meta.glob('/android/.github/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

function detectLanguage(path: string): AndroidSourceFile['language'] {
  if (path.endsWith('.kt')) return 'kotlin';
  if (path.endsWith('.xml')) return 'xml';
  if (path.endsWith('.kts') || path.endsWith('.toml') || path.endsWith('.properties')) return 'gradle';
  if (path.endsWith('.yml') || path.endsWith('.yaml')) return 'yaml';
  if (path.endsWith('.md')) return 'markdown';
  return 'text';
}

export function getAndroidProjectFiles(): AndroidSourceFile[] {
  const merged = { ...rawStandardFiles, ...rawWorkflowFiles };
  return Object.entries(merged)
    .map(([fullPath, content]) => ({
      path: fullPath.replace(/^\/android\//, ''),
      content,
      language: detectLanguage(fullPath),
    }))
    .sort((a, b) => a.path.localeCompare(b.path));
}

export async function downloadAndroidProjectZip(): Promise<void> {
  const files = getAndroidProjectFiles();
  const zip = new JSZip();
  const root = zip.folder('NEXUS-LIQUID-Android');
  if (!root) return;

  for (const file of files) {
    root.file(file.path, file.content);
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = 'NEXUS-LIQUID-Android-Project.zip';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
