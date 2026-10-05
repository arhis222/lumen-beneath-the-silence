package fr.gl2.lumen.audio;

import fr.gl2.lumen.model.GameModel;

import javax.sound.sampled.*;
import java.util.concurrent.*;

/**
 * Original procedural music and UI sounds. No Undertale music is included.
 */
public final class Soundscape implements AutoCloseable {
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "lumen-audio");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean enabled = true;
    private Clip ambient;
    private final java.util.Map<String,Clip> voices=new java.util.HashMap<>();
    private final AudioFormat format = new AudioFormat(22050, 16, 1, true, false);

    public Soundscape() {
        worker.submit(() -> {
            try {
                byte[] pcm = music();
                ambient = AudioSystem.getClip();
                ambient.open(format, pcm, 0, pcm.length);
                volume(ambient, -14);
                if (enabled) ambient.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (LineUnavailableException | IllegalArgumentException e) {
                System.err.println("Audio device unavailable; the game will run without sound.");
            }
        });
    }

    public boolean enabled() {
        return enabled;
    }

    public void toggle() {
        enabled = !enabled;
        worker.submit(() -> {
            if(!enabled)voices.values().forEach(Clip::stop);
            if (ambient != null) {
                if (enabled) ambient.loop(Clip.LOOP_CONTINUOUSLY);
                else ambient.stop();
            }
        });
    }

    public void play(GameModel.Event event) {
        if (!enabled || event == GameModel.Event.STEP || event == GameModel.Event.VOICE) return;
        worker.submit(() -> {
            if (!enabled) return;
            double hz = switch (event) {
                case SELECT -> 440;
                case PICKUP -> 740;
                case SAVE -> 660;
                case HIT -> 130;
                case BATTLE -> 220;
                case PEACE -> 880;
                case WIN -> 990;
                case BELL_LOW -> 261.63;
                case BELL_MIDDLE -> 329.63;
                case BELL_HIGH -> 392;
                default -> 330;
            };
            double seconds = event == GameModel.Event.SELECT ? .065 : .24;
            int count = (int) (seconds * 22050);
            byte[] data = new byte[count * 2];
            for (int i = 0; i < count; i++) {
                double t = i / 22050.0, fade = Math.pow(1 - i / (double) count, 2);
                double wave = Math.sin(2 * Math.PI * hz * t) + .25 * Math.sin(2 * Math.PI * hz * 1.5 * t);
                put(data, i, (short) (wave * fade * 2400));
            }
            try {
                Clip clip = AudioSystem.getClip();
                clip.open(format, data, 0, data.length);
                volume(clip, -8);
                clip.addLineListener(e -> {
                    if (e.getType() == LineEvent.Type.STOP) clip.close();
                });
                clip.start();
            } catch (LineUnavailableException | IllegalArgumentException ignored) {
            }
        });
    }

    public void speech(String speaker) {
        if(!enabled)return;
        worker.submit(()->{
            if(!enabled)return;
            try {
                Clip voice=voices.get(speaker);
                if(voice==null){byte[] pcm=voicePcm(speaker);voice=AudioSystem.getClip();voice.open(format,pcm,0,pcm.length);volume(voice,-11);voices.put(speaker,voice);}
                voice.stop();voice.setFramePosition(0);voice.start();
            } catch(LineUnavailableException|IllegalArgumentException ignored) {}
        });
    }
    /** A short, original retro syllable; distinct pitches for each character. */
    public static byte[] voicePcm(String speaker) {
        double hz=switch(speaker){case "Toriel"->330;case "Froggit"->145;case "Napstablook"->520;case "Rabbit Kid"->205;case "Woshua"->395;case "Echo Flower"->660;default->265;};
        int count=1102;byte[] pcm=new byte[count*2];
        for(int i=0;i<count;i++){
            double t=i/22050.0,phase=2*Math.PI*hz*t;
            double envelope=Math.min(1,i/60.0)*Math.pow(1-i/(double)count,1.5);
            double wave=Math.sin(phase)+.32*Math.sin(3*phase)+.12*Math.sin(5*phase);
            short value=(short)(wave*envelope*2300);pcm[i*2]=(byte)value;pcm[i*2+1]=(byte)(value>>8);
        }
        return pcm;
    }

    private byte[] music() {
        int length = 32 * 22050;
        byte[] data = new byte[length * 2];
        double[] notes = {261.63, 329.63, 392, 493.88, 440, 392, 329.63, 293.66, 261.63, 329.63, 392, 523.25, 493.88, 392, 329.63, 293.66};
        for (int i = 0; i < length; i++) {
            double t = i / 22050.0;
            int beat = (int) (t / 2);
            double phase = t - beat * 2;
            double envelope = (1 - Math.exp(-phase * 20)) * Math.exp(-phase * 2.3);
            double hz = notes[beat % notes.length];
            double bell = (Math.sin(2 * Math.PI * hz * t) + .22 * Math.sin(2 * Math.PI * hz * 2 * t)) * envelope;
            double bass = .16 * Math.sin(2 * Math.PI * 65.4075 * t) * Math.sin(Math.PI * t / 32) * Math.sin(Math.PI * t / 32);
            put(data, i, (short) ((bell * .55 + bass) * 3800));
        }
        return data;
    }

    private void put(byte[] data, int i, short sample) {
        data[i * 2] = (byte) sample;
        data[i * 2 + 1] = (byte) (sample >> 8);
    }

    private void volume(Clip clip, float gain) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl c = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            c.setValue(Math.max(c.getMinimum(), Math.min(c.getMaximum(), gain)));
        }
    }

    @Override
    public void close() {
        enabled=false;
        worker.submit(()->{if(ambient!=null)ambient.close();voices.values().forEach(Clip::close);voices.clear();});
        worker.shutdown();
    }
}
