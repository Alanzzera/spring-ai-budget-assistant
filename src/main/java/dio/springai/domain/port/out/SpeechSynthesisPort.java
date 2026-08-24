package dio.springai.domain.port.out;

public interface SpeechSynthesisPort {

    byte[] synthesize(String text);
}
