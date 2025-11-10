/**
 * ---------------------------------------------------------------------------
 * InfoCard Component Test Suite
 *
 * This file contains comprehensive tests for the InfoCard component,
 * which displays expandable information about the Payback application.
 * ---------------------------------------------------------------------------
 * Test Coverage: 6 tests covering:
 * - Component rendering and display
 * - Collapsed/expanded state management
 * - Click interaction for expansion/collapse
 * - Keyboard accessibility (Enter key support)
 * - Toggle functionality between states
 * - Content visibility in different states
 * --------------------------------------------------------------------------
 * Created with assistance from Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper UI component verification.
 * --------------------------------------------------------------------------
 */

import { render, screen, fireEvent } from '@testing-library/react';
import InfoCard from './InfoCard';

describe('InfoCard', () => {
  // Test: Verify InfoCard renders with correct title and description text
  it('renders the card with title and basic info', () => {
    render(<InfoCard />);

    expect(screen.getByText('About Payback')).toBeInTheDocument();
    expect(screen.getByText(/Payback helps you split expenses/)).toBeInTheDocument();
  });

  // Test: Verify InfoCard is initially collapsed with down chevron and hidden content
  it('shows collapsed state by default', () => {
    render(<InfoCard />);

    // Should show down chevron when collapsed (check by class name)
    expect(document.querySelector('.lucide-chevron-down')).toBeInTheDocument();
    expect(document.querySelector('.lucide-chevron-up')).not.toBeInTheDocument();

    // Expanded content should not be visible
    expect(screen.queryByText('Key Features')).not.toBeInTheDocument();
    expect(screen.queryByText('How to Use')).not.toBeInTheDocument();
  });

  // Test: Verify clicking InfoCard expands it and shows detailed content with up chevron
  it('expands and shows additional content when clicked', () => {
    render(<InfoCard />);

    const card = screen.getByRole('button');
    fireEvent.click(card);

    // Should show up chevron when expanded (check by class name)
    expect(document.querySelector('.lucide-chevron-up')).toBeInTheDocument();
    expect(document.querySelector('.lucide-chevron-down')).not.toBeInTheDocument();

    // Expanded content should be visible
    expect(screen.getByText('Key Features')).toBeInTheDocument();
    expect(screen.getByText('How to Use')).toBeInTheDocument();
    expect(screen.getByText('Create expense pools with multiple participants')).toBeInTheDocument();
    expect(screen.getByText(/Create a Pool:/)).toBeInTheDocument();
  });

  // Test: Verify InfoCard toggles between expanded and collapsed states on repeated clicks
  it('toggles between expanded and collapsed when clicked multiple times', () => {
    render(<InfoCard />);

    const card = screen.getByRole('button');

    // Initially collapsed
    expect(screen.queryByText('Key Features')).not.toBeInTheDocument();

    // Click to expand
    fireEvent.click(card);
    expect(screen.getByText('Key Features')).toBeInTheDocument();

    // Click to collapse
    fireEvent.click(card);
    expect(screen.queryByText('Key Features')).not.toBeInTheDocument();
  });

  // Test: Verify InfoCard expands when Enter key is pressed for keyboard accessibility
  it('expands when Enter key is pressed', () => {
    render(<InfoCard />);

    const card = screen.getByRole('button');

    // Initially collapsed
    expect(screen.queryByText('Key Features')).not.toBeInTheDocument();

    // Press Enter to expand
    fireEvent.keyPress(card, { key: 'Enter', code: 'Enter', charCode: 13 });

    expect(screen.getByText('Key Features')).toBeInTheDocument();
  });

  // Test: Verify InfoCard does not expand when non-Enter keys are pressed
  it('does not expand when other keys are pressed', () => {
    render(<InfoCard />);

    const card = screen.getByRole('button');
    fireEvent.keyPress(card, { key: 'Space', code: 'Space' });

    expect(screen.queryByText('Key Features')).not.toBeInTheDocument();
  });
});
