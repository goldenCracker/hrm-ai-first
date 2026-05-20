import { TestBed } from '@angular/core/testing';

import { DetailTabsComponent } from './detail-tabs.component';

describe('DetailTabsComponent', () => {
  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('renders tabs and emits the selected tab id on click', async () => {
    const fixture = await createFixture();
    const emitSpy = vi.fn();
    fixture.componentInstance.activeTabChange.subscribe(emitSpy);

    fixture.componentRef.setInput('tabs', [
      { id: 'profile', label: 'Profile', icon: 'ki-filled ki-profile-circle' },
      { id: 'related', label: 'Related', badge: '4' }
    ]);
    fixture.componentRef.setInput('activeTabId', 'profile');
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Related');

    expect(emitSpy).toHaveBeenCalledWith('related');
    expect(fixture.nativeElement.textContent).toContain('4');
  });

  it('does not emit events for disabled or locked tabs', async () => {
    const fixture = await createFixture();
    const emitSpy = vi.fn();
    fixture.componentInstance.activeTabChange.subscribe(emitSpy);

    fixture.componentRef.setInput('tabs', [
      { id: 'profile', label: 'Profile' },
      { id: 'residence', label: 'Residence', disabled: true },
      { id: 'related', label: 'Related', locked: true }
    ]);
    fixture.componentRef.setInput('activeTabId', 'profile');
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Residence');
    clickButtonByText(fixture.nativeElement, 'Related');

    expect(emitSpy).not.toHaveBeenCalled();
  });

  it('supports keyboard navigation between enabled tabs', async () => {
    const fixture = await createFixture();
    const emitSpy = vi.fn();
    fixture.componentInstance.activeTabChange.subscribe(emitSpy);

    fixture.componentRef.setInput('tabs', [
      { id: 'profile', label: 'Profile' },
      { id: 'organization', label: 'Organization' },
      { id: 'residence', label: 'Residence', disabled: true },
      { id: 'related', label: 'Related' }
    ]);
    fixture.componentRef.setInput('activeTabId', 'profile');
    fixture.detectChanges();

    const profileButton = buttonByText(fixture.nativeElement, 'Profile');
    expect(profileButton).toBeDefined();
    profileButton?.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight', bubbles: true }));
    profileButton?.dispatchEvent(new KeyboardEvent('keydown', { key: 'End', bubbles: true }));

    expect(emitSpy).toHaveBeenNthCalledWith(1, 'organization');
    expect(emitSpy).toHaveBeenNthCalledWith(2, 'related');
  });
});

async function createFixture() {
  await TestBed.configureTestingModule({
    imports: [DetailTabsComponent]
  }).compileComponents();

  return TestBed.createComponent(DetailTabsComponent);
}

function clickButtonByText(root: HTMLElement, text: string): void {
  const button = buttonByText(root, text);
  expect(button).toBeDefined();
  button?.dispatchEvent(new MouseEvent('click', { bubbles: true }));
}

function buttonByText(root: HTMLElement, text: string): HTMLButtonElement | undefined {
  return Array.from(root.querySelectorAll('button')).find((candidate) =>
    (candidate.textContent ?? '').includes(text)
  ) as HTMLButtonElement | undefined;
}
