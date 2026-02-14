package ru.post.PostUserApp.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.post.PostUserApp.domain.User;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostUserRepository extends CrudRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.uuid = :uuid")
    Optional<User> findByUuid(@Param("uuid") UUID uuid);
}
