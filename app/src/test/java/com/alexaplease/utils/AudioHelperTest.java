package com.alexaplease.utils;

import android.content.Context;
import android.media.MediaPlayer;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for AudioHelper utility
 * Testing: Sound playback, resource loading, error handling
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class AudioHelperTest {

    private Context context;
    private AudioHelper audioHelper;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        audioHelper = new AudioHelper(context);
    }

    @Test
    public void testAudioHelperCreation() {
        assertNotNull("AudioHelper should not be null", audioHelper);
    }

    @Test
    public void testAudioHelperCreation_NullContext() {
        try {
            new AudioHelper(null);
            fail("Should throw exception for null context");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testPlaySuccessSound() {
        // Note: In Robolectric, MediaPlayer is shadowed and won't actually play
        // This just tests that the method doesn't crash
        audioHelper.playSuccessSound();
        
        // Verify no crash
        assertTrue("Method should complete without error", true);
    }

    @Test
    public void testPlayErrorSound() {
        audioHelper.playErrorSound();
        
        // Verify no crash
        assertTrue("Method should complete without error", true);
    }

    @Test
    public void testIsSoundEnabled_Default() {
        boolean enabled = audioHelper.isSoundEnabled();
        
        assertTrue("Sound should be enabled by default", enabled);
    }

    @Test
    public void testSetSoundEnabled() {
        audioHelper.setSoundEnabled(false);
        
        assertFalse("Sound should be disabled", audioHelper.isSoundEnabled());
        
        audioHelper.setSoundEnabled(true);
        
        assertTrue("Sound should be enabled", audioHelper.isSoundEnabled());
    }

    @Test
    public void testPlaySuccessSound_Disabled() {
        audioHelper.setSoundEnabled(false);
        
        audioHelper.playSuccessSound();
        
        // Should complete without playing
        assertTrue("Method should complete without error", true);
    }

    @Test
    public void testPlayErrorSound_Disabled() {
        audioHelper.setSoundEnabled(false);
        
        audioHelper.playErrorSound();
        
        // Should complete without playing
        assertTrue("Method should complete without error", true);
    }

    @Test
    public void testRelease() {
        audioHelper.playSuccessSound();
        audioHelper.release();
        
        // Should release resources without error
        assertTrue("Release should complete without error", true);
    }

    @Test
    public void testMultiplePlayCalls() {
        audioHelper.playSuccessSound();
        audioHelper.playSuccessSound();
        audioHelper.playErrorSound();
        
        // Multiple calls should not crash
        assertTrue("Multiple plays should complete without error", true);
    }

    @Test
    public void testPlayAfterRelease() {
        audioHelper.release();
        audioHelper.playSuccessSound();
        
        // Should handle gracefully (either recreate player or no-op)
        assertTrue("Play after release should not crash", true);
    }

    @Test
    public void testGetVolume() {
        float volume = audioHelper.getVolume();
        
        assertTrue("Volume should be between 0 and 1", volume >= 0.0f && volume <= 1.0f);
    }

    @Test
    public void testSetVolume() {
        audioHelper.setVolume(0.5f);
        
        assertEquals("Volume should be set correctly", 0.5f, audioHelper.getVolume(), 0.01f);
    }

    @Test
    public void testSetVolume_BelowZero() {
        audioHelper.setVolume(-0.5f);
        
        // Should clamp to 0
        assertEquals("Volume should be clamped to 0", 0.0f, audioHelper.getVolume(), 0.01f);
    }

    @Test
    public void testSetVolume_AboveOne() {
        audioHelper.setVolume(1.5f);
        
        // Should clamp to 1
        assertEquals("Volume should be clamped to 1", 1.0f, audioHelper.getVolume(), 0.01f);
    }
}
