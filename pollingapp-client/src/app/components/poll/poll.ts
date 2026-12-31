import {
  Component,
  OnInit,
  OnChanges,
  SimpleChanges,
  ChangeDetectorRef,
  inject,
  HostListener,
  Input,
} from '@angular/core';
import { PollService } from '../../services/poll.service';
import { Poll } from '../../models/poll.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-poll',
  imports: [CommonModule, FormsModule],
  templateUrl: './poll.html',
  styleUrl: './poll.css',
})
export class PollComponent implements OnInit, OnChanges {
  // New poll is initialized with two options - a poll can have at least 2 options
  newPoll: Poll = {
    id: 0,
    question: '',
    options: [
      { optText: '', voteCount: 0 },
      { optText: '', voteCount: 0 },
    ],
  };

  polls: Poll[] = [];

  @Input() view: 'all' | 'mine' | 'saved' = 'all';
  @Input() showCreate = false;

  searchQuery = '';
  pollsLoading = false;
  pollsError = '';
  savedPollIds = new Set<number>();
  savingPollIds = new Set<number>();
  savedPollsLoading = false;
  savedPollsError = '';
  saveError = '';

  get filteredPolls(): Poll[] {
    let result = this.polls;
    if (this.view === 'mine') {
      result = result.filter((p) => this.isOwnPoll(p));
    } else if (this.view === 'saved') {
      result = result.filter((p) => this.isSaved(p.id));
    }
    const q = this.searchQuery.trim().toLowerCase();
    if (q) {
      result = result.filter((p) => p.question.toLowerCase().includes(q));
    }
    return result;
  }

  // Confirmation modal state
  showDeleteConfirmation = false;
  pollToDelete: number | null = null;

  // Track which option the current user voted for, per poll
  // Record<K, V> is equivalent to { [key: K]: V } but is more idiomatic
  // TypeScript — prefer it for plain key-value maps.
  userVotes: Record<number, number> = {};

  private pollService = inject(PollService);
  private cdr = inject(ChangeDetectorRef);
  private authService = inject(AuthService);

  // Use ngOnInit for initialization logic
  ngOnInit(): void {
    this.loadPolls();
    this.loadSavedPolls();
  }

  // Reset search whenever the parent switches the view
  // The ngOnChanges lifecycle hook is designed specifically to track changes to data-bound @Input() properties.
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['view'] && !changes['view'].firstChange) {
      this.searchQuery = '';
      this.cdr.detectChanges();
    }
  }

  get currentUserId(): number | null {
    return this.authService.getUserId();
  }

  // Calculate total votes for a poll
  getTotalVotes(poll: Poll): number {
    return poll.options.reduce((sum, opt) => sum + opt.voteCount, 0);
  }

  // Calculate percentage for an option
  getPercentage(poll: Poll, optionIndex: number): number {
    const total = this.getTotalVotes(poll);
    if (total === 0) return 0;
    return Math.round((poll.options[optionIndex].voteCount / total) * 100);
  }

  // Format the creation date
  formatDate(dateStr?: string): string {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  }

  isOwnPoll(poll: Poll): boolean {
    return !!poll.owner && poll.owner.id === this.currentUserId;
  }

  isSaved(pollId: number): boolean {
    return this.savedPollIds.has(pollId);
  }

  loadSavedPolls(): void {
    this.savedPollsLoading = true;
    this.savedPollsError = '';
    this.pollService.getSavedPolls().subscribe({
      next: (polls) => {
        this.savedPollIds = new Set(polls.map((poll) => poll.id));
        this.savedPollsLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.savedPollsLoading = false;
        this.savedPollsError = 'Could not load saved polls.';
        this.cdr.detectChanges();
      },
    });
  }

  toggleSave(event: Event, pollId: number): void {
    event.stopPropagation();
    if (this.savedPollsLoading || this.savedPollsError || this.savingPollIds.has(pollId)) return;

    const wasSaved = this.isSaved(pollId);
    this.savingPollIds.add(pollId);
    this.saveError = '';
    const request = wasSaved
      ? this.pollService.unsavePoll(pollId)
      : this.pollService.savePoll(pollId);
    request
      .pipe(
        finalize(() => {
          this.savingPollIds.delete(pollId);
          this.cdr.detectChanges();
        }),
      )
      .subscribe({
        next: () => {
          if (wasSaved) {
            this.savedPollIds.delete(pollId);
          } else {
            this.savedPollIds.add(pollId);
          }
        },
        error: () => {
          this.saveError = 'Could not update the saved poll. Please try again.';
        },
      });
  }

  // Fetch data from the database
  loadPolls() {
    this.pollsLoading = true;
    this.pollsError = '';
    this.pollService.getPolls().subscribe({
      next: (data) => {
        this.polls = [...data];
        this.pollsLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error fetching polls:', err);
        this.pollsLoading = false;
        this.pollsError = 'Could not load polls.';
        this.cdr.detectChanges();
      },
    });
  }

  // Create and inject a new poll into database
  createPoll() {
    // Prefix with _ to indicate the id is intentionally discarded — we let
    // the database assign a real id on insert.
    const { id: _id, ...pollData } = this.newPoll;

    this.pollService.createPoll(pollData as Poll).subscribe({
      next: (newPoll) => {
        this.polls = [...this.polls, newPoll];
        this.resetPoll();
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error creating a new poll:', err);
      },
    });
  }

  resetPoll() {
    this.newPoll = {
      id: 0,
      question: '',
      options: [
        { optText: '', voteCount: 0 },
        { optText: '', voteCount: 0 },
      ],
    };
  }

  doVote(pollId: number, optionIndex: number) {
    this.pollService.doVote(pollId, optionIndex).subscribe({
      next: () => {
        // Reload polls to get accurate counts from server
        this.loadPolls();
      },
      error: (err) => {
        console.error('Error voting: ', err);
      },
    });
  }

  // Increment number of options when creating a new poll (max 4)
  addOption() {
    if (this.newPoll.options.length < 4) {
      this.newPoll.options.push({ optText: '', voteCount: 0 });
    }
  }

  removeOption() {
    if (this.newPoll.options.length > 2) {
      this.newPoll.options.pop();
    }
  }

  // Delete a poll from the database
  deletePoll(pollId: number) {
    this.pollToDelete = pollId;
    this.showDeleteConfirmation = true;
  }

  // Confirm deletion
  confirmDelete() {
    if (this.pollToDelete !== null) {
      const pollId = this.pollToDelete;
      this.pollService.deletePoll(pollId).subscribe({
        next: () => {
          this.polls = this.polls.filter((p) => p.id !== pollId);
          this.savedPollIds.delete(pollId);
          console.log('Poll deleted successfully');
          this.cancelDelete();
        },
        error: (err) => {
          console.error('Error deleting poll:', err);
          this.cancelDelete();
        },
      });
    }
  }

  // Cancel deletion
  cancelDelete() {
    this.showDeleteConfirmation = false;
    this.pollToDelete = null;
    this.cdr.detectChanges();
  }

  // Close the delete modal when the user presses Escape.
  // Using @HostListener on the document means no div needs role="button" or
  // tabindex just to handle keyboard dismissal — the component itself listens.
  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.showDeleteConfirmation) {
      this.cancelDelete();
    }
  }
}
