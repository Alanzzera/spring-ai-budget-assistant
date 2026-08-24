package dio.springai.domain.port.in;

public interface ProcessVoiceCommandUseCase {

    Result process(Command command);

    record Command(byte[] audio, String filename) {
    }

    record Result(String transcript, String reply) {
    }
}
