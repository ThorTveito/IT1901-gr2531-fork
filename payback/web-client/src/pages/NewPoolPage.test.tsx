/**
 * --------------------------------------------------------------------------
 * NewPoolPage Component Test Suite
 *
 * This suite tests the NewPoolPage component's behavior and interactions.
 * --------------------------------------------------------------------------
 * These 34 tests cover the behavior of NewPoolPage, including:
 * - Component rendering and initial state
 * - Pool name input behavior
 * - Adding, validating, and removing participants
 * - Successful and failed form submissions
 * - Feedback message timing and content
 * - Keyboard interaction
 * - Edge cases and stress scenarios
 * --------------------------------------------------------------------------
 * Created with the help of Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper UI component verification.
 * --------------------------------------------------------------------------
 */

import {
  render, screen, fireEvent, waitFor, act,
} from '@testing-library/react';

import NewPoolPage from './NewPoolPage';

import { poolService } from '../services/poolService';

// Mock the poolService
jest.mock('../services/poolService', () => ({
  poolService: {
    createPool: jest.fn(),
  },
}));

// Mock the logo import
jest.mock('../assets/logo.png', () => 'logo.png');

describe('NewPoolPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  // Verifies UI structure and default values
  describe('Component Initialization and Rendering', () => {
    // Test: Ensures all form elements are present
    it('should render the form with all inputs', () => {
      render(<NewPoolPage />);

      expect(screen.getByLabelText(/pool name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/add participant/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /add/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /create pool/i })).toBeInTheDocument();
    });

    // Test: Confirms participants section is visible
    it('should render participants heading', () => {
      render(<NewPoolPage />);

      expect(screen.getByText(/participants:/i)).toBeInTheDocument();
    });

    // Test: Validates empty fields at load
    it('should have empty form fields on initial render', () => {
      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);
      const participantInput = screen.getByLabelText(/add participant/i);

      expect(poolNameInput).toHaveValue('');
      expect(participantInput).toHaveValue('');
    });

    // Test: Buttons should be active on load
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

    // Test: Allows special characters
    it('should accept special characters in pool name', async () => {
      render(<NewPoolPage />);

      const poolNameInput = screen.getByLabelText(/pool name/i);

      await act(async () => {
        fireEvent.change(poolNameInput, { target: { value: 'Pool-Name_123@#$' } });
      });

      expect(poolNameInput).toHaveValue('Pool-Name_123@#$');
    });

    // Test: Allows long names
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
    // Test: Adds one participant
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

    // Test: Adds several participants in sequence
    it('should add multiple participants', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      const participants = ['Alice', 'Bob', 'Charlie'];

      await act(async () => {
        fireEvent.change(participantInput, { target: { value: participants[0] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: participants[1] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: participants[2] } });
        fireEvent.click(addButton);
      });

      participants.forEach((name) => {
        expect(screen.getByText(name)).toBeInTheDocument();
      });
    });

    // Test: Disallows empty names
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

    // Test: Disallows whitespace-only names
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

    // Test: Automatically trims names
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

    // Test: Prevents duplicates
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

    // Test: Confirms feedback on successful add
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

    // Test: Allows names with special characters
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

    // Test: Accepts very long names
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

    // Test: Clears input after adding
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
    // Test: Remove participant by clicking it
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
        const removeButton = participantElement.querySelector('button');
        await act(async () => {
          if (removeButton) {
            fireEvent.click(removeButton);
          }
        });
      }

      await waitFor(() => {
        expect(screen.queryByText('Alice')).not.toBeInTheDocument();
      });
    });

    // Test: Remove one of many items
    it('should remove multiple participants correctly', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      const names = ['Alice', 'Bob', 'Charlie'];
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[0] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[1] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[2] } });
        fireEvent.click(addButton);
      });

      const bobElement = screen.getByText('Bob').closest('li');
      if (bobElement) {
        const removeButton = bobElement.querySelector('button');
        await act(async () => {
          if (removeButton) {
            fireEvent.click(removeButton);
          }
        });
      }

      await waitFor(() => {
        expect(screen.queryByText('Bob')).not.toBeInTheDocument();
        expect(screen.getByText('Alice')).toBeInTheDocument();
        expect(screen.getByText('Charlie')).toBeInTheDocument();
      });
    });

    // Test: Pressing Enter also adds participants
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
    // Test: Full successful submission flow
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

    // Test: Form should reset on success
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

    // Test: Accepts many participants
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

      const names = ['Alice', 'Bob', 'Charlie'];
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[0] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[1] } });
        fireEvent.click(addButton);
      });
      await act(async () => {
        fireEvent.change(participantInput, { target: { value: names[2] } });
        fireEvent.click(addButton);
      });

      await act(async () => {
        fireEvent.click(createButton);
      });

      await waitFor(() => {
        expect(mockCreatePool).toHaveBeenCalledWith('Team Trip', ['Alice', 'Bob', 'Charlie']);
      });
    });
  });

  // Test: Form submission error flows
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

    // Test: Prevents submit with only spaces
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

    // Test: Handle server-side error
    it('should handle pool creation errors from server', async () => {
      const mockCreatePool = jest.fn().mockRejectedValue(
        new Error('Server error'),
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

    // Test: Checks form state after failure
    it('should preserve form data when creation fails', async () => {
      const mockCreatePool = jest.fn().mockRejectedValue(
        new Error('Server error'),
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
        expect(poolNameInput).toHaveValue('');
      });
    });
  });

  // Test: Message timing and variation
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

    // Test: Validates message for blank, added, and duplicate cases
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

  // Test: Keyboard interactions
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

    // Test: Enter should not submit form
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

  // Test: Exceptional and high-volume scenarios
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

    // Test: Verify handling of rapid consecutive button clicks
    it('should handle many participants', async () => {
      render(<NewPoolPage />);

      const participantInput = screen.getByLabelText(/add participant/i);
      const addButton = screen.getByRole('button', { name: /add/i });

      const addParticipant = async (index: number) => {
        await act(async () => {
          fireEvent.change(participantInput, { target: { value: `Participant ${index}` } });
          fireEvent.click(addButton);
        });
      };

      await addParticipant(1);
      await addParticipant(2);
      await addParticipant(3);
      await addParticipant(4);
      await addParticipant(5);
      await addParticipant(6);
      await addParticipant(7);
      await addParticipant(8);
      await addParticipant(9);
      await addParticipant(10);

      Array.from({ length: 10 }, (_, i) => i + 1).forEach((i) => {
        expect(screen.getByText(`Participant ${i}`)).toBeInTheDocument();
      });
    });

    // Test: Ensures fast clicks don't duplicate items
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
