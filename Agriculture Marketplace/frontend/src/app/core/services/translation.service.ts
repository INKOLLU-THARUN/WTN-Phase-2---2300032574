import { Injectable, signal, computed } from '@angular/core';
import {
  BASE_EN,
  SCHEDULED_INDIAN_LANGUAGES,
  ScheduledLanguage,
  UI_TRANSLATIONS
} from '../i18n/translations';

const LANG_STORAGE_KEY = 'agribharat_preferred_lang';

@Injectable({ providedIn: 'root' })
export class TranslationService {
  readonly languages: ScheduledLanguage[] = SCHEDULED_INDIAN_LANGUAGES;
  readonly currentLangCode = signal<string>(localStorage.getItem(LANG_STORAGE_KEY) || 'en');

  readonly currentLanguage = computed(() =>
    this.languages.find(l => l.code === this.currentLangCode()) ?? this.languages[0]
  );

  constructor() {
    this.applyDocumentDirection(this.currentLangCode());
  }

  setLanguage(code: string): void {
    const found = this.languages.find(l => l.code === code) ?? this.languages[0];
    this.currentLangCode.set(found.code);
    localStorage.setItem(LANG_STORAGE_KEY, found.code);
    this.applyDocumentDirection(found.code);
  }

  t(key: string): string {
    const lang = this.currentLangCode();
    const bundle = UI_TRANSLATIONS[lang] ?? BASE_EN;
    return bundle[key] ?? BASE_EN[key] ?? key;
  }

  private applyDocumentDirection(code: string): void {
    const lang = this.languages.find(l => l.code === code);
    const dir = lang?.rtl ? 'rtl' : 'ltr';
    if (typeof document !== 'undefined') {
      document.documentElement.dir = dir;
      document.documentElement.lang = code;
    }
  }
}
