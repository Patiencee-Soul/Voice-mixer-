package com.custom.voicemixer;

public class VoiceProcessor {
    private static final int SAMPLE_RATE = 48000;
    private static final int RING_SIZE = 8192;
    private static final int ECHO_SIZE = 24000;

    private final float[] ringBuffer = new float[RING_SIZE];
    private int writePos = 0;
    private float readPos1 = 0;
    private float readPos2 = RING_SIZE / 2.0f;

    private float lowPassState = 0.0f;
    private float warmState = 0.0f;
    private double robotPhase = 0.0;
    private double chorusPhase = 0.0;

    private final float[] echoBuffer = new float[ECHO_SIZE];
    private int echoPos = 0;

    public short[] process(short[] input, VoiceConfig cfg) {
        if (!cfg.enabled || input == null || input.length == 0) {
            return input;
        }

        short[] output = new short[input.length];
        float halfRing = RING_SIZE / 2.0f;

        for (int i = 0; i < input.length; i++) {
            float sample = input[i] / 32768.0f;

            // 1. Pitch Shift
            ringBuffer[writePos] = sample;
            if (Math.abs(cfg.pitch - 1.0f) > 0.01f) {
                float s1 = readInterpolated(readPos1);
                float s2 = readInterpolated(readPos2);

                float dist1 = (writePos - readPos1 + RING_SIZE) % RING_SIZE;
                float weight1 = 1.0f - Math.abs((dist1 - halfRing) / halfRing);
                weight1 = Math.max(0.0f, Math.min(1.0f, weight1));
                float weight2 = 1.0f - weight1;

                sample = s1 * weight1 + s2 * weight2;

                readPos1 = (readPos1 + cfg.pitch) % RING_SIZE;
                readPos2 = (readPos2 + cfg.pitch) % RING_SIZE;
            }
            writePos = (writePos + 1) % RING_SIZE;

            // 2. Softness
            if (cfg.softness > 0.01f) {
                float alpha = 1.0f - (cfg.softness * 0.85f);
                lowPassState = lowPassState + alpha * (sample - lowPassState);
                sample = lowPassState;
            }

            // 3. Warmth
            if (cfg.warmth > 0.01f) {
                warmState = warmState + 0.05f * (sample - warmState);
                sample += warmState * cfg.warmth * 0.8f;
            }

            // 4. Smoothness
            if (cfg.smoothness > 0.01f) {
                chorusPhase += 0.0003;
                int offset = (int) (120 + Math.sin(chorusPhase) * 60);
                int idx = (writePos - offset + RING_SIZE) % RING_SIZE;
                sample = sample * (1.0f - cfg.smoothness * 0.35f) + ringBuffer[idx] * (cfg.smoothness * 0.35f);
            }

            // 5. Drive
            if (cfg.drive > 0.01f) {
                float gain = 1.0f + cfg.drive * 8.0f;
                sample = (float) Math.tanh(sample * gain) / (float) Math.tanh(gain * 0.7f);
            }

            // 6. Robot
            if (cfg.robot > 0.01f) {
                robotPhase += (2.0 * Math.PI * 55.0) / SAMPLE_RATE;
                if (robotPhase > Math.PI * 2.0) robotPhase -= Math.PI * 2.0;
                float mod = (float) Math.sin(robotPhase);
                sample = sample * (1.0f - cfg.robot * 0.75f) + (sample * mod) * (cfg.robot * 0.75f);
            }

            // 7. Echo
            float delayed = echoBuffer[echoPos];
            if (cfg.echo > 0.01f) {
                sample += delayed * (cfg.echo * 0.55f);
            }
            echoBuffer[echoPos] = sample * 0.65f;
            echoPos = (echoPos + 1) % ECHO_SIZE;

            // 8. Volume
            sample *= cfg.volume;
            sample = Math.max(-0.98f, Math.min(0.98f, sample));
            output[i] = (short) (sample * 32767.0f);
        }

        return output;
    }

    private float readInterpolated(float pos) {
        int idx0 = ((int) pos) % RING_SIZE;
        int idx1 = (idx0 + 1) % RING_SIZE;
        float frac = pos - (int) pos;
        return ringBuffer[idx0] * (1.0f - frac) + ringBuffer[idx1] * frac;
    }
}
