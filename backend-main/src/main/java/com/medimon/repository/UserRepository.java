package com.medimon.repository;

import com.medimon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@link User} entities. Inherits common CRUD operations from {@link
 * JpaRepository}.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Retrieves all {@link com.medimon.entity.Account} for a given role.
     *
     * @param role the role which the account is searched for {@link com.medimon.constants.Role}
     * @return a list of {@link com.medimon.entity.Account} instances
     */
    List<User> findAllByAccountRole(String role);
}
