package org.polling.pollingapp.controller;

import org.polling.pollingapp.model.Poll;
import org.polling.pollingapp.model.User;
import org.polling.pollingapp.request.Vote;
import org.polling.pollingapp.response.PollResponse;
import org.polling.pollingapp.services.PollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// The Controller/API Layer is implemented here
// It tells Spring to take the JSON or XML data from the body of an HTTP request and "deserialize" it into a Java object.
@RestController
@RequestMapping("/api/polls")
public class PollController {
	private final PollService pollService; // When a field is final, it must be initialized in the constructor. This
											// strongly encourages using constructor-based injection over field
											// injection.

	public PollController(PollService pollService) {
		this.pollService = pollService;
	}

	// Create a new poll - requires authentication, sets the owner automatically
	@PostMapping
	public PollResponse createPoll(@RequestBody Poll poll, @AuthenticationPrincipal User currentUser) {
		return PollResponse.from(pollService.savePoll(poll, currentUser));
	}

	// If you put a URL in both, they concatenate (join together)
	// If you leave @GetMapping empty, it defaults to the URL defined in the
	// @RequestMapping
	@GetMapping("/all")
	public List<PollResponse> getPolls() {
		return pollService.getAllPolls().stream().map(PollResponse::from).toList();
	}

	// ResponseEntity<Poll>: Returns the Poll object, typically serialized into
	// JSON.
	// Use this especially when the client needs to see the deleted or updated state
	// of the resource.
	@GetMapping("/{id}")
	public ResponseEntity<PollResponse> getPollById(@PathVariable Long id) {

		return pollService.getPollById(id)
				// Extracts the Poll from Optional<Poll> and wraps it in a ResponseEntity
				.map(PollResponse::from).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	// Get all polls created by the authenticated user
	@GetMapping("/my")
	public List<PollResponse> getMyPolls(@AuthenticationPrincipal User currentUser) {
		return pollService.getPollsByOwner(currentUser.getId()).stream().map(PollResponse::from).toList();
	}

	@GetMapping("/saved")
	public List<PollResponse> getSavedPolls(@AuthenticationPrincipal User currentUser) {
		return pollService.getSavedPolls(currentUser).stream().map(PollResponse::from).toList();
	}

	@PostMapping("/{id}/save")
	public ResponseEntity<Void> savePoll(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
		pollService.savePollForUser(id, currentUser);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{id}/save")
	public ResponseEntity<Void> unsavePoll(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
		pollService.unsavePollForUser(id, currentUser);
		return ResponseEntity.noContent().build();
	}

	// Update a poll - only the owner can update their poll
	// Chose to return the updated state of the resource
	@PutMapping("/{id}")
	public ResponseEntity<PollResponse> updatePoll(@PathVariable Long id, @RequestBody Poll poll,
			@AuthenticationPrincipal User currentUser) {
		Poll updated = pollService.updatePoll(id, poll, currentUser);
		return ResponseEntity.ok(PollResponse.from(updated));
	}

	// Vote on a poll - requires authentication
	// Users can change their vote (old option -1, new option +1)
	@PostMapping("/vote")
	public void doVote(@RequestBody Vote vote, @AuthenticationPrincipal User currentUser) {
		pollService.doVote(vote.getPollId(), vote.getOptionIndex(), currentUser);
	}

	// Delete a poll - only the owner can delete their poll
	// Chose not to return the final state, but just an empty body with a specific
	// HTTP status code
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePoll(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
		pollService.deletePoll(id, currentUser);
		return ResponseEntity.noContent().build(); // the HTTP standard for successful deletion
	}
}
