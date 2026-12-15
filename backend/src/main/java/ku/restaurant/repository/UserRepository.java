package ku.restaurant.repository;
import ku.restaurant.entity.User; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<User,UUID>{ Optional<User> findByUsername(String username); Optional<User> findByGoogleSubject(String subject); boolean existsByUsername(String username); }
