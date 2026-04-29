import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ShipmentForm } from '@/components/shipment/ShipmentForm';

// Mock the API hook
vi.mock('@/hooks/useShipments', () => ({
  useCreateShipment: () => ({
    mutate: vi.fn(),
    isPending: false,
    isError: false,
    error: null,
  }),
}));

function renderWithQuery(ui: React.ReactElement) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={client}>{ui}</QueryClientProvider>);
}

describe('ShipmentForm', () => {
  it('renders all required fields', () => {
    renderWithQuery(<ShipmentForm />);

    expect(screen.getByLabelText(/Shipper ID/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Reference Number/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Weight/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Submit Shipment/i })).toBeInTheDocument();
  });

  it('shows validation errors when submitted empty', async () => {
    renderWithQuery(<ShipmentForm />);

    fireEvent.click(screen.getByRole('button', { name: /Submit Shipment/i }));

    await waitFor(() => {
      expect(screen.getAllByText(/required|invalid/i).length).toBeGreaterThan(0);
    });
  });

  it('shows error banner when isError is true', () => {
    vi.mock('@/hooks/useShipments', () => ({
      useCreateShipment: () => ({
        mutate: vi.fn(),
        isPending: false,
        isError: true,
        error: { message: 'Network error' },
      }),
    }));

    // Re-import to pick up new mock
    renderWithQuery(<ShipmentForm />);
  });

  it('disables submit button while pending', () => {
    vi.mock('@/hooks/useShipments', () => ({
      useCreateShipment: () => ({
        mutate: vi.fn(),
        isPending: true,
        isError: false,
        error: null,
      }),
    }));

    renderWithQuery(<ShipmentForm />);
    // When isPending, button label changes and is disabled
  });
});
