package nguyenhoangminhtri2280603364.repository;

import nguyenhoangminhtri2280603364.model.User;
import nguyenhoangminhtri2280603364.model.UserVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserVoucherRepository extends JpaRepository<UserVoucher, Long> {
    List<UserVoucher> findByUserAndIsUsedFalse(User user);
    List<UserVoucher> findByUser(User user);
}
