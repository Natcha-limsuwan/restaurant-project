package ku.restaurant.dto;
import jakarta.validation.constraints.*; import java.util.UUID; public record SignupRequest(@NotBlank @Size(min=4,max=100) String username, @NotBlank @Size(min=8,max=128) String password, @NotBlank @Size(max=100) @Pattern(regexp="[a-zA-Z]+") String name) {}
