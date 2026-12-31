package org.polling.pollingapp.repositories;

import org.polling.pollingapp.model.SavedPoll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavedPollRepository extends JpaRepository<SavedPoll, Long> {

	boolean existsByUserIdAndPollId(Long userId, Long pollId);

	void deleteByUserIdAndPollId(Long userId, Long pollId);

	void deleteByPollId(Long pollId);
}
