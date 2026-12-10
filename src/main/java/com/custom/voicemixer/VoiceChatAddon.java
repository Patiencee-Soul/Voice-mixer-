package com.custom.voicemixer;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;

public class VoiceChatAddon implements VoicechatPlugin {
    private final VoiceProcessor processor = new VoiceProcessor();

    @Override
    public String getPluginId() {
        return "svcvoicemixer";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(ClientSoundEvent.class, this::onClientSound);
    }

    private void onClientSound(ClientSoundEvent event) {
        short[] raw = event.getRawAudio();
        short[] modified = processor.process(raw, VoiceMixerClient.CONFIG);
        event.setRawAudio(modified);
    }
}
