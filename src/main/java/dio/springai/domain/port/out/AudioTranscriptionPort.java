package dio.springai.domain.port.out;

public interface AudioTranscriptionPort {

    String transcribe(byte[] audio, String filename);
}
