/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */

// Mock poolService and Header
jest.mock('../services/poolService');
jest.mock('../components/Header', () => () => <header>Header</header>);

import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import PoolDetailsPage from './PoolDetailsPage';
import { poolService } from '../services/poolService';

const samplePool = {
  id: '1',
  name: 'Sample Pool',
  users: [{ id: 'u1', name: 'Alice' }, { id: 'u2', name: 'Bob' }],
  expenses: [{ id: 'e1', name: 'Dinner', amount: 100, paidBy: { id: 'u1', name: 'Alice' }, participants: [{ id: 'u1', name: 'Alice' }, { id: 'u2', name: 'Bob' }] }],
  transactions: [],
  active: true,
};

describe('PoolDetailsPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Component Initialization and Loading', () => {
    it('shows not found when poolService.getPoolById returns null', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(null);
      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText(/pool not found/i)).toBeInTheDocument());
      expect(screen.getByText(/back to active pools/i)).toBeInTheDocument();
    });

    it('renders pool details when pool exists', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      expect(screen.getByText(/participants \(2\)/i)).toBeInTheDocument();
      expect(screen.getByText(/expenses \(1\)/i)).toBeInTheDocument();
      expect(screen.getByText(/total: \$100\.00/i)).toBeInTheDocument();
    });

    it('handles loading error from poolService', async () => {
      (poolService.getPoolById as jest.Mock).mockRejectedValue(new Error('Network error'));
      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText(/pool not found/i)).toBeInTheDocument());
    });

    it('shows edit and settle buttons for active pools', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText(/edit pool/i)).toBeInTheDocument());
      expect(screen.getByText(/settle/i)).toBeInTheDocument();
    });

    it('hides edit and settle buttons for inactive pools', async () => {
      const inactivePool = { ...samplePool, active: false };
      (poolService.getPoolById as jest.Mock).mockResolvedValue(inactivePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      expect(screen.queryByText(/edit pool/i)).not.toBeInTheDocument();
      expect(screen.queryByText(/settle/i)).not.toBeInTheDocument();
    });
  });

  describe('Edit Mode Toggle and Validation', () => {
    it('toggles edit mode and shows form elements', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));

      expect(screen.getByText(/edit pool/i)).toBeInTheDocument();
      expect(screen.getByText(/save/i)).toBeInTheDocument();
      expect(screen.getByText(/cancel/i)).toBeInTheDocument();
      expect(screen.getByDisplayValue('Sample Pool')).toBeInTheDocument();
    });

    it('cancels edit mode and reverts changes', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));
      
      const poolNameInput = screen.getByDisplayValue('Sample Pool');
      fireEvent.change(poolNameInput, { target: { value: 'Changed Name' } });
      
      fireEvent.click(screen.getByText(/cancel/i));
      
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      expect(screen.queryByText(/edit pool/i)).toBeInTheDocument();
    });

    it('saves changes via poolService.updatePool', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.updatePool as jest.Mock).mockResolvedValue(null);

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/edit pool/i));
      fireEvent.click(screen.getByText(/save/i));

      await waitFor(() => expect(poolService.updatePool).toHaveBeenCalled());
    });

    it('handles save errors gracefully', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.updatePool as jest.Mock).mockRejectedValue(new Error('Save failed'));
      
      // Mock alert to prevent actual alert dialogs in tests
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/edit pool/i));
      fireEvent.click(screen.getByText(/save/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith('Failed to save pool changes'));
      
      alertSpy.mockRestore();
    });
  });

  describe('Participant Management', () => {
    it('adds new participants in edit mode', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));
      
      const initialParticipantCount = screen.getByText(/participants \(2\)/i);
      expect(initialParticipantCount).toBeInTheDocument();
      
      fireEvent.click(screen.getByText(/add participant/i));
      
      expect(screen.getByText(/participants \(3\)/i)).toBeInTheDocument();
    });

    it('removes participants in edit mode', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));
      
      const removeButtons = screen.getAllByText(/remove/i);
      fireEvent.click(removeButtons[0]); // Remove first participant
      
      expect(screen.getByText(/participants \(1\)/i)).toBeInTheDocument();
    });

    it('validates empty participant names on save', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));
      
      fireEvent.click(screen.getByText(/add participant/i));
      fireEvent.click(screen.getByText(/save/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith(
        'User names cannot be empty. Please provide a name for all participants.'
      ));
      
      alertSpy.mockRestore();
    });

    it('validates duplicate participant names on save', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      fireEvent.click(screen.getByText(/edit pool/i));
      
      const participantInputs = screen.getAllByPlaceholderText(/participant name/i);
      fireEvent.change(participantInputs[1], { target: { value: 'Alice' } }); // Duplicate Alice
      fireEvent.click(screen.getByText(/save/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith(
        'Duplicate user name found: "Alice". All user names must be unique.'
      ));
      
      alertSpy.mockRestore();
    });
  });

  describe('Expense Management', () => {
    it('shows add expense form with all required fields', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      render(<PoolDetailsPage />);

      await waitFor(() => expect(screen.getByText(/add new expense/i)).toBeInTheDocument());
      expect(screen.getByLabelText(/name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/amount/i)).toBeInTheDocument();
      expect(screen.getAllByText(/paid by/i)[0]).toBeInTheDocument();
      expect(screen.getByText(/split between/i)).toBeInTheDocument();
    });

    it('validates expense name is required', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      
      fireEvent.click(screen.getByText(/add expense/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith('Expense name cannot be empty'));
      
      alertSpy.mockRestore();
    });

    it('validates expense amount is greater than 0', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      
      const nameInput = screen.getByLabelText(/name/i);
      fireEvent.change(nameInput, { target: { value: 'Test Expense' } });
      fireEvent.click(screen.getByText(/add expense/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith(
        'Please enter a valid amount greater than 0'
      ));
      
      alertSpy.mockRestore();
    });

    it('validates payer is selected', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      
      const nameInput = screen.getByLabelText(/name/i);
      const amountInput = screen.getByLabelText(/amount/i);
      fireEvent.change(nameInput, { target: { value: 'Test Expense' } });
      fireEvent.change(amountInput, { target: { value: '50' } });
      fireEvent.click(screen.getByText(/add expense/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith(
        'Please select who paid for this expense'
      ));
      
      alertSpy.mockRestore();
    });

    it('validates at least one participant is selected', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());
      
      const nameInput = screen.getByLabelText(/name/i);
      const amountInput = screen.getByLabelText(/amount/i);
      const payerSelect = screen.getByDisplayValue(/select payer/i);
      
      fireEvent.change(nameInput, { target: { value: 'Test Expense' } });
      fireEvent.change(amountInput, { target: { value: '50' } });
      fireEvent.change(payerSelect, { target: { value: 'u1' } });
      fireEvent.click(screen.getByText(/add expense/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith(
        'Please select at least one participant for this expense'
      ));
      
      alertSpy.mockRestore();
    });
  });

  describe('Settlement Process', () => {
    it('calls settlePool when Settle clicked', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.settlePool as jest.Mock).mockResolvedValue([]);

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/settle/i));

      await waitFor(() => expect(poolService.settlePool).toHaveBeenCalledWith('1'));
    });

    it('shows settlement results when pool is settled', async () => {
      const transactions = [
        { sender: { name: 'Bob' }, receiver: { name: 'Alice' }, amount: 50 }
      ];
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.settlePool as jest.Mock).mockResolvedValue(transactions);

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/settle/i));

      await waitFor(() => {
        expect(screen.getByText(/final settlement/i)).toBeInTheDocument();
        const settlementSection = screen.getByText(/final settlement/i).closest('.settlements-section');
        expect(settlementSection).toBeInTheDocument();
        expect(screen.getByText('pays')).toBeInTheDocument();
        expect(screen.getByText(/\$50\.00/)).toBeInTheDocument();
      });
    });

    it('shows no transactions needed message when balanced', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.settlePool as jest.Mock).mockResolvedValue([]);

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/settle/i));

      await waitFor(() => {
        expect(screen.getByText(/all expenses are already balanced/i)).toBeInTheDocument();
      });
    });

    it('handles settlement errors gracefully', async () => {
      (poolService.getPoolById as jest.Mock).mockResolvedValue(samplePool);
      (poolService.settlePool as jest.Mock).mockRejectedValue(new Error('Settlement failed'));
      const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});

      render(<PoolDetailsPage />);
      await waitFor(() => expect(screen.getByText('Sample Pool')).toBeInTheDocument());

      fireEvent.click(screen.getByText(/settle/i));

      await waitFor(() => expect(alertSpy).toHaveBeenCalledWith('Failed to settle pool'));
      
      alertSpy.mockRestore();
    });
  });

  describe('Edge Cases and Error Handling', () => {
    it('handles missing poolId parameter', async () => {
      // Mock useParams to return undefined poolId  
      const { useParams } = require('react-router-dom');
      useParams.mockReturnValue({ poolId: undefined });
      
      render(<PoolDetailsPage />);
      
      await waitFor(() => expect(poolService.getPoolById).not.toHaveBeenCalled());
    });

    it('handles pool with no expenses', async () => {
      const emptyPool = { ...samplePool, expenses: [] };
      (poolService.getPoolById as jest.Mock).mockResolvedValue(emptyPool);

      render(<PoolDetailsPage />);

      await waitFor(() => {
        expect(screen.getByText(/expenses \(0\)/i)).toBeInTheDocument();
        expect(screen.getByText(/total: \$0\.00/i)).toBeInTheDocument();
      });
    });

    it('handles pool with no participants', async () => {
      const emptyPool = { ...samplePool, users: [] };
      (poolService.getPoolById as jest.Mock).mockResolvedValue(emptyPool);

      render(<PoolDetailsPage />);

      await waitFor(() => {
        expect(screen.getByText(/participants \(0\)/i)).toBeInTheDocument();
      });
    });
  });
});
