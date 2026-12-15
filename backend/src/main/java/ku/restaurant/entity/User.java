package ku.restaurant.entity;
import jakarta.persistence.*; import java.util.UUID; import java.time.Instant; import ku.restaurant.security.AttributeEncryptor;
@Entity @Table(name="user_info") public class User { @Id @GeneratedValue public UUID id; @Column(unique=true,nullable=false) public String username; public String password; @Convert(converter=AttributeEncryptor.class) @Column(length=1024) public String name; public String role; public String provider; @Column(unique=true) public String googleSubject; public Instant createdAt; }
