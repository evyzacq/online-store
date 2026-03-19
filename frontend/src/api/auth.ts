import type { AuthTokens, LoginRequest, RegisterRequest, User } from '@/types/user';
import { delay, mockUser } from './mockData';
import { apiClient, unwrap } from './client';

export interface AuthResult {
  user: User;
  tokens: AuthTokens;
}

const buildTokens = (userId: number): AuthTokens => ({
  accessToken: `access-${userId}-${Date.now()}`,
  refreshToken: `refresh-${userId}-${Date.now()}`,
});

const buildUser = (payload: {
  userId: number;
  username: string;
  avatar?: string;
}): User => ({
  ...mockUser,
  id: payload.userId,
  username: payload.username,
  nickname: payload.username,
  avatar: payload.avatar,
});

export const login = async (payload: LoginRequest): Promise<AuthResult> => {
  try {
    const response = await apiClient.post('/v1/auth/login', payload);
    const data = unwrap<{
      userId: number;
      username: string;
      avatar?: string;
      accessToken: string;
      refreshToken: string;
    }>(response);
    return {
      user: buildUser(data),
      tokens: {
        accessToken: data.accessToken,
        refreshToken: data.refreshToken,
      },
    };
  } catch {
    return delay({ user: mockUser, tokens: buildTokens(mockUser.id) });
  }
};

export const register = async (payload: RegisterRequest): Promise<AuthResult> => {
  try {
    const response = await apiClient.post('/v1/auth/register', {
      username: payload.account,
      password: payload.password,
      phone: '',
      email: '',
    });
    const data = unwrap<{
      userId: number;
      username: string;
      avatar?: string;
      accessToken: string;
      refreshToken: string;
    }>(response);
    return {
      user: buildUser(data),
      tokens: {
        accessToken: data.accessToken,
        refreshToken: data.refreshToken,
      },
    };
  } catch {
    return delay({ user: mockUser, tokens: buildTokens(mockUser.id) });
  }
};

export const refreshToken = async (token?: string): Promise<AuthTokens> => {
  try {
    const response = await apiClient.post('/v1/auth/refresh', {
      refreshToken: token ?? buildTokens(mockUser.id).refreshToken,
    });
    const data = unwrap<{
      accessToken: string;
      refreshToken: string;
    }>(response);
    return {
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
    };
  } catch {
    return delay(buildTokens(mockUser.id));
  }
};
