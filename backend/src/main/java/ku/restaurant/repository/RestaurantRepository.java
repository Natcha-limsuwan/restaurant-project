package ku.restaurant.repository;
import ku.restaurant.entity.Restaurant; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface RestaurantRepository extends JpaRepository<Restaurant,UUID>{ Optional<Restaurant> findByName(String name); List<Restaurant> findByLocation(String location); boolean existsByName(String name); }
