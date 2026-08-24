package dio.springai.application.service;

import dio.springai.domain.port.in.ProcessVoiceCommandUseCase;
import dio.springai.domain.port.in.SynthesizeSpeechUseCase;
import dio.springai.domain.port.out.AudioTranscriptionPort;
import dio.springai.domain.port.out.FinancialAssistantPort;
import dio.springai.domain.port.out.SpeechSynthesisPort;
import org.springframework.stereotype.Service;

@Service
public class VoiceCommandService implements ProcessVoiceCommandUseCase, SynthesizeSpeechUseCase {

    private final AudioTranscriptionPort transcriptionPort;
    private final FinancialAssistantPort assistantPort;
    private final SpeechSynthesisPort speechSynthesisPort;

    public VoiceCommandService(AudioTranscriptionPort transcriptionPort,
            FinancialAssistantPort assistantPort,
            SpeechSynthesisPort speechSynthesisPort) {
        this.transcriptionPort = transcriptionPort;
        this.assistantPort = assistantPort;
        this.speechSynthesisPort = speechSynthesisPort;
    }

    @Override
    public Result process(Command command) {
        String transcript = transcriptionPort.transcribe(command.audio(), command.filename());
        String reply = assistantPort.ask(transcript);
        return new Result(transcript, reply);
    }

    @Override
    public byte[] synthesize(String text) {
        return speechSynthesisPort.synthesize(text);
    }
}
