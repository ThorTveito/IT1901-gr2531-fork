/**
 * ---------------------------------------------------------------------------
 * PoolHistoryCard Component Test Suite
 * 
 * This file contains comprehensive tests for the PoolHistoryCard component,
 * which displays inactive/completed pool information with detailed transaction history.
 * ---------------------------------------------------------------------------
 * Test Coverage: 33 tests covering:
 * - Component rendering and display of pool details
 * - Pool information presentation (name, participants, expenses, settlements)
 * - Expandable/collapsible functionality for detailed view
 * - Transaction history display and formatting
 * - Settlement calculations and display
 * - Edge cases (empty pools, no transactions, single user)
 * - HTML structure and styling
 * ---------------------------------------------------------------------------
 * Created with assistance from Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper UI component verification.
 * ---------------------------------------------------------------------------
 */

// IMPORTS 

import * as React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import PoolHistoryCard from './PoolHistoryCard';

// COMPONENT MOCKS
jest.mock('../styles/poolhistorycard.css', () => ({}));

// Sample test data
const samplePool = {
  id: 'pool-456',
  name: 'Beach House Weekend',
  active: false,
  users: [
    { id: 'user-1', name: 'Alice Johnson' },
    { id: 'user-2', name: 'Bob Smith' },
    { id: 'user-3', name: 'Charlie Brown' }
  ],
  expenses: [
    {
      id: 'expense-1',
      name: 'Groceries',
      amount: 75.25,
      paidBy: { id: 'user-1', name: 'Alice Johnson' },
      participants: [
        { id: 'user-1', name: 'Alice Johnson' },
        { id: 'user-2', name: 'Bob Smith' },
        { id: 'user-3', name: 'Charlie Brown' }
      ]
    },
    {
      id: 'expense-2',
      name: 'Gas',
      amount: 45,
      paidBy: { id: 'user-2', name: 'Bob Smith' },
      participants: [
        { id: 'user-1', name: 'Alice Johnson' },
        { id: 'user-2', name: 'Bob Smith' }
      ]
    }
  ],
  transactions: [
    {
      sender: { id: 'user-2', name: 'Bob Smith' },
      receiver: { id: 'user-1', name: 'Alice Johnson' },
      amount: 15.08
    },
    {
      sender: { id: 'user-3', name: 'Charlie Brown' },
      receiver: { id: 'user-1', name: 'Alice Johnson' },
      amount: 25.08
    }
  ]
};

const renderPoolHistoryCard = (pool = samplePool) => {
  return render(<PoolHistoryCard pool={pool} />);
};

