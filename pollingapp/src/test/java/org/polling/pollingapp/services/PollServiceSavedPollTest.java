package org.polling.pollingapp.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.polling.pollingapp.model.Poll;
import org.polling.pollingapp.model.SavedPoll;
import org.polling.pollingapp.model.User;
import org.polling.pollingapp.repositories.PollRepository;
import org.polling.pollingapp.repositories.SavedPollRepository;
import org.polling.pollingapp.repositories.VoteRecordRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollServiceSavedPollTest {

	@Mock
	private PollRepository pollRepository;

	@Mock
	private VoteRecordRepository voteRecordRepository;

	@Mock
	private SavedPollRepository savedPollRepository;

	@InjectMocks
	private PollService pollService;

	private User user;
	private Poll poll;

	@BeforeEach
	void setUp() {
		user = new User();
		user.setId(7L);
		poll = new Poll();
		poll.setId(12L);
		poll.setQuestion("Which option?");
	}

	@Test
	void savePollForUser_persistsSavedPoll() {
		when(savedPollRepository.existsByUserIdAndPollId(7L, 12L)).thenReturn(false);
		when(pollRepository.findById(12L)).thenReturn(Optional.of(poll));

		pollService.savePollForUser(12L, user);

		verify(savedPollRepository).save(any(SavedPoll.class));
	}

	@Test
	void savePollForUser_isIdempotent() {
		when(savedPollRepository.existsByUserIdAndPollId(7L, 12L)).thenReturn(true);

		pollService.savePollForUser(12L, user);

		verify(savedPollRepository, never()).save(any(SavedPoll.class));
		verifyNoInteractions(pollRepository);
	}

	@Test
	void savePollForUser_throwsWhenPollDoesNotExist() {
		when(savedPollRepository.existsByUserIdAndPollId(7L, 12L)).thenReturn(false);
		when(pollRepository.findById(12L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> pollService.savePollForUser(12L, user)).isInstanceOf(RuntimeException.class)
				.hasMessageContaining("Poll not found");

		verify(savedPollRepository, never()).save(any(SavedPoll.class));
	}

	@Test
	void unsavePollForUser_deletesOnlyCurrentUsersSavedLink() {
		pollService.unsavePollForUser(12L, user);

		verify(savedPollRepository).deleteByUserIdAndPollId(7L, 12L);
	}

	@Test
	void getSavedPolls_returnsCurrentUsersSavedPolls() {
		when(pollRepository.findSavedPollsByUserId(7L)).thenReturn(List.of(poll));

		assertThat(pollService.getSavedPolls(user)).containsExactly(poll);
	}
}
