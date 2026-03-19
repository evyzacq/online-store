import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

export type AppLanguage = 'zh-CN' | 'en';

interface AppState {
  language: AppLanguage;
  setLanguage: (language: AppLanguage) => void;
}

export const useAppStore = create<AppState>()(
  persist(
    (set) => ({
      language: 'zh-CN',
      setLanguage: (language) => set({ language }),
    }),
    {
      name: 'wedding-app',
      storage: createJSONStorage(() => localStorage),
    },
  ),
);
