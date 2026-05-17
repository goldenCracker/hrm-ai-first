import { TestBed } from '@angular/core/testing';

import { RejectLeaveRequestDialogComponent } from './reject-leave-request-dialog.component';

describe('RejectLeaveRequestDialogComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('shows the required validation when the textarea is empty', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.componentRef.setInput('open', true);
    fixture.detectChanges();

    const textarea = fixture.nativeElement.querySelector('textarea') as HTMLTextAreaElement;
    markAsTouched(textarea);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('La motivazione e obbligatoria');
  });

  it('shows the max length validation when the textarea exceeds 1000 characters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.componentRef.setInput('open', true);
    fixture.detectChanges();

    const textarea = fixture.nativeElement.querySelector('textarea') as HTMLTextAreaElement;
    setTextareaValue(textarea, 'A'.repeat(1001));
    markAsTouched(textarea);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Massimo 1000 caratteri');
  });

  it('emits confirmed only when the form is valid and trims the value', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    const confirmed = vi.fn();
    fixture.componentInstance.confirmed.subscribe(confirmed);
    fixture.componentRef.setInput('open', true);
    fixture.detectChanges();

    clickButtonByExactText(fixture.nativeElement as HTMLElement, 'Rifiuta');
    fixture.detectChanges();
    expect(confirmed).not.toHaveBeenCalled();

    const textarea = fixture.nativeElement.querySelector('textarea') as HTMLTextAreaElement;
    setTextareaValue(textarea, '  Motivazione valida  ');
    fixture.detectChanges();

    clickButtonByExactText(fixture.nativeElement as HTMLElement, 'Rifiuta');

    expect(confirmed).toHaveBeenCalledWith('Motivazione valida');
  });

  it('emits cancelled when the dialog is closed', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    const cancelled = vi.fn();
    fixture.componentInstance.cancelled.subscribe(cancelled);
    fixture.componentRef.setInput('open', true);
    fixture.detectChanges();

    clickButtonByExactText(fixture.nativeElement as HTMLElement, 'Annulla');

    expect(cancelled).toHaveBeenCalledTimes(1);
  });
});

async function createFixture() {
  await TestBed.configureTestingModule({
    imports: [RejectLeaveRequestDialogComponent]
  }).compileComponents();

  return TestBed.createComponent(RejectLeaveRequestDialogComponent);
}

function clickButtonByExactText(root: HTMLElement, text: string): void {
  const button = Array.from(root.querySelectorAll('button'))
    .find((candidate) => (candidate.textContent ?? '').trim() === text);

  expect(button).toBeDefined();
  button?.dispatchEvent(new MouseEvent('click', { bubbles: true }));
}

function setTextareaValue(textarea: HTMLTextAreaElement, value: string): void {
  textarea.value = value;
  textarea.dispatchEvent(new Event('input', { bubbles: true }));
}

function markAsTouched(textarea: HTMLTextAreaElement): void {
  textarea.dispatchEvent(new Event('blur', { bubbles: true }));
}
