package com.alexaplease.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.media.AudioManager;

/**
 * Utility class for audio playback
 * Handles confirmation sounds for NFC operations
 */
public class AudioHelper {

    private Context context;
    private MediaPlayer successPlayer;
    private MediaPlayer errorPlayer;
    private ToneGenerator toneGenerator;
    private boolean soundEnabled;
    private float volume;

    public AudioHelper(Context context) {
        if (context == null) {
            throw new NullPointerException("Context cannot be null");
        }

        this.context = context.getApplicationContext();
        this.soundEnabled = true;
        this.volume = 1.0f;
        
        initializePlayers();
    }

    /**
     * Initialize media players
     */
    private void initializePlayers() {
        try {
            // Use system sounds for now (actual sound files would be added to res/raw/)
            toneGenerator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100);
        } catch (Exception e) {
            e.printStackTrace();
            toneGenerator = null;
        }
    }

    /**
     * Play success confirmation sound
     */
    public void playSuccessSound() {
        if (!soundEnabled || toneGenerator == null) {
            return;
        }

        try {
            // Play a pleasant two-tone beep
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Play error sound
     */
    public void playErrorSound() {
        if (!soundEnabled || toneGenerator == null) {
            return;
        }

        try {
            // Play error tone
            toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 200);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Check if sound is enabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Enable or disable sound playback
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    /**
     * Get current volume (0.0 to 1.0)
     */
    public float getVolume() {
        return volume;
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(float volume) {
        // Clamp volume between 0 and 1
        if (volume < 0.0f) {
            this.volume = 0.0f;
        } else if (volume > 1.0f) {
            this.volume = 1.0f;
        } else {
            this.volume = volume;
        }

        // Apply volume to tone generator (convert 0-1 to 0-100)
        if (toneGenerator != null) {
            try {
                int toneVolume = (int) (this.volume * 100);
                toneGenerator.release();
                toneGenerator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, toneVolume);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Release resources
     */
    public void release() {
        if (successPlayer != null) {
            try {
                successPlayer.release();
                successPlayer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (errorPlayer != null) {
            try {
                errorPlayer.release();
                errorPlayer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (toneGenerator != null) {
            try {
                toneGenerator.release();
                toneGenerator = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
