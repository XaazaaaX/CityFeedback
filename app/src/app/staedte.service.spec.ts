import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { StaedteService } from './staedte.service';

describe('StaedteService', () => {
  let service: StaedteService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(StaedteService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    TestBed.resetTestingModule();
  });

  it('lädt die verfügbaren Städte von der API', () => {
    service.ladeStaedte().subscribe();

    const request = http.expectOne('/api/staedte');
    expect(request.request.method).toBe('GET');
    request.flush([{ id: 'stadt-1', name: 'Potsdam' }]);
  });
});
