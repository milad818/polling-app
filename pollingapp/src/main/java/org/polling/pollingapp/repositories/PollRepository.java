package org.polling.pollingapp.repositories;

import org.polling.pollingapp.model.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
// PollRepository is acting as the Data Access Layer - Querying, Sorting,
// Filtering
// By extending JpaRepository, you are telling Spring Boot: "I want to perform
// database operations on the Poll table, and the primary key is a Long."
public interface PollRepository extends JpaRepository<Poll, Long> {

	// Find all polls created by a specific user
	List<Poll> findByOwnerId(Long ownerId);

	// @Query(...): Tells Spring Data JPA to run this custom query when the repository method below it is called,
	// rather than generating a query automatically from the method name.
	@Query("select savedPoll.poll from SavedPoll savedPoll where savedPoll.user.id = :userId order by savedPoll.savedAt desc")
	List<Poll> findSavedPollsByUserId(@Param("userId") Long userId);
}
