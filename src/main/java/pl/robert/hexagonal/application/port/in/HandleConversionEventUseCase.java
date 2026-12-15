package pl.robert.hexagonal.application.port.in;

public interface HandleConversionEventUseCase {
    void handle(ConversionEventCommand event);

    public record ConversionEventCommand(String message) {
    }
}
