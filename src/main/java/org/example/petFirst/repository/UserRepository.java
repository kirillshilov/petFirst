package org.example.petFirst.repository;

import org.example.petFirst.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,String > {
    User findUserByUsername(String login);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id LIKE :id")
    Optional<User> findByIdForUpdate(@Param("id") String id);

    User findUserById(String id);
}
