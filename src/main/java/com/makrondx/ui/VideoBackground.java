package com.makrondx.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

import javax.sound.sampled.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.*;
import java.util.*;

/** Decodes the user's video and music with an external FFmpeg process. */
public final class VideoBackground {
    private static final int W = 854, H = 480, SIZE = W * H * 4;
    private static final Identifier ID = new Identifier("makrondxui", "video");
    private static final Path DIR = Paths.get("config", "makrondxui");

    private static NativeImageBackedTexture texture;
    private static volatile Session session;
    private static volatile float volume = 1f;
    private static boolean hasFrame;
    private static volatile boolean failed;
    private static long lastDraw;

    private static final class Session {
        volatile boolean running = true;
        final List<Process> processes = new ArrayList<>();
        byte[] ready;

        synchronized Process start(List<String> cmd) throws IOException {
            if (!running) throw new IOException("stopped");
            Process p = new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            processes.add(p);
            return p;
        }

        synchronized void stop() {
            running = false;
            processes.forEach(Process::destroyForcibly);
        }
    }

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(VideoBackground::stop));
        try { Files.createDirectories(DIR); } catch (IOException ignored) {}
    }

    public static boolean isPlaying() { return session != null && hasFrame; }

    /** Returns false when there is no video yet, so vanilla background is used. */
    public static boolean render(DrawContext ctx, int sw, int sh) {
        Path video = DIR.resolve("background.mp4");
        if (failed || !Files.exists(video)) return false;
        lastDraw = System.currentTimeMillis();
        if (session == null) startSession(video);

        Session s = session;
        byte[] frame;
        synchronized (s) { frame = s.ready; s.ready = null; }
        if (frame != null) upload(frame);
        if (!hasFrame) return false;

        float scale = Math.max(sw / (float) W, sh / (float) H);
        int dw = (int) Math.ceil(W * scale), dh = (int) Math.ceil(H * scale);
        ctx.drawTexture(ID, (sw - dw) / 2, (sh - dh) / 2, dw, dh, 0f, 0f, W, H, W, H);
        ctx.fill(0, 0, sw, sh, 0x40000000);
        return true;
    }

    private static void upload(byte[] frame) {
        if (texture == null) {
            texture = new NativeImageBackedTexture(W, H, false);
            MinecraftClient.getInstance().getTextureManager().registerTexture(ID, texture);
        }
        NativeImage img = texture.getImage();
        if (img == null) return;
        ByteBuffer buf = ByteBuffer.wrap(frame).order(ByteOrder.LITTLE_ENDIAN);
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) img.setColor(x, y, buf.getInt());
        texture.upload();
        hasFrame = true;
    }

    private static String ffmpeg() {
        for (String name : new String[]{"ffmpeg.exe", "ffmpeg"}) {
            Path local = DIR.resolve(name);
            if (Files.exists(local)) return local.toAbsolutePath().toString();
        }
        return "ffmpeg";
    }

    private static void startSession(Path video) {
        Session s = new Session();
        session = s;
        hasFrame = false;
        Path music = DIR.resolve("music.mp3");
        Path audio = Files.exists(music) ? music : video;

        daemon("makrondx-video", () -> {
            try {
                Process p = s.start(List.of(ffmpeg(), "-loglevel", "error", "-re", "-stream_loop", "-1",
                        "-i", video.toString(), "-an",
                        "-vf", "scale=854:480:force_original_aspect_ratio=increase,crop=854:480,fps=30",
                        "-f", "rawvideo", "-pix_fmt", "rgba", "pipe:1"));
                DataInputStream in = new DataInputStream(p.getInputStream());
                while (s.running) {
                    byte[] frame = new byte[SIZE];
                    in.readFully(frame);
                    synchronized (s) { s.ready = frame; }
                }
            } catch (IOException e) {
                if (s.running) {
                    failed = true;
                    s.stop();
                    System.err.println("[MakrondxUI] Video failed, check FFmpeg: " + e);
                }
            }
        });

        daemon("makrondx-audio", () -> {
            AudioFormat format = new AudioFormat(44100f, 16, 2, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                Process p = s.start(List.of(ffmpeg(), "-loglevel", "error", "-stream_loop", "-1",
                        "-i", audio.toString(), "-vn", "-f", "s16le", "-ar", "44100", "-ac", "2", "pipe:1"));
                line.open(format, 17640);
                line.start();
                DataInputStream in = new DataInputStream(p.getInputStream());
                byte[] b = new byte[4096];
                while (s.running) {
                    in.readFully(b);
                    float v = volume;
                    for (int i = 0; i < b.length; i += 2) {
                        int sample = (short) ((b[i] & 0xff) | (b[i + 1] << 8));
                        sample = (int) (sample * v);
                        b[i] = (byte) sample;
                        b[i + 1] = (byte) (sample >> 8);
                    }
                    line.write(b, 0, b.length);
                }
            } catch (Exception e) {
                if (s.running) System.err.println("[MakrondxUI] No audio: " + e);
            }
        });
    }

    private static void daemon(String name, Runnable r) {
        Thread t = new Thread(r, name);
        t.setDaemon(true);
        t.start();
    }

    public static void tick(MinecraftClient client) {
        volume = client.options.getSoundVolume(SoundCategory.MASTER)
                * client.options.getSoundVolume(SoundCategory.MUSIC);
        if (client.world != null && System.currentTimeMillis() - lastDraw > 1500) stop();
    }

    public static void stop() {
        Session s = session;
        if (s != null) s.stop();
        session = null;
        hasFrame = false;
    }
}
