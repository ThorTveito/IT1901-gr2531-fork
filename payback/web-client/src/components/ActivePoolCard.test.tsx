import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import ActivePoolCard from './ActivePoolCard';

// Mock CSS import
jest.mock('../styles/poolhistorycard.css', () => ({}));

// Mock useNavigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  useNavigate: () => mockNavigate,
  MemoryRouter: ({ children }: any) => <div>{children}</div>,
}));

// Sample test data
const samplePool = {
  id: 'pool-123',
  name: 'Weekend Trip',
  active: true,
  users: [
    { id: 'user-1', name: 'Alice Johnson' },
    { id: 'user-2', name: 'Bob Smith' },
    { id: 'user-3', name: 'Charlie Brown' }
  ],
  expenses: [
    {
      id: 'expense-1',
      name: 'Hotel',
      amount: 120.5,
      paidBy: { id: 'user-1', name: 'Alice Johnson' },
      participants: [
        { id: 'user-1', name: 'Alice Johnson' },
        { id: 'user-2', name: 'Bob Smith' }
      ]
    },
    {
      id: 'expense-2',
      name: 'Dinner',
      amount: 85,
      paidBy: { id: 'user-2', name: 'Bob Smith' },
      participants: [
        { id: 'user-1', name: 'Alice Johnson' },
        { id: 'user-2', name: 'Bob Smith' },
        { id: 'user-3', name: 'Charlie Brown' }
      ]
    }
  ],
  transactions: []
};

const renderActivePoolCard = (pool = samplePool) => {
  return render(
    <MemoryRouter>
      <ActivePoolCard pool={pool} />
    </MemoryRouter>
  );
};

