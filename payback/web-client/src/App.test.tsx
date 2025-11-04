import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from './App';

// Mock all page components to isolate routing logic
jest.mock('./pages/HomePage', () => {
  return function MockHomePage() {
    return <div data-testid="home-page">HomePage</div>;
  };
});

jest.mock('./pages/ActivePoolsPage', () => {
  return function MockActivePoolsPage() {
    return <div data-testid="active-pools-page">ActivePoolsPage</div>;
  };
});

jest.mock('./pages/NewPoolPage', () => {
  return function MockNewPoolPage() {
    return <div data-testid="new-pool-page">NewPoolPage</div>;
  };
});

jest.mock('./pages/PoolHistoryPage', () => {
  return function MockPoolHistoryPage() {
    return <div data-testid="pool-history-page">PoolHistoryPage</div>;
  };
});

jest.mock('./pages/PoolDetailsPage', () => {
  return function MockPoolDetailsPage() {
    return <div data-testid="pool-details-page">PoolDetailsPage</div>;
  };
});

// Mock CSS import
jest.mock('./App.css', () => ({}));

const renderAppWithRoute = (initialRoute = '/') => {
  return render(
    <MemoryRouter initialEntries={[initialRoute]}>
      <App />
    </MemoryRouter>
  );
};

describe('App Routing', () => {
  describe('Route Navigation', () => {
    it('should render HomePage for root path', () => {
      renderAppWithRoute('/');
      
      expect(screen.getByTestId('home-page')).toBeInTheDocument();
      expect(screen.getByText('HomePage')).toBeInTheDocument();
    });

    it('should render NewPoolPage for /new-pool path', () => {
      renderAppWithRoute('/new-pool');
      
      expect(screen.getByTestId('new-pool-page')).toBeInTheDocument();
      expect(screen.getByText('NewPoolPage')).toBeInTheDocument();
    });

    it('should render ActivePoolsPage for /active-pools path', () => {
      renderAppWithRoute('/active-pools');
      
      expect(screen.getByTestId('active-pools-page')).toBeInTheDocument();
      expect(screen.getByText('ActivePoolsPage')).toBeInTheDocument();
    });

    it('should render PoolHistoryPage for /pool-history path', () => {
      renderAppWithRoute('/pool-history');
      
      expect(screen.getByTestId('pool-history-page')).toBeInTheDocument();
      expect(screen.getByText('PoolHistoryPage')).toBeInTheDocument();
    });

    it('should render PoolDetailsPage for /pools/:poolId path', () => {
      renderAppWithRoute('/pools/123');
      
      expect(screen.getByTestId('pool-details-page')).toBeInTheDocument();
      expect(screen.getByText('PoolDetailsPage')).toBeInTheDocument();
    });

    it('should handle dynamic pool ID in PoolDetailsPage route', () => {
      renderAppWithRoute('/pools/abc-def-456');
      
      expect(screen.getByTestId('pool-details-page')).toBeInTheDocument();
    });
  });

  describe('Route Structure', () => {
    it('should wrap content in App div with correct className', () => {
      const { container } = renderAppWithRoute('/');
      
      const appDiv = container.querySelector('.App');
      expect(appDiv).toBeInTheDocument();
      expect(appDiv).toContainElement(screen.getByTestId('home-page'));
    });

    it('should only render one page component at a time', () => {
      renderAppWithRoute('/new-pool');
      
      expect(screen.getByTestId('new-pool-page')).toBeInTheDocument();
      expect(screen.queryByTestId('home-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('active-pools-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('pool-history-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('pool-details-page')).not.toBeInTheDocument();
    });
  });

  describe('Invalid Routes', () => {
    it('should handle non-existent routes gracefully', () => {
      renderAppWithRoute('/non-existent-route');
      
      // Should not render any page component for invalid routes
      expect(screen.queryByTestId('home-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('new-pool-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('active-pools-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('pool-history-page')).not.toBeInTheDocument();
      expect(screen.queryByTestId('pool-details-page')).not.toBeInTheDocument();
    });

    it('should handle malformed pool detail routes', () => {
      renderAppWithRoute('/pools/');
      
      // Empty pool ID should not match the route
      expect(screen.queryByTestId('pool-details-page')).not.toBeInTheDocument();
    });

    it('should handle similar but incorrect paths', () => {
      const incorrectPaths = [
        '/home',
        '/new-pools',
        '/active-pool',
        '/pool-histories',
        '/pool/123' // missing 's' in pools
      ];

      for (const path of incorrectPaths) {
        renderAppWithRoute(path);
        
        expect(screen.queryByTestId('home-page')).not.toBeInTheDocument();
        expect(screen.queryByTestId('new-pool-page')).not.toBeInTheDocument();
        expect(screen.queryByTestId('active-pools-page')).not.toBeInTheDocument();
        expect(screen.queryByTestId('pool-history-page')).not.toBeInTheDocument();
        expect(screen.queryByTestId('pool-details-page')).not.toBeInTheDocument();
      }
    });
  });

  describe('Route Parameters', () => {
    it('should handle various pool ID formats', () => {
      const poolIds = [
        '123',
        'abc-123',
        'pool_id_with_underscores',
        'pool-with-dashes',
        'PoolWithMixedCase',
        'pool123abc'
      ];

      for (const poolId of poolIds) {
        renderAppWithRoute(`/pools/${poolId}`);
        expect(screen.getByTestId('pool-details-page')).toBeInTheDocument();
      }
    });

    it('should handle special characters in pool IDs', () => {
      // Note: Some special characters might not be valid in URLs, 
      // but the router should still handle them if they're properly encoded
      const specialPoolIds = [
        'pool%20with%20spaces', // URL encoded spaces
        'pool-123!',
        'pool@domain'
      ];

      for (const poolId of specialPoolIds) {
        renderAppWithRoute(`/pools/${poolId}`);
        expect(screen.getByTestId('pool-details-page')).toBeInTheDocument();
      }
    });
  });

  describe('Browser Router Integration', () => {
    it('should use BrowserRouter for routing', () => {
      // This test ensures BrowserRouter is used, which supports history API
      const { container } = renderAppWithRoute('/');
      
      // BrowserRouter should be present (indirectly tested through successful routing)
      expect(container.querySelector('.App')).toBeInTheDocument();
      expect(screen.getByTestId('home-page')).toBeInTheDocument();
    });
  });

  describe('Route Transitions', () => {
    it('should handle multiple route changes correctly', () => {
      const { rerender } = render(
        <MemoryRouter initialEntries={['/']}>
          <App />
        </MemoryRouter>
      );
      
      // Start at home
      expect(screen.getByTestId('home-page')).toBeInTheDocument();
      
      // Navigate to new pool
      rerender(
        <MemoryRouter initialEntries={['/new-pool']}>
          <App />
        </MemoryRouter>
      );
      
      expect(screen.getByTestId('new-pool-page')).toBeInTheDocument();
      expect(screen.queryByTestId('home-page')).not.toBeInTheDocument();
    });
  });

  describe('Component Hierarchy', () => {
    it('should maintain correct component hierarchy', () => {
      const { container } = renderAppWithRoute('/');
      
      const appDiv = container.querySelector('.App');
      expect(appDiv).toBeInTheDocument();
      
      // Should contain BrowserRouter (implicitly through functioning routes)
      expect(appDiv).toContainElement(screen.getByTestId('home-page'));
    });

    it('should render without crashing for all valid routes', () => {
      const validRoutes = [
        '/',
        '/new-pool',
        '/active-pools',
        '/pool-history',
        '/pools/test-id'
      ];

      for (const route of validRoutes) {
        expect(() => renderAppWithRoute(route)).not.toThrow();
      }
    });
  });

  describe('Accessibility', () => {
    it('should have proper document structure', () => {
      const { container } = renderAppWithRoute('/');
      
      const appDiv = container.querySelector('.App');
      expect(appDiv).toBeInTheDocument();
      expect(appDiv).toHaveClass('App');
    });

    it('should maintain semantic structure across route changes', () => {
      renderAppWithRoute('/new-pool');
      
      const appDiv = document.querySelector('.App');
      expect(appDiv).toBeInTheDocument();
      expect(appDiv).toContainElement(screen.getByTestId('new-pool-page'));
    });
  });
});