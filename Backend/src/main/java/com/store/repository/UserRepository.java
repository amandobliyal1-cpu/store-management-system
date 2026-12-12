
package com.store.repository;

import com.store.entity.User;
import com.store.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByRole(Role role);


    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    long countByRoleAndActiveTrue(Role role);

    @Modifying
    @Query("update User u set u.createdBy = null where u.createdBy.id = :creatorId")
    void clearCreatedBy(@Param("creatorId") Long creatorId);

}
