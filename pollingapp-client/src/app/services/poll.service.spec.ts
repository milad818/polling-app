import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { PollService } from './poll.service';

describe('PollService saved polls', () => {
  let service: PollService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [PollService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PollService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it("loads the current user's saved polls", () => {
    service.getSavedPolls().subscribe();
    const request = http.expectOne('http://localhost:8080/api/polls/saved');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('saves a poll', () => {
    service.savePoll(12).subscribe();
    const request = http.expectOne('http://localhost:8080/api/polls/12/save');
    expect(request.request.method).toBe('POST');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('removes a saved poll', () => {
    service.unsavePoll(12).subscribe();
    const request = http.expectOne('http://localhost:8080/api/polls/12/save');
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });
});
