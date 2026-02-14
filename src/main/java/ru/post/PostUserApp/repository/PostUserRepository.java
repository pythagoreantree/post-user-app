package ru.post.PostUserApp.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ru.post.PostUserApp.domain.User;

@Repository
public interface PostUserRepository extends CrudRepository<User, Long> {
}
