package nguyenhoangminhtri2280603364.repository;

import nguyenhoangminhtri2280603364.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
