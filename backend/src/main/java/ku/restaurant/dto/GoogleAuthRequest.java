package ku.restaurant.dto;
import jakarta.validation.constraints.*; import java.util.UUID; public record GoogleAuthRequest(@NotBlank String credential) {}
