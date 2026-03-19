import { describe, expect, it } from 'vitest';
import { login, refreshToken, register } from '@/api/auth';
import { mockUser } from '@/api/mockData';

describe('auth api mock', () => {
  it('returns the demo user on login', async () => {
    const result = await login({ account: 'luna.wedding', password: 'password123' });

    expect(result.user.id).toBe(mockUser.id);
    expect(result.tokens.accessToken).toContain(`access-${mockUser.id}`);
  });

  it('returns fresh tokens when refreshing', async () => {
    const tokens = await refreshToken();

    expect(tokens.refreshToken).toContain(`refresh-${mockUser.id}`);
  });

  it('reuses the demo user for registration', async () => {
    const result = await register({
      account: 'new.user',
      password: 'password123',
      confirmPassword: 'password123',
    });

    expect(result.user.username).toBe(mockUser.username);
  });
});
