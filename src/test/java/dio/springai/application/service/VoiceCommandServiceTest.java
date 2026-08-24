package dio.springai.application.service;

import dio.springai.domain.port.in.ProcessVoiceCommandUseCase;
import dio.springai.domain.port.out.AudioTranscriptionPort;
import dio.springai.domain.port.out.FinancialAssistantPort;
import dio.springai.domain.port.out.SpeechSynthesisPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoiceCommandServiceTest {

    @Mock
    private AudioTranscriptionPort transcriptionPort;
    @Mock
    private FinancialAssistantPort assistantPort;
    @Mock
    private SpeechSynthesisPort speechSynthesisPort;

    @Test
    void shouldTranscribeAudioAndAskAssistant() {
        var service = new VoiceCommandService(transcriptionPort, assistantPort, speechSynthesisPort);

        when(transcriptionPort.transcribe(any(), any())).thenReturn("Gastei 50 reais no mercado");
        when(assistantPort.ask("Gastei 50 reais no mercado"))
                .thenReturn("Pronto, registrei uma despesa de 50 reais em mercado.");

        var result = service.process(new ProcessVoiceCommandUseCase.Command(new byte[]{1, 2, 3}, "comando.mp3"));

        assertThat(result.transcript()).isEqualTo("Gastei 50 reais no mercado");
        assertThat(result.reply()).isEqualTo("Pronto, registrei uma despesa de 50 reais em mercado.");
    }

    @Test
    void shouldSynthesizeSpeechFromText() {
        var service = new VoiceCommandService(transcriptionPort, assistantPort, speechSynthesisPort);
        byte[] audioBytes = {4, 5, 6};
        when(speechSynthesisPort.synthesize("olá")).thenReturn(audioBytes);

        assertThat(service.synthesize("olá")).isEqualTo(audioBytes);
    }
}
