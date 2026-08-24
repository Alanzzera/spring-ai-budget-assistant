package dio.springai.adapter.in.web;

import dio.springai.adapter.in.web.dto.VoiceCommandResponse;
import dio.springai.domain.port.in.ProcessVoiceCommandUseCase;
import dio.springai.domain.port.in.SynthesizeSpeechUseCase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;

@RestController
@RequestMapping("/api/v1/voice-commands")
public class VoiceCommandController {

    private final ProcessVoiceCommandUseCase processVoiceCommandUseCase;
    private final SynthesizeSpeechUseCase synthesizeSpeechUseCase;

    public VoiceCommandController(ProcessVoiceCommandUseCase processVoiceCommandUseCase,
            SynthesizeSpeechUseCase synthesizeSpeechUseCase) {
        this.processVoiceCommandUseCase = processVoiceCommandUseCase;
        this.synthesizeSpeechUseCase = synthesizeSpeechUseCase;
    }

    @PostMapping
    public VoiceCommandResponse handle(@RequestParam("audio") MultipartFile audio) {
        var result = processVoiceCommandUseCase.process(new ProcessVoiceCommandUseCase.Command(
                readBytes(audio), audio.getOriginalFilename()));
        return new VoiceCommandResponse(result.transcript(), result.reply());
    }

    @PostMapping(value = "/speech", produces = "audio/mpeg")
    public ResponseEntity<byte[]> handleWithSpeech(@RequestParam("audio") MultipartFile audio) {
        var result = processVoiceCommandUseCase.process(new ProcessVoiceCommandUseCase.Command(
                readBytes(audio), audio.getOriginalFilename()));
        byte[] speech = synthesizeSpeechUseCase.synthesize(result.reply());
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("audio/mpeg"))
                .body(speech);
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o arquivo de áudio enviado", e);
        }
    }
}
