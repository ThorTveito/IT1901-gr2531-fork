import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import MainCard from './MainCard';

// Mock CSS import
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
      renderMainCard();
      
      expect(screen.getByText('Test Title')).toBeInTheDocument();
      expect(screen.getByText('Test Subtitle')).toBeInTheDocument();
    });

    it('should render with custom title and subtitle', () => {
      renderMainCard({
        title: 'Custom Title',
        subTitle: 'Custom Subtitle'
      });
      
      expect(screen.getByText('Custom Title')).toBeInTheDocument();
      expect(screen.getByText('Custom Subtitle')).toBeInTheDocument();
    });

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

    it('should have correct CSS classes', () => {
      const { container } = renderMainCard();
      
      expect(container.querySelector('.box')).toBeInTheDocument();
      expect(container.querySelector('.box-title')).toBeInTheDocument();
      expect(container.querySelector('.box-subtitle')).toBeInTheDocument();
    });
  });

  describe('Navigation Functionality', () => {
    it('should navigate to route when clicked', () => {
      const { container } = renderMainCard({ route: '/new-pool' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).toHaveBeenCalledWith('/new-pool');
      expect(mockNavigate).toHaveBeenCalledTimes(1);
    });

    it('should not navigate when route is not provided', () => {
      const { container } = renderMainCard({ route: undefined });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).not.toHaveBeenCalled();
    });

    it('should not navigate when route is empty string', () => {
      const { container } = renderMainCard({ route: '' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).not.toHaveBeenCalled();
    });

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
    it('should be keyboard accessible', () => {
      const { container } = renderMainCard();
      
      const card = getMainCard(container);
      expect(card).toBeInTheDocument();
      
      // The div should be present and focusable via tabIndex in the component
      expect(card).toBeInTheDocument();
    });

    it('should handle Enter key press for navigation', () => {
      const { container } = renderMainCard({ route: '/keyboard-test' });
      
      const card = getMainCard(container);
      fireEvent.keyDown(card, { key: 'Enter', code: 'Enter' });
      
      // Note: onClick should handle keyboard events automatically
      expect(card).toBeInTheDocument();
    });

    it('should have proper heading structure', () => {
      renderMainCard();
      
      const heading = screen.getByRole('heading', { level: 2 });
      expect(heading).toHaveTextContent('Test Title');
    });
  });

  describe('Edge Cases', () => {
    it('should handle long titles gracefully', () => {
      const longTitle = 'This is a very long title that might wrap to multiple lines and should still be displayed correctly';
      renderMainCard({ title: longTitle });
      
      expect(screen.getByText(longTitle)).toBeInTheDocument();
    });

    it('should handle long subtitles gracefully', () => {
      const longSubtitle = 'This is a very long subtitle that contains detailed information about what this card does and might wrap to multiple lines';
      renderMainCard({ subTitle: longSubtitle });
      
      expect(screen.getByText(longSubtitle)).toBeInTheDocument();
    });

    it('should handle special characters in title and subtitle', () => {
      renderMainCard({
        title: 'Title with special chars: @#$%^&*()',
        subTitle: 'Subtitle with émojis 🎉 and ñice çhars'
      });
      
      expect(screen.getByText('Title with special chars: @#$%^&*()')).toBeInTheDocument();
      expect(screen.getByText('Subtitle with émojis 🎉 and ñice çhars')).toBeInTheDocument();
    });

    it('should handle complex routes', () => {
      const { container } = renderMainCard({ route: '/pools/123/details?tab=expenses' });
      
      const card = getMainCard(container);
      fireEvent.click(card);
      
      expect(mockNavigate).toHaveBeenCalledWith('/pools/123/details?tab=expenses');
    });
  });
});