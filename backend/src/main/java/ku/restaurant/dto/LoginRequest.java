package ku.restaurant.dto;
import jakarta.validation.constraints.*; import java.util.UUID; public record LoginRequest(@NotBlank @Size(max=100) String username, @NotBlank @Size(max=128) String password) {}
