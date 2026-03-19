import type { FormEvent } from 'react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/store/authStore';

export default function Login() {
  const login = useAuthStore((state) => state.login);
  const user = useAuthStore((state) => state.user);
  const navigate = useNavigate();
  const [account, setAccount] = useState('luna.wedding');
  const [password, setPassword] = useState('password123');

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    await login({ account, password });
    navigate('/');
  };

  return (
    <div className="page">
      <div className="container auth-container">
        <section className="glass-card auth-card">
          <p className="eyebrow">Account</p>
          <h1 className="section-title section-title--sm">Sign in to continue</h1>
          <p className="section-subtitle">
            This page uses the mock auth store and keeps session data in local storage.
          </p>

          <form className="auth-form" onSubmit={handleSubmit}>
            <input
              className="field"
              onChange={(event) => setAccount(event.target.value)}
              placeholder="Username / phone / email"
              value={account}
            />
            <input
              className="field"
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Password"
              type="password"
              value={password}
            />
            <button className="btn-primary" type="submit">
              Login
            </button>
          </form>

          {user && (
            <div className="checkout-result">
              <strong>Signed in as {user.nickname}</strong>
              <p className="muted">
                Points: {user.points} / Level {user.level}
              </p>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
