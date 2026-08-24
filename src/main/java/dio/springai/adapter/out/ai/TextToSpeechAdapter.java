package dio.springai.adapter.out.ai;

import dio.springai.domain.port.out.SpeechSynthesisPort;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.stereotype.Component;

@Component
public class TextToSpeechAdapter implements SpeechSynthesisPort {

    private final TextToSpeechModel textToSpeechModel;

    public TextToSpeechAdapter(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    @Override
    public byte[] synthesize(String text) {
        return textToSpeechModel.call(new TextToSpeechPrompt(text))
                .getResult()
                .getOutput();
    }
}
