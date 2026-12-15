package ku.restaurant.dto;
import jakarta.validation.constraints.*; import java.util.UUID; public record RestaurantRequest(UUID id, @NotBlank @Size(max=200) String name, @NotNull @DecimalMin("1") @DecimalMax("5") Double rating, @NotBlank @Size(max=200) String location) {}
