package ku.restaurant.entity;
import jakarta.persistence.*; import java.util.UUID; import java.time.Instant;
@Entity public class Restaurant { @Id @GeneratedValue public UUID id; @Column(unique=true,nullable=false) public String name; public double rating; public String location; public Instant createdAt; public Instant updatedAt; }
