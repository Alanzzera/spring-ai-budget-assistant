package dio.springai.adapter.out.ai;

import dio.springai.domain.port.out.AudioTranscriptionPort;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

@Component
public class OpenAiTranscriptionAdapter implements AudioTranscriptionPort {

    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public OpenAiTranscriptionAdapter(OpenAiAudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @Override
    public String transcribe(byte[] audio, String filename) {
        ByteArrayResource audioResource = new ByteArrayResource(audio) {
            @Override
            public String getFilename() {
                return filename;
            }
        };

        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(audioResource));

        return response.getResult().getOutput();
    }
}
