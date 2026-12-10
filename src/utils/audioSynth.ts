// Lightweight Web Audio ambient chord synthesizer so the simulated MediaSession
// music player can produce real, pleasant audio feedback on user interaction.

class AmbientAudioEngine {
  private ctx: AudioContext | null = null;
  private gainNode: GainNode | null = null;
  private oscillators: OscillatorNode[] = [];
  private isPlaying = false;

  start(baseFreqHz: number) {
    this.stop();
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;

    if (!this.ctx) {
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      void this.ctx.resume();
    }

    const master = this.ctx.createGain();
    master.gain.setValueAtTime(0.001, this.ctx.currentTime);
    master.gain.exponentialRampToValueAtTime(0.045, this.ctx.currentTime + 0.35);
    master.connect(this.ctx.destination);
    this.gainNode = master;

    // Gentle major-9th ambient pad intervals
    const ratios = [1, 1.25, 1.5, 2.25];
    this.oscillators = ratios.map((ratio, idx) => {
      const osc = this.ctx!.createOscillator();
      osc.type = idx % 2 === 0 ? 'sine' : 'triangle';
      osc.frequency.setValueAtTime(baseFreqHz * ratio, this.ctx!.currentTime);

      const voiceGain = this.ctx!.createGain();
      voiceGain.gain.value = 0.25 / (idx + 1);
      osc.connect(voiceGain);
      voiceGain.connect(master);
      osc.start();
      return osc;
    });

    this.isPlaying = true;
  }

  stop() {
    if (!this.isPlaying) return;
    if (this.ctx && this.gainNode) {
      try {
        const now = this.ctx.currentTime;
        this.gainNode.gain.cancelScheduledValues(now);
        this.gainNode.gain.setTargetAtTime(0.0001, now, 0.08);
      } catch {
        // Ignore teardown race
      }
    }
    const oldOscs = this.oscillators;
    this.oscillators = [];
    this.isPlaying = false;
    setTimeout(() => {
      oldOscs.forEach((osc) => {
        try {
          osc.stop();
          osc.disconnect();
        } catch {
          // Already stopped
        }
      });
    }, 120);
  }
}

export const ambientAudio = new AmbientAudioEngine();
