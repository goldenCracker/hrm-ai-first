import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AppDetailContentComponent } from './detail-content.component';

@Component({
  selector: 'app-detail-content-host',
  imports: [AppDetailContentComponent],
  template: `
    <app-detail-content>
      <section class="projected-card">Projected card</section>
      <div class="projected-note">Projected note</div>
    </app-detail-content>
  `
})
class DetailContentHostComponent {}

describe('AppDetailContentComponent', () => {
  let fixture: ComponentFixture<DetailContentHostComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailContentHostComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DetailContentHostComponent);
  });

  it('projects the provided content inside the wrapper host', () => {
    fixture.detectChanges();

    const wrapper = fixture.nativeElement.querySelector('app-detail-content') as HTMLElement;
    const contentSurface = wrapper.querySelector('.detail-content') as HTMLElement | null;
    const projectedCard = contentSurface?.querySelector('.projected-card') as HTMLElement | null;
    const projectedNote = contentSurface?.querySelector('.projected-note') as HTMLElement | null;

    expect(wrapper).not.toBeNull();
    expect(contentSurface).not.toBeNull();
    expect(projectedCard?.textContent?.trim()).toBe('Projected card');
    expect(projectedNote?.textContent?.trim()).toBe('Projected note');
  });
});