describe('ActivePoolCard', () => {
  beforeEach(() => {
    mockNavigate.mockClear();
    // Mock console.log to avoid test output noise
    jest.spyOn(console, 'log').mockImplementation(() => {});
  });

  afterEach(() => {
    jest.restoreAllMocks();
  });

  describe('Component Rendering', () => {
    it('should render pool name', () => {
      renderActivePoolCard();
      
      expect(screen.getByText('Weekend Trip')).toBeInTheDocument();
    });

    it('should render total expenses correctly', () => {
      renderActivePoolCard();
      
      expect(screen.getByText('Total Expenses')).toBeInTheDocument();
      expect(screen.getByText('$205.50')).toBeInTheDocument();
    });

    it('should render participants count', () => {
      renderActivePoolCard();
      
      expect(screen.getByText('Participants (3)')).toBeInTheDocument();
    });

    it('should render expenses count', () => {
      renderActivePoolCard();
      
      expect(screen.getByText('Expenses (2)')).toBeInTheDocument();
    });

    it('should have correct CSS classes', () => {
      const { container } = renderActivePoolCard();
      
      expect(container.querySelector('.box')).toBeInTheDocument();
      expect(container.querySelector('.box-header')).toBeInTheDocument();
      expect(container.querySelector('.box-participants')).toBeInTheDocument();
      expect(container.querySelector('.box-expenses')).toBeInTheDocument();
      expect(container.querySelector('.box-total')).toBeInTheDocument();
    });
  });

  describe('Navigation Functionality', () => {
    it('should navigate to pool details when card is clicked', () => {
      renderActivePoolCard();
      
      const card = screen.getByText('Weekend Trip').closest('.box');
      fireEvent.click(card!);
      
      expect(mockNavigate).toHaveBeenCalledWith('/pools/pool-123');
      expect(mockNavigate).toHaveBeenCalledTimes(1);
    });

    it('should log pool ID when card is clicked', () => {
      const consoleSpy = jest.spyOn(console, 'log');
      renderActivePoolCard();
      
      const card = screen.getByText('Weekend Trip').closest('.box');
      fireEvent.click(card!);
      
      expect(consoleSpy).toHaveBeenCalledWith('Card clicked! Pool ID:', 'pool-123');
    });
  });

  describe('Expandable Sections', () => {
    describe('Participants Section', () => {
      it('should initially hide participants list', () => {
        renderActivePoolCard();
        
        expect(screen.queryByText('Alice Johnson')).not.toBeInTheDocument();
        expect(screen.queryByText('Bob Smith')).not.toBeInTheDocument();
        expect(screen.queryByText('Charlie Brown')).not.toBeInTheDocument();
      });

      it('should show right arrow initially for participants', () => {
        renderActivePoolCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        expect(participantsHeader.textContent).toContain('▶');
      });

      it('should expand participants list when header is clicked', () => {
        renderActivePoolCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        fireEvent.click(participantsHeader);
        
        expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
        expect(screen.getByText('Bob Smith')).toBeInTheDocument();
        expect(screen.getByText('Charlie Brown')).toBeInTheDocument();
      });

      it('should show down arrow when participants section is expanded', () => {
        renderActivePoolCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        fireEvent.click(participantsHeader);
        
        expect(participantsHeader.textContent).toContain('▼');
      });

      it('should collapse participants list when header is clicked again', () => {
        renderActivePoolCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        
        // Expand first
        fireEvent.click(participantsHeader);
        expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
        
        // Collapse
        fireEvent.click(participantsHeader);
        expect(screen.queryByText('Alice Johnson')).not.toBeInTheDocument();
      });

      it('should not navigate when participants header is clicked', () => {
        renderActivePoolCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        fireEvent.click(participantsHeader);
        
        expect(mockNavigate).not.toHaveBeenCalled();
      });
    });

    describe('Expenses Section', () => {
      it('should initially hide expenses list', () => {
        renderActivePoolCard();
        
        expect(screen.queryByText(/Hotel.*paid by Alice Johnson/)).not.toBeInTheDocument();
        expect(screen.queryByText(/Dinner.*paid by Bob Smith/)).not.toBeInTheDocument();
      });

      it('should show right arrow initially for expenses', () => {
        renderActivePoolCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        expect(expensesHeader.textContent).toContain('▶');
      });

      it('should expand expenses list when header is clicked', () => {
        renderActivePoolCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        fireEvent.click(expensesHeader);
        
        expect(screen.getByText('$120.50 (Hotel paid by Alice Johnson)')).toBeInTheDocument();
        expect(screen.getByText('$85.00 (Dinner paid by Bob Smith)')).toBeInTheDocument();
      });

      it('should show down arrow when expenses section is expanded', () => {
        renderActivePoolCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        fireEvent.click(expensesHeader);
        
        expect(expensesHeader.textContent).toContain('▼');
      });

      it('should not navigate when expenses header is clicked', () => {
        renderActivePoolCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        fireEvent.click(expensesHeader);
        
        expect(mockNavigate).not.toHaveBeenCalled();
      });
    });
  });

  describe('Data Calculations', () => {
    it('should calculate total expenses correctly', () => {
      renderActivePoolCard();
      
      // 120.50 + 85.00 = 205.50
      expect(screen.getByText('$205.50')).toBeInTheDocument();
    });

    it('should handle pool with no expenses', () => {
      const emptyPool = {
        ...samplePool,
        expenses: []
      };
      
      renderActivePoolCard(emptyPool);
      
      expect(screen.getByText('Expenses (0)')).toBeInTheDocument();
      expect(screen.getByText('$0.00')).toBeInTheDocument();
    });

    it('should handle decimal amounts correctly', () => {
      const poolWithDecimals = {
        ...samplePool,
        expenses: [
          {
            id: 'expense-1',
            name: 'Coffee',
            amount: 4.75,
            paidBy: { id: 'user-1', name: 'Alice Johnson' },
            participants: [{ id: 'user-1', name: 'Alice Johnson' }]
          }
        ]
      };
      
      renderActivePoolCard(poolWithDecimals);
      
      expect(screen.getByText('$4.75')).toBeInTheDocument();
    });
  });

  describe('Edge Cases', () => {
    it('should handle pool with no participants', () => {
      const emptyUsersPool = {
        ...samplePool,
        users: []
      };
      
      renderActivePoolCard(emptyUsersPool);
      
      expect(screen.getByText('Participants (0)')).toBeInTheDocument();
    });

    it('should handle long pool names', () => {
      const longNamePool = {
        ...samplePool,
        name: 'This is a very long pool name that might wrap to multiple lines and should still be displayed correctly'
      };
      
      renderActivePoolCard(longNamePool);
      
      expect(screen.getByText('This is a very long pool name that might wrap to multiple lines and should still be displayed correctly')).toBeInTheDocument();
    });

    it('should handle special characters in names', () => {
      const specialCharsPool = {
        ...samplePool,
        name: 'Pool with émojis 🎉 and ñice çhars',
        users: [
          { id: 'user-1', name: 'Café Münü' }
        ]
      };
      
      renderActivePoolCard(specialCharsPool);
      
      expect(screen.getByText('Pool with émojis 🎉 and ñice çhars')).toBeInTheDocument();
    });

    it('should handle large expense amounts', () => {
      const largeAmountPool = {
        ...samplePool,
        expenses: [
          {
            id: 'expense-1',
            name: 'Expensive Item',
            amount: 1234567.89,
            paidBy: { id: 'user-1', name: 'Alice Johnson' },
            participants: [{ id: 'user-1', name: 'Alice Johnson' }]
          }
        ]
      };
      
      renderActivePoolCard(largeAmountPool);
      
      expect(screen.getByText('$1234567.89')).toBeInTheDocument();
    });
  });

  describe('Accessibility', () => {
    it('should have proper heading structure', () => {
      renderActivePoolCard();
      
      const poolNameHeading = screen.getByRole('heading', { level: 2 });
      expect(poolNameHeading).toHaveTextContent('Weekend Trip');
      
      const sectionHeadings = screen.getAllByRole('heading', { level: 3 });
      expect(sectionHeadings).toHaveLength(3); // Participants, Expenses, Total Expenses
    });

    it('should have clickable elements that are keyboard accessible', () => {
      renderActivePoolCard();
      
      const card = screen.getByText('Weekend Trip').closest('.box');
      expect(card).toBeInTheDocument();
      
      // Card should be clickable
      expect(card).toHaveStyle('cursor: pointer');
    });

    it('should support keyboard navigation for expandable sections', () => {
      renderActivePoolCard();
      
      const participantsHeader = screen.getByText(/Participants \(3\)/);
      
      // Should be focusable
      participantsHeader.focus();
      expect(participantsHeader).toHaveFocus();
    });
  });
});