import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

import type { AuthTokens, LoginRequest, RegisterRequest, User } from '@/types/user';
import * as authApi from '@/api/auth';

interface AuthState {
  user: User | null;
  tokens: AuthTokens | null;
  isAuthenticated: boolean;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => void;
  setSession: (user: User, tokens: AuthTokens) => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      tokens: null,
      isAuthenticated: false,
      login: async (payload) => {
        const result = await authApi.login(payload);
        set({ user: result.user, tokens: result.tokens, isAuthenticated: true });
      },
      register: async (payload) => {
        const result = await authApi.register(payload);
        set({ user: result.user, tokens: result.tokens, isAuthenticated: true });
      },
      logout: () => set({ user: null, tokens: null, isAuthenticated: false }),
      setSession: (user, tokens) => set({ user, tokens, isAuthenticated: true }),
    }),
    {
      name: 'wedding-auth',
      storage: createJSONStorage(() => localStorage),
    },
  ),
);
