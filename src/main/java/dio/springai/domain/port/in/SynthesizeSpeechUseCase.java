package dio.springai.domain.port.in;

public interface SynthesizeSpeechUseCase {

    byte[] synthesize(String text);
}
