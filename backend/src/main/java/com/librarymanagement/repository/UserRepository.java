package com.librarymanagement.repository;
import com.librarymanagement.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface UserRepository extends JpaRepository<User,Long>{ Optional<User> findByEmail(String email); boolean existsByEmail(String email); List<User> findByRole(Role role); long countByRole(Role role); long countByRoleAndAccountStatus(Role role,AccountStatus status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select u from User u where u.id=:id") Optional<User> lockById(@Param("id") Long id);
}

