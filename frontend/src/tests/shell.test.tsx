import '@/i18n';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { Shell } from '@/components/layout/Shell';

describe('shell layout', () => {
  it('renders the storefront chrome and nav labels', () => {
    const router = createMemoryRouter(
      [
        {
          path: '/',
          element: <Shell />,
          children: [{ index: true, element: <div>Home content</div> }],
        },
      ],
      { initialEntries: ['/'] },
    );

    render(<RouterProvider router={router} />);

    expect(screen.getByText('White Atelier')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /(home|首页)/i })).toBeInTheDocument();
    expect(screen.getByText('Cart')).toBeInTheDocument();
    expect(screen.getByText('Private fitting')).toBeInTheDocument();
  });
});
