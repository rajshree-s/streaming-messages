package fakePost.repository;

import fakePost.Entity.MessageIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageIndexRepository extends JpaRepository<MessageIndex, String> {
}
