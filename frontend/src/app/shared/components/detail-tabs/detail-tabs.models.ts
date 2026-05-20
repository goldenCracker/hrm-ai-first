export interface DetailTabItem {
  readonly id: string;
  readonly label: string;
  readonly icon?: string;
  readonly badge?: string;
  readonly badgeAriaLabel?: string;
  readonly disabled?: boolean;
  readonly locked?: boolean;
  readonly title?: string;
}
