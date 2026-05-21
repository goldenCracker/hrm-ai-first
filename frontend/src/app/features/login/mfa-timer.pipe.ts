import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'mfaTimer',
  standalone: true
})
export class MfaTimerPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    const totalSeconds = Math.max(0, Math.floor(value ?? 0));
    const minutes = Math.floor(totalSeconds / 60);
    const seconds = totalSeconds % 60;

    return `${minutes}:${String(seconds).padStart(2, '0')}`;
  }
}