describe('PoolHistoryCard', () => {
  describe('Component Rendering', () => {
    // Test: Verify inactive pool name is displayed correctly in the card
    it('should render pool name', () => {
      renderPoolHistoryCard();
      
      expect(screen.getByText('Beach House Weekend')).toBeInTheDocument();
    });

    // Test: Verify total expenses amount is calculated and displayed correctly
    it('should render total expenses correctly', () => {
      renderPoolHistoryCard();
      
      expect(screen.getByText('Total Expenses')).toBeInTheDocument();
      expect(screen.getByText('$120.25')).toBeInTheDocument();
    });

    // Test: Verify participants section shows correct count of pool members
    it('should render participants count', () => {
      renderPoolHistoryCard();
      
      expect(screen.getByText('Participants (3)')).toBeInTheDocument();
    });

    // Test: Verify expenses section shows correct count of pool expenses
    it('should render expenses count', () => {
      renderPoolHistoryCard();
      
      expect(screen.getByText('Expenses (2)')).toBeInTheDocument();
    });

    // Test: Verify transactions section shows correct count of settlement transactions
    it('should render transactions count', () => {
      renderPoolHistoryCard();
      
      expect(screen.getByText('Transactions (2)')).toBeInTheDocument();
    });

    // Test: Verify all expected CSS classes are applied to card elements
    it('should have correct CSS classes', () => {
      const { container } = renderPoolHistoryCard();
      
      expect(container.querySelector('.box')).toBeInTheDocument();
      expect(container.querySelector('.box-header')).toBeInTheDocument();
      expect(container.querySelector('.box-participants')).toBeInTheDocument();
      expect(container.querySelector('.box-expenses')).toBeInTheDocument();
      expect(container.querySelector('.box-transactions')).toBeInTheDocument();
      expect(container.querySelector('.box-total')).toBeInTheDocument();
    });
  });

  describe('Expandable Sections', () => {
    describe('Participants Section', () => {
      // Test: Verify participants list is collapsed by default
      it('should initially hide participants list', () => {
        renderPoolHistoryCard();
        
        expect(screen.queryByText('Alice Johnson')).not.toBeInTheDocument();
        expect(screen.queryByText('Bob Smith')).not.toBeInTheDocument();
        expect(screen.queryByText('Charlie Brown')).not.toBeInTheDocument();
      });

      // Test: Verify right arrow icon indicates collapsed participants section
      it('should show right arrow initially for participants', () => {
        renderPoolHistoryCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        expect(participantsHeader.textContent).toContain('▶');
      });

      // Test: Verify clicking participants header expands the list
      it('should expand participants list when header is clicked', () => {
        renderPoolHistoryCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        fireEvent.click(participantsHeader);
        
        expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
        expect(screen.getByText('Bob Smith')).toBeInTheDocument();
        expect(screen.getByText('Charlie Brown')).toBeInTheDocument();
      });

      // Test: Verify down arrow icon indicates expanded participants section
      it('should show down arrow when participants section is expanded', () => {
        renderPoolHistoryCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        fireEvent.click(participantsHeader);
        
        expect(participantsHeader.textContent).toContain('▼');
      });

      // Test: Verify clicking participants header again collapses the list
      it('should collapse participants list when header is clicked again', () => {
        renderPoolHistoryCard();
        
        const participantsHeader = screen.getByText(/Participants \(3\)/);
        
        // Expand first
        fireEvent.click(participantsHeader);
        expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
        
        // Collapse
        fireEvent.click(participantsHeader);
        expect(screen.queryByText('Alice Johnson')).not.toBeInTheDocument();
      });
    });

    describe('Expenses Section', () => {
      // Test: Verify expenses list is collapsed by default
      it('should initially hide expenses list', () => {
        renderPoolHistoryCard();
        
        expect(screen.queryByText(/Groceries.*paid by Alice Johnson/)).not.toBeInTheDocument();
        expect(screen.queryByText(/Gas.*paid by Bob Smith/)).not.toBeInTheDocument();
      });

      // Test: Verify clicking expenses header expands the list
      it('should expand expenses list when header is clicked', () => {
        renderPoolHistoryCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        fireEvent.click(expensesHeader);
        
        expect(screen.getByText('$75.25 (Groceries paid by Alice Johnson)')).toBeInTheDocument();
        expect(screen.getByText('$45.00 (Gas paid by Bob Smith)')).toBeInTheDocument();
      });

      // Test: Verify arrow icons toggle correctly for expenses section
      it('should show correct toggle icons for expenses', () => {
        renderPoolHistoryCard();
        
        const expensesHeader = screen.getByText(/Expenses \(2\)/);
        expect(expensesHeader.textContent).toContain('▶');
        
        fireEvent.click(expensesHeader);
        expect(expensesHeader.textContent).toContain('▼');
      });
    });

    describe('Transactions Section', () => {
      // Test: Verify transactions list is collapsed by default
      it('should initially hide transactions list', () => {
        renderPoolHistoryCard();
        
        expect(screen.queryByText(/Bob Smith → Alice Johnson/)).not.toBeInTheDocument();
        expect(screen.queryByText(/Charlie Brown → Alice Johnson/)).not.toBeInTheDocument();
      });

      // Test: Verify clicking transactions header expands the list
      it('should expand transactions list when header is clicked', () => {
        renderPoolHistoryCard();
        
        const transactionsHeader = screen.getByText(/Transactions \(2\)/);
        fireEvent.click(transactionsHeader);
        
        expect(screen.getByText('Bob Smith → Alice Johnson: $15.08')).toBeInTheDocument();
        expect(screen.getByText('Charlie Brown → Alice Johnson: $25.08')).toBeInTheDocument();
      });

      // Test: Verify arrow icons toggle correctly for transactions section
      it('should show correct toggle icons for transactions', () => {
        renderPoolHistoryCard();
        
        const transactionsHeader = screen.getByText(/Transactions \(2\)/);
        expect(transactionsHeader.textContent).toContain('▶');
        
        fireEvent.click(transactionsHeader);
        expect(transactionsHeader.textContent).toContain('▼');
      });

      // Test: Verify message displays when transactions array is empty
      it('should show "No settlements yet" when no transactions exist', () => {
        const poolWithoutTransactions = {
          ...samplePool,
          transactions: []
        };
        
        renderPoolHistoryCard(poolWithoutTransactions);
        
        const transactionsHeader = screen.getByText(/Transactions \(0\)/);
        fireEvent.click(transactionsHeader);
        
        expect(screen.getByText('No settlements yet')).toBeInTheDocument();
      });
    });
  });

  describe('Data Calculations', () => {
    // Test: Verify total expenses calculation sums all expense amounts
    it('should calculate total expenses correctly', () => {
      renderPoolHistoryCard();
      
      // 75.25 + 45.00 = 120.25
      expect(screen.getByText('$120.25')).toBeInTheDocument();
    });

    // Test: Verify component handles empty expenses array correctly
    it('should handle pool with no expenses', () => {
      const emptyPool = {
        ...samplePool,
        expenses: []
      };
      
      renderPoolHistoryCard(emptyPool);
      
      expect(screen.getByText('Expenses (0)')).toBeInTheDocument();
      expect(screen.getByText('$0.00')).toBeInTheDocument();
    });

    // Test: Verify decimal expense amounts are calculated and displayed correctly
    it('should handle decimal amounts correctly in expenses', () => {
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
      
      renderPoolHistoryCard(poolWithDecimals);
      
      expect(screen.getByText('$4.75')).toBeInTheDocument();
    });

    // Test: Verify transaction amounts are formatted with proper currency display
    it('should format transaction amounts correctly', () => {
      renderPoolHistoryCard();
      
      const transactionsHeader = screen.getByText(/Transactions \(2\)/);
      fireEvent.click(transactionsHeader);
      
      expect(screen.getByText('Bob Smith → Alice Johnson: $15.08')).toBeInTheDocument();
      expect(screen.getByText('Charlie Brown → Alice Johnson: $25.08')).toBeInTheDocument();
    });
  });

  describe('Multiple Sections Interaction', () => {
    // Test: Verify multiple expandable sections can be open at the same time
    it('should handle multiple sections being expanded simultaneously', () => {
      renderPoolHistoryCard();
      
      // Expand all sections
      const participantsHeader = screen.getByText(/Participants \(3\)/);
      const expensesHeader = screen.getByText(/Expenses \(2\)/);
      const transactionsHeader = screen.getByText(/Transactions \(2\)/);
      
      fireEvent.click(participantsHeader);
      fireEvent.click(expensesHeader);
      fireEvent.click(transactionsHeader);
      
      // All content should be visible
      expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
      expect(screen.getByText('$75.25 (Groceries paid by Alice Johnson)')).toBeInTheDocument();
      expect(screen.getByText('Bob Smith → Alice Johnson: $15.08')).toBeInTheDocument();
    });

    // Test: Verify each expandable section maintains its own toggle state
    it('should maintain independent state for each section', () => {
      renderPoolHistoryCard();
      
      const participantsHeader = screen.getByText(/Participants \(3\)/);
      const expensesHeader = screen.getByText(/Expenses \(2\)/);
      
      // Expand participants
      fireEvent.click(participantsHeader);
      expect(screen.getByText('Alice Johnson')).toBeInTheDocument();
      
      // Expand expenses
      fireEvent.click(expensesHeader);
      expect(screen.getByText('$75.25 (Groceries paid by Alice Johnson)')).toBeInTheDocument();
      
      // Collapse participants - expenses should stay expanded
      fireEvent.click(participantsHeader);
      expect(screen.queryByText('Alice Johnson')).not.toBeInTheDocument();
      expect(screen.getByText('$75.25 (Groceries paid by Alice Johnson)')).toBeInTheDocument();
    });
  });

  describe('Edge Cases', () => {
    // Test: Verify component handles empty participants array correctly
    it('should handle pool with no participants', () => {
      const emptyUsersPool = {
        ...samplePool,
        users: []
      };
      
      renderPoolHistoryCard(emptyUsersPool);
      
      expect(screen.getByText('Participants (0)')).toBeInTheDocument();
    });

    // Test: Verify component displays exceptionally long pool names properly
    it('should handle very long pool names', () => {
      const longNamePool = {
        ...samplePool,
        name: 'This is an extremely long pool name that should still be displayed correctly even when it wraps to multiple lines'
      };
      
      renderPoolHistoryCard(longNamePool);
      
      expect(screen.getByText('This is an extremely long pool name that should still be displayed correctly even when it wraps to multiple lines')).toBeInTheDocument();
    });

    // Test: Verify component correctly displays special characters, emojis, and Unicode
    it('should handle special characters in names', () => {
      const specialCharsPool = {
        ...samplePool,
        name: 'Pool with émojis 🏖️ and ñice çhars',
        users: [
          { id: 'user-1', name: 'José María' },
          { id: 'user-2', name: 'François' }
        ]
      };
      
      renderPoolHistoryCard(specialCharsPool);
      
      expect(screen.getByText('Pool with émojis 🏖️ and ñice çhars')).toBeInTheDocument();
    });

    // Test: Verify component handles and displays very large monetary amounts
    it('should handle large expense amounts', () => {
      const largeAmountPool = {
        ...samplePool,
        expenses: [
          {
            id: 'expense-1',
            name: 'Expensive Vacation',
            amount: 9999.99,
            paidBy: { id: 'user-1', name: 'Alice Johnson' },
            participants: [{ id: 'user-1', name: 'Alice Johnson' }]
          }
        ]
      };
      
      renderPoolHistoryCard(largeAmountPool);
      
      expect(screen.getByText('$9999.99')).toBeInTheDocument();
    });

    // Test: Verify component handles transactions with zero amounts correctly
    it('should handle zero-amount transactions', () => {
      const zeroTransactionPool = {
        ...samplePool,
        transactions: [
          {
            sender: { id: 'user-1', name: 'Alice Johnson' },
            receiver: { id: 'user-2', name: 'Bob Smith' },
            amount: 0
          }
        ]
      };
      
      renderPoolHistoryCard(zeroTransactionPool);
      
      const transactionsHeader = screen.getByText(/Transactions \(1\)/);
      fireEvent.click(transactionsHeader);
      
      expect(screen.getByText('Alice Johnson → Bob Smith: $0.00')).toBeInTheDocument();
    });
  });

  describe('Accessibility', () => {
    // Test: Verify proper semantic heading hierarchy for accessibility
    it('should have proper heading structure', () => {
      renderPoolHistoryCard();
      
      const poolNameHeading = screen.getByRole('heading', { level: 2 });
      expect(poolNameHeading).toHaveTextContent('Beach House Weekend');
      
      const sectionHeadings = screen.getAllByRole('heading', { level: 3 });
      expect(sectionHeadings).toHaveLength(1); // Only Total Expenses (Participants, Expenses, Transactions use buttons)
    });

    // Test: Verify expandable section headers are interactive and clickable
    it('should have clickable expandable headers', () => {
      renderPoolHistoryCard();
      
      const expandableHeaders = screen.getAllByText(/▶/);
      expect(expandableHeaders).toHaveLength(3); // Participants, Expenses, Transactions
      
      for (const header of expandableHeaders) {
        expect(header.closest('.expandable-header')).toBeInTheDocument();
      }
    });

    // Test: Verify HTML structure follows accessibility best practices
    it('should have proper HTML structure for accessibility', () => {
      renderPoolHistoryCard();
      
      // Should have proper headings
      expect(screen.getByRole('heading', { level: 2 })).toHaveTextContent('Beach House Weekend');
      expect(screen.getAllByRole('heading', { level: 3 })).toHaveLength(1); // Only Total Expenses (others use buttons)
    });

    // Test: Verify visual indicators clearly show expansion state of sections
    it('should provide clear visual feedback for expanded/collapsed states', () => {
      renderPoolHistoryCard();
      
      const participantsHeader = screen.getByText(/Participants \(3\)/);
      
      // Initially collapsed (right arrow)
      expect(participantsHeader.textContent).toContain('▶');
      
      // Expand (down arrow)
      fireEvent.click(participantsHeader);
      expect(participantsHeader.textContent).toContain('▼');
    });
  });
});