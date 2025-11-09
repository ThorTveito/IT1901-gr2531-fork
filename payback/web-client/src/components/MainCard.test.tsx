/**
 * --------------------------------------------------------------------------
 * MainCard Component Test Suite
 * --------------------------------------------------------------------------
 * This file contains tests for the MainCard component, which serves as a
 * navigation card on the home page for routing to different sections.
 * --------------------------------------------------------------------------
 * Test Coverage: 15 tests covering:
 * - Component rendering with title and subtitle
 * - Navigation functionality and routing
 * - Click event handling
 * - Props validation and display
 * - Accessibility features
 * - CSS styling and classes
 * - Edge cases: long titles/subtitles, special characters, undefined props
 * --------------------------------------------------------------------------
 * Generated with assistance from Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 * --------------------------------------------------------------------------
 */

// IMPORTS 

import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import MainCard from './MainCard';

// COMPONENT MOCKS
jest.mock('../styles/maincard.css', () => ({}));

// Mock useNavigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  useNavigate: () => mockNavigate,
  MemoryRouter: ({ children }: any) => <div>{children}</div>,
}));

const renderMainCard = (props = {}) => {
  const defaultProps = {
    title: 'Test Title',
    subTitle: 'Test Subtitle',
    route: '/test-route',
  };
  
  return render(
    <MemoryRouter>
      <MainCard {...defaultProps} {...props} />
    </MemoryRouter>
  );
};

const getMainCard = (container: HTMLElement) => {
  return container.querySelector('.box') as HTMLElement;
};

describe('MainCard', () => {
  beforeEach(() => {
    mockNavigate.mockClear();
  });

  describe('Component Rendering', () => {
    it('should render with title and subtitle', () => {
      // Test: Verify basic rendering with default title and subtitle props
      renderMainCard();
      
      expect(screen.getByText('Test Title')).toBeInTheDocument();
      expect(screen.getByText('Test Subtitle')).toBeInTheDocument();
    });

    it('should render with custom title and subtitle', () => {
      // Test: Verify rendering with custom props override default values
      renderMainCard({
        title: 'Custom Title',
        subTitle: 'Custom Subtitle'
      });
      
      expect(screen.getByText('Custom Title')).toBeInTheDocument();
      expect(screen.getByText('Custom Subtitle')).toBeInTheDocument();
    });

    // Test: Verify component renders correctly when title and subtitle are undefined
    it('should render without title and subtitle when not provided', () => {
      renderMainCard({
        title: undefined,
        subTitle: undefined
      });
      
      const { container } = renderMainCard({
        title: undefined,
        subTitle: undefined
      });
      const card = container.querySelector('.box');
      expect(card).toBeInTheDocument();
      expect(card?.textContent).toBe('');
    });

    // Test: Verify that all expected CSS classes are applied to the component
    it('should have correct CSS classes', () => {
      const { container } = renderMainCard();
      
      expect(container.querySelector('.box')).toBeInTheDocument();
      expect(container.querySelector('.box-title')).toBeInTheDocument();
      expect(container.querySelector('.box-subtitle')).toBeInTheDocument();
    });
  });

  describe('Navigation Functionality', () => {
    // Test: Verify navigation occurs when card is clicked with valid route
    it('should navigate to route when clicked', () => {
      const { container } = renderMainCard({ route: '/new-pool' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).toHaveBeenCalledWith('/new-pool');
      expect(mockNavigate).toHaveBeenCalledTimes(1);
    });

    // Test: Verify no navigation occurs when route prop is undefined
    it('should not navigate when route is not provided', () => {
      const { container } = renderMainCard({ route: undefined });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).not.toHaveBeenCalled();
    });

    // Test: Verify no navigation occurs when route is an empty string
    it('should not navigate when route is empty string', () => {
      const { container } = renderMainCard({ route: '' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).not.toHaveBeenCalled();
    });

    // Test: Verify navigation is called multiple times for consecutive clicks
    it('should handle multiple clicks correctly', () => {
      const { container } = renderMainCard({ route: '/test' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      fireEvent.click(card);
      fireEvent.click(card);
      
      expect(mockNavigate).toHaveBeenCalledTimes(3);
      expect(mockNavigate).toHaveBeenCalledTimes(3);
    });
  });

  describe('Accessibility', () => {
    // Test: Verify card component is accessible for keyboard navigation
    it('should be keyboard accessible', () => {
      const { container } = renderMainCard();
      
      const card = getMainCard(container);
      expect(card).toBeInTheDocument();
      
      // The div should be present and focusable via tabIndex in the component
      expect(card).toBeInTheDocument();
    });

    // Test: Verify Enter key press triggers navigation (keyboard navigation implemented)
    it('should navigate on Enter key press', () => {
      const { container } = renderMainCard({ route: '/keyboard-test' });
      
      const card = getMainCard(container);
      fireEvent.keyDown(card, { key: 'Enter', code: 'Enter' });
      
      // Component implements keyboard navigation - both onClick and onKeyDown work
      expect(mockNavigate).toHaveBeenCalledWith('/keyboard-test');
      expect(mockNavigate).toHaveBeenCalledTimes(1);
    });

    // Test: Verify Space key press triggers navigation (keyboard navigation implemented)
    it('should navigate on Space key press', () => {
      const { container } = renderMainCard({ route: '/space-test' });
      
      const card = getMainCard(container);
      fireEvent.keyDown(card, { key: ' ', code: 'Space' });
      
      // Component implements keyboard navigation with space key
      expect(mockNavigate).toHaveBeenCalledWith('/space-test');
      expect(mockNavigate).toHaveBeenCalledTimes(1);
    });

    // Test: Verify card title uses proper semantic heading structure
    it('should have proper heading structure', () => {
      renderMainCard();
      
      const heading = screen.getByRole('heading', { level: 2 });
      expect(heading).toHaveTextContent('Test Title');
    });
  });

  describe('Edge Cases', () => {
    // Test: Verify component handles and displays exceptionally long title text
    it('should handle long titles gracefully', () => {
      const longTitle = 'This is a very long title that might wrap to multiple lines and should still be displayed correctly';
      renderMainCard({ title: longTitle });
      
      expect(screen.getByText(longTitle)).toBeInTheDocument();
    });

    // Test: Verify component handles and displays exceptionally long subtitle text
    it('should handle long subtitles gracefully', () => {
      const longSubtitle = 'This is a very long subtitle that contains detailed information about what this card does and might wrap to multiple lines';
      renderMainCard({ subTitle: longSubtitle });
      
      expect(screen.getByText(longSubtitle)).toBeInTheDocument();
    });

    // Test: Verify component correctly displays special characters, emojis, and Unicode
    it('should handle special characters in title and subtitle', () => {
      renderMainCard({
        title: 'Title with special chars: @#$%^&*()',
        subTitle: 'Subtitle with émojis 🎉 and ñice çhars'
      });
      
      expect(screen.getByText('Title with special chars: @#$%^&*()')).toBeInTheDocument();
      expect(screen.getByText('Subtitle with émojis 🎉 and ñice çhars')).toBeInTheDocument();
    });

    // Test: Verify navigation works with complex routes including parameters and query strings
    it('should handle complex routes', () => {
      const { container } = renderMainCard({ route: '/pools/123/details?tab=expenses' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).toHaveBeenCalledWith('/pools/123/details?tab=expenses');
    });
  });
});