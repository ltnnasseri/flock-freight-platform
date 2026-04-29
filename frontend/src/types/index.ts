// ============================================================
// Domain types matching backend DTO contracts
// ============================================================

export type ShipmentStatus =
  | 'PENDING'
  | 'POOLING'
  | 'POOLED'
  | 'ASSIGNED'
  | 'PICKED_UP'
  | 'IN_TRANSIT'
  | 'DELIVERED'
  | 'CANCELLED';

export type PoolStatus =
  | 'FORMING'
  | 'CONFIRMED'
  | 'ASSIGNED'
  | 'IN_TRANSIT'
  | 'COMPLETED'
  | 'DISSOLVED';

export type PoolingStrategy = 'GEOGRAPHIC' | 'WEIGHT_OPTIMIZED' | 'TIME_SENSITIVE';

export interface LocationDto {
  address: string;
  city: string;
  state: string;
  zip: string;
  lat?: number;
  lon?: number;
}

export interface ShipmentResponse {
  id: string;
  shipperId: string;
  shipperName: string;
  referenceNumber: string;
  status: ShipmentStatus;
  origin: LocationDto;
  destination: LocationDto;
  weightLbs: number;
  linearFeet?: number;
  palletCount?: number;
  commodityType?: string;
  hazmat: boolean;
  temperatureControlled: boolean;
  pickupWindowStart: string;
  pickupWindowEnd: string;
  deliveryWindowStart: string;
  deliveryWindowEnd: string;
  quotedRateCents?: number;
  finalRateCents?: number;
  poolCode?: string;
  createdAt: string;
  updatedAt: string;
}

export interface PoolResponse {
  id: string;
  poolCode: string;
  status: PoolStatus;
  carrierName?: string;
  carrierMcNumber?: string;
  shipments: ShipmentResponse[];
  shipmentCount: number;
  totalWeightLbs?: number;
  efficiencyScore?: number;
  routeDistanceMiles?: number;
  createdAt: string;
  updatedAt: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface CreateShipmentRequest {
  shipperId: string;
  referenceNumber: string;
  originAddress: string;
  originCity: string;
  originState: string;
  originZip: string;
  originLat?: number;
  originLon?: number;
  destAddress: string;
  destCity: string;
  destState: string;
  destZip: string;
  destLat?: number;
  destLon?: number;
  weightLbs: number;
  linearFeet?: number;
  palletCount?: number;
  commodityType?: string;
  hazmat?: boolean;
  temperatureControlled?: boolean;
  pickupWindowStart: string;
  pickupWindowEnd: string;
  deliveryWindowStart: string;
  deliveryWindowEnd: string;
}

export interface PoolingCycleResult {
  poolsCreated: number;
  shipmentsPooled: number;
  shipmentsUnmatched: number;
  averageEfficiency: number;
}

export const STATUS_COLORS: Record<ShipmentStatus, string> = {
  PENDING:     'bg-yellow-100 text-yellow-800',
  POOLING:     'bg-blue-100 text-blue-800',
  POOLED:      'bg-indigo-100 text-indigo-800',
  ASSIGNED:    'bg-purple-100 text-purple-800',
  PICKED_UP:   'bg-orange-100 text-orange-800',
  IN_TRANSIT:  'bg-cyan-100 text-cyan-800',
  DELIVERED:   'bg-green-100 text-green-800',
  CANCELLED:   'bg-red-100 text-red-800',
};

export const POOL_STATUS_COLORS: Record<PoolStatus, string> = {
  FORMING:    'bg-yellow-100 text-yellow-800',
  CONFIRMED:  'bg-blue-100 text-blue-800',
  ASSIGNED:   'bg-purple-100 text-purple-800',
  IN_TRANSIT: 'bg-cyan-100 text-cyan-800',
  COMPLETED:  'bg-green-100 text-green-800',
  DISSOLVED:  'bg-gray-100 text-gray-800',
};
