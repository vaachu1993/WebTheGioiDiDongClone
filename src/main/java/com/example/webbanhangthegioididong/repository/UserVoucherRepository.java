package com.example.webbanhangthegioididong.repository;

import com.example.webbanhangthegioididong.model.User;
import com.example.webbanhangthegioididong.model.UserVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserVoucherRepository extends JpaRepository<UserVoucher, Long> {
    List<UserVoucher> findByUserAndIsUsedFalse(User user);
    List<UserVoucher> findByUser(User user);
}
