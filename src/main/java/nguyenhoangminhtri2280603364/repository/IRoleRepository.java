package nguyenhoangminhtri2280603364.repository;

import nguyenhoangminhtri2280603364.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRoleRepository extends JpaRepository<Role, Long>{
    Role findRoleById(Long id);
    Role findByName(String name);
}