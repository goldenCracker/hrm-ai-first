import { Component, ElementRef, EventEmitter, Input, Output, QueryList, ViewChildren } from '@angular/core';

import { DetailTabItem } from './detail-tabs.models';

@Component({
  selector: 'app-detail-tabs',
  templateUrl: './detail-tabs.component.html',
  styleUrl: './detail-tabs.component.scss'
})
export class DetailTabsComponent {
  @Input() ariaLabel = '';
  @Input() tabs: readonly DetailTabItem[] = [];
  @Input() activeTabId = '';

  @Output() activeTabChange = new EventEmitter<string>();

  @ViewChildren('tabButton') private readonly tabButtons?: QueryList<ElementRef<HTMLButtonElement>>;

  protected isActive(tabId: string): boolean {
    return this.activeTabId === tabId;
  }

  protected isUnavailable(tab: DetailTabItem): boolean {
    return tab.disabled === true || tab.locked === true;
  }

  protected tabIndex(tab: DetailTabItem): number {
    if (this.isUnavailable(tab)) {
      return -1;
    }

    return this.isActive(tab.id) ? 0 : -1;
  }

  protected selectTab(tab: DetailTabItem): void {
    if (this.isUnavailable(tab) || this.isActive(tab.id)) {
      return;
    }

    this.activeTabChange.emit(tab.id);
  }

  protected handleKeydown(event: KeyboardEvent, tab: DetailTabItem): void {
    if (this.isUnavailable(tab)) {
      return;
    }

    const enabledTabs = this.tabs.filter((candidate) => !this.isUnavailable(candidate));
    if (enabledTabs.length < 2) {
      return;
    }

    const currentIndex = enabledTabs.findIndex((candidate) => candidate.id === tab.id);
    if (currentIndex < 0) {
      return;
    }

    let nextTab: DetailTabItem | null = null;
    switch (event.key) {
      case 'ArrowRight':
        nextTab = enabledTabs[(currentIndex + 1) % enabledTabs.length];
        break;
      case 'ArrowLeft':
        nextTab = enabledTabs[(currentIndex - 1 + enabledTabs.length) % enabledTabs.length];
        break;
      case 'Home':
        nextTab = enabledTabs[0];
        break;
      case 'End':
        nextTab = enabledTabs[enabledTabs.length - 1];
        break;
      default:
        return;
    }

    event.preventDefault();
    this.activeTabChange.emit(nextTab.id);
    queueMicrotask(() => this.focusTab(nextTab.id));
  }

  private focusTab(tabId: string): void {
    const button = this.tabButtons
      ?.find((candidate) => candidate.nativeElement.dataset['tabId'] === tabId)
      ?.nativeElement;

    button?.focus();
  }
}
