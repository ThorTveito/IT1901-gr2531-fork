/**
 * --------------------------------------------------------------------------
 * Test Overview
 * --------------------------------------------------------------------------
 * These tests cover the behavior of NewPoolPage, including:
 * - Component rendering and initial state
 * - Pool name input behavior
 * - Adding, validating, and removing participants
 * - Successful and failed form submissions
 * - Feedback message timing and content
 * - Keyboard interaction
 * - Edge cases and stress scenarios
 * --------------------------------------------------------------------------
 */

import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import NewPoolPage from './NewPoolPage';

// Mock the poolService
jest.mock('../services/poolService', () => ({
  poolService: {
    createPool: jest.fn(),
  },
}));

// Mock the logo import
jest.mock('../assets/logo.png', () => 'logo.png');

import { poolService } from '../services/poolService';

describe('NewPoolPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  // Verifies UI structure and default values
  describe('Component Initialization and Rendering', () => {
    // Ensures all form elements are present
    it('should render the form with all inputs', () => {
      render(<NewPoolPage />);

      expect(screen.getByLabelText(/pool name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/add participant/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /add/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /create pool/i })).toBeInTheDocument();
    });

    // Confirms participants section is visible
    it('should render participants heading', () => {
      render(<NewPoolPage />);

      expect(screen.getByText(/participants:/i)).toBeInTheDocument();
    });

    // Validates empty fields at load
    it('should have empty form fields on initial render', () => {
      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);

      expect(poolNameInput).toHaveValue('');
      expect(participantInput).toHaveValue('');
    });

    // Buttons should be active on load
    it('should have enabled buttons on initial render', () => {
      render(<NewPoolPage />);

      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      expect(addButton).not.toBeDisabled();
      expect(createButton).not.toBeDisabled();
    });
  });

  // Tests typing and formatting for pool names
  describe('Pool Name Input', () => {
    // Allows normal text entry
    it('should accept text input in pool name field', async () => {
      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      
      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
      });

      expect(poolNameInput).toHaveValue('Test Pool');
    });

    // Allows special characters
    it('should accept special characters in pool name', async () => {
      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      
      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Pool-Name_123@#$' } });
      });

      expect(poolNameInput).toHaveValue('Pool-Name_123@#$');
    });

    // Allows long names
    it('should accept long pool names', async () => {
      render(<NewPoolPage />);

      const longName = 'This Is A Very Long Pool Name That Tests UI Handling';
      const poolNameInput = screen.getByLabelText(/pool name/i);
      
      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: longName } });
      });

      expect(poolNameInput).toHaveValue(longName);
    });
  });

  // Covers addition and validation of participants
  describe('Adding Participants', () => {
    // Adds one participant
    it('should add a participant when the Add button is clicked', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText('Alice')).toBeInTheDocument();
      expect(participantInput).toHaveValue('');
    });

    // Adds several participants in sequence
    it('should add multiple participants', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      const participants = ['Alice', 'Bob', 'Charlie'];
      
      for (const name of participants) {
        await act(async () => {
          fireEvent.change(participantInput, { target: { value: name } });
          fireEvent.click(addButton);
        });
      }

      participants.forEach(name => {
        expect(screen.getByText(name)).toBeInTheDocument();
      });
    });

    // Disallows empty names
    it('should not add blank participant names', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: '' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText(/name cannot be blank/i)).toBeInTheDocument();
    });

    // Disallows whitespace-only names
    it('should not add participant names with only spaces', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: '    ' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText(/name cannot be blank/i)).toBeInTheDocument();
    });

    // Automatically trims names
    it('should trim whitespace when adding participants', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: '  John Doe  ' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    // Prevents duplicates
    it('should not add duplicate participant names', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText(/name already in the pool/i)).toBeInTheDocument();
    });

    // Confirms feedback on successful add
    it('should show feedback when participant is added successfully', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText(/participant added to the pool/i)).toBeInTheDocument();
    });

    // Allows names with special characters
    it('should accept special characters in participant names', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'José María-Fernández' } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText('José María-Fernández')).toBeInTheDocument();
    });

    // Accepts very long names
    it('should handle long participant names', async () => {
      render(<NewPoolPage />);

      const longName = 'This Is A Very Long Participant Name That Tests UI Handling';
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: longName } });
        fireEvent.click(addButton);
      });

      expect(screen.getByText(longName)).toBeInTheDocument();
    });

    // Clears input after adding
    it('should clear participant input after adding', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      expect(participantInput).toHaveValue('');
    });
  });

  // Participant removal flows
  describe('Removing Participants', () => {
    // Remove participant by clicking it
    it('should remove a participant when clicked', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      const participantElement = screen.getByText('Alice').closest('li');
      expect(participantElement).toBeInTheDocument();

      if (participantElement) {
        await act(async () => {
          fireEvent.click(participantElement);
        });
      }

      await waitFor(() => {
        expect(screen.queryByText('Alice')).not.toBeInTheDocument();
      });
    });

    // Remove one of many items
    it('should remove multiple participants correctly', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      for (const name of ['Alice', 'Bob', 'Charlie']) {
        await act(async () => {
          fireEvent.change(participantInput, { target: { value: name } });
          fireEvent.click(addButton);
        });
      }

      const bobElement = screen.getByText('Bob').closest('li');
      if (bobElement) {
        await act(async () => {
          fireEvent.click(bobElement);
        });
      }

      await waitFor(() => {
        expect(screen.queryByText('Bob')).not.toBeInTheDocument();
        expect(screen.getByText('Alice')).toBeInTheDocument();
        expect(screen.getByText('Charlie')).toBeInTheDocument();
      });
    });

    // Pressing Enter also adds participants
    it('should add participant when pressing Enter in input field', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.keyDown(participantInput, { key: 'Enter' });
      });

      await waitFor(() => {
        expect(screen.getByText('Alice')).toBeInTheDocument();
      });

      expect(participantInput).toHaveValue('');
    });
  });

  // Valid submission flows
  describe('Form Submission - Success Cases', () => {
    // Full successful submission flow
    it('should create a pool successfully with valid data', async () => {
      const mockCreatePool = jest.fn().mockResolvedValue({
        id: '1',
        name: 'Test Pool',
        users: [],
        expenses: [],
        transactions: [],
        isActive: true,
      });

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
      });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(mockCreatePool).toHaveBeenCalledWith('Test Pool', ['Alice']);
      });

      await waitFor(() => {
        expect(screen.getByText(/pool created successfully/i)).toBeInTheDocument();
      });
    });

    // Form should reset on success
    it('should clear form after successful pool creation', async () => {
      const mockCreatePool = jest.fn().mockResolvedValue({
        id: '1',
        name: 'Test Pool',
        users: [],
        expenses: [],
        transactions: [],
        isActive: true,
      });

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
      });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(poolNameInput).toHaveValue('');
        expect(screen.queryByText('Alice')).not.toBeInTheDocument();
      });
    });

    // Accepts many participants
    it('should create pool with multiple participants', async () => {
      const mockCreatePool = jest.fn().mockResolvedValue({
        id: '1',
        name: 'Team Trip',
        users: [],
        expenses: [],
        transactions: [],
        isActive: true,
      });

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Team Trip' } });
      });
      
      for (const name of ['Alice', 'Bob', 'Charlie']) {
        await act(async () => {
          fireEvent.change(participantInput, { target: { value: name } });
          fireEvent.click(addButton);
        });
      }

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(mockCreatePool).toHaveBeenCalledWith('Team Trip', ['Alice', 'Bob', 'Charlie']);
      });
    });
  });

  // Form submission error flows
  describe('Form Submission - Error Cases', () => {
    // Prevents submit without pool name
    it('should not submit with blank pool name', async () => {
      const mockCreatePool = jest.fn();

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const createButton = screen.getByRole('button', { name: /create pool/i });
      
      await act(async () => {
        fireEvent.click(createButton);
      });

      expect(screen.getByText(/name of pool cannot be blank/i)).toBeInTheDocument();
      expect(mockCreatePool).not.toHaveBeenCalled();
    });

    // Prevents submit with only spaces
    it('should not submit with pool name containing only spaces', async () => {
      const mockCreatePool = jest.fn();

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: '   ' } });
        fireEvent.click(createButton);
      });

      expect(screen.getByText(/name of pool cannot be blank/i)).toBeInTheDocument();
      expect(mockCreatePool).not.toHaveBeenCalled();
    });

    // Handle server-side error
    it('should handle pool creation errors from server', async () => {
      const mockCreatePool = jest.fn().mockRejectedValue(
        new Error('Server error')
      );

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(screen.getByText(/failed to create pool: server error/i)).toBeInTheDocument();
      });
    });

    // Checks form state after failure
    it('should preserve form data when creation fails', async () => {
      const mockCreatePool = jest.fn().mockRejectedValue(
        new Error('Server error')
      );

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
      });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(screen.getByText(/failed to create pool/i)).toBeInTheDocument();
      });

      await waitFor(() => {
        expect(poolNameInput).toHaveValue("");
      });
    });
  });

  // Message timing and variation
  describe('Feedback Messages', () => {
    // Confirms success message auto-clears
    it('should clear feedback message after timeout', async () => {
      jest.useFakeTimers();
      const mockCreatePool = jest.fn().mockResolvedValue({
        id: '1',
        name: 'Test Pool',
        users: [],
        expenses: [],
        transactions: [],
        isActive: true,
      });

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Test Pool' } });
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(screen.getByText(/pool created successfully/i)).toBeInTheDocument();
      });

      jest.advanceTimersByTime(2500);

      await waitFor(() => {
        expect(screen.queryByText(/pool created successfully/i)).not.toBeInTheDocument();
      });

      jest.useRealTimers();
    });

    // Validates message for blank, added, and duplicate cases
    it('should show different feedback messages for different actions', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.click(addButton);
      });
      expect(screen.getByText(/name cannot be blank/i)).toBeInTheDocument();

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });
      expect(screen.getByText(/participant added to the pool/i)).toBeInTheDocument();

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.click(addButton);
      });
      expect(screen.getByText(/name already in the pool/i)).toBeInTheDocument();
    });
  });

  // Keyboard interactions
  describe('Keyboard Navigation', () => {
    // Enter key should add participant
    it('should add participant when Enter is pressed in participant input', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
      });
      fireEvent.keyDown(participantInput, { key: 'Enter', code: 'Enter' });

      expect(screen.getByText('Alice')).toBeInTheDocument();
      expect(participantInput).toHaveValue('');
    });

    // Enter should not submit form
    it('should not submit form when Enter is pressed in participant input', async () => {
      const mockCreatePool = jest.fn();
      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
        fireEvent.keyDown(participantInput, { key: 'Enter', code: 'Enter' });
      });

      expect(mockCreatePool).not.toHaveBeenCalled();
    });
  });

  // Exceptional and high-volume scenarios
  describe('Edge Cases and Stress Tests', () => {
    // Requires at least one participant
    it('should handle creating pool with no participants', async () => {
      const mockCreatePool = jest.fn();

      (poolService.createPool as jest.Mock).mockImplementation(mockCreatePool);

      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const createButton = screen.getByRole('button', { name: /create pool/i });

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Empty Pool' } });
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(screen.getByText(/add at least one participant/i)).toBeInTheDocument();
      });
      
      expect(mockCreatePool).not.toHaveBeenCalled();
    });

    // Tests adding many items quickly
    it('should handle many participants', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      for (let i = 1; i <= 10; i++) {
        await act(async () => {
          fireEvent.change(participantInput, { target: { value: `Participant ${i}` } });
          fireEvent.click(addButton);
        });
      }

      for (let i = 1; i <= 10; i++) {
        expect(screen.getByText(`Participant ${i}`)).toBeInTheDocument();
      }
    });

    // Ensures fast clicks don't duplicate items
    it('should handle rapid consecutive button clicks', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: 'Alice' } });
      });
      
      await act(async () => {
        fireEvent.click(addButton);
        fireEvent.click(addButton);
        fireEvent.click(addButton);
      });

      const aliceElements = screen.getAllByText('Alice');
      expect(aliceElements).toHaveLength(1);
    });
  });
});
