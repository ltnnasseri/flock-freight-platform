import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useCreateShipment } from '@/hooks/useShipments';
import type { CreateShipmentRequest } from '@/types';

const schema = z.object({
  shipperId: z.string().uuid('Invalid shipper ID'),
  referenceNumber: z.string().min(1).max(100),
  originAddress: z.string().min(1),
  originCity: z.string().min(1),
  originState: z.string().length(2),
  originZip: z.string().min(5).max(10),
  destAddress: z.string().min(1),
  destCity: z.string().min(1),
  destState: z.string().length(2),
  destZip: z.string().min(5).max(10),
  weightLbs: z.coerce.number().positive().max(44000, 'Weight cannot exceed 44,000 lbs (max truck capacity)'),
  linearFeet: z.coerce.number().positive().optional(),
  palletCount: z.coerce.number().int().positive().optional(),
  commodityType: z.string().optional(),
  hazmat: z.boolean().default(false),
  temperatureControlled: z.boolean().default(false),
  pickupWindowStart: z.string().min(1, 'Required'),
  pickupWindowEnd: z.string().min(1, 'Required'),
  deliveryWindowStart: z.string().min(1, 'Required'),
  deliveryWindowEnd: z.string().min(1, 'Required'),
}).superRefine((data, ctx) => {
  if (data.pickupWindowStart && data.pickupWindowEnd) {
    if (new Date(data.pickupWindowEnd) <= new Date(data.pickupWindowStart)) {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        path: ['pickupWindowEnd'],
        message: 'Pickup end must be after pickup start',
      });
    }
  }
  if (data.deliveryWindowStart && data.deliveryWindowEnd) {
    if (new Date(data.deliveryWindowEnd) <= new Date(data.deliveryWindowStart)) {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        path: ['deliveryWindowEnd'],
        message: 'Delivery end must be after delivery start',
      });
    }
  }
  if (data.pickupWindowEnd && data.deliveryWindowStart) {
    if (new Date(data.deliveryWindowStart) <= new Date(data.pickupWindowEnd)) {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        path: ['deliveryWindowStart'],
        message: 'Delivery window must start after pickup window ends',
      });
    }
  }
});

type FormValues = z.infer<typeof schema>;

interface Props {
  defaultShipperId?: string;
  onSuccess?: () => void;
}

export function ShipmentForm({ defaultShipperId = '', onSuccess }: Props) {
  const { mutate, isPending, isError, error } = useCreateShipment();

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { shipperId: defaultShipperId, hazmat: false, temperatureControlled: false },
  });

  const onSubmit = (data: FormValues) => {
    const request: CreateShipmentRequest = {
      ...data,
      pickupWindowStart: new Date(data.pickupWindowStart).toISOString(),
      pickupWindowEnd: new Date(data.pickupWindowEnd).toISOString(),
      deliveryWindowStart: new Date(data.deliveryWindowStart).toISOString(),
      deliveryWindowEnd: new Date(data.deliveryWindowEnd).toISOString(),
    };
    mutate(request, { onSuccess: () => { reset(); onSuccess?.(); } });
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-6 bg-white p-6 rounded-xl shadow-sm border border-gray-200">
      <div className="flex items-center gap-3 pb-4 border-b border-gray-100">
        <div className="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
          <svg className="w-4 h-4 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" /></svg>
        </div>
        <div>
          <h2 className="text-base font-bold text-gray-900">New Shipment Request</h2>
          <p className="text-xs text-gray-400">Fill in origin, destination and freight details</p>
        </div>
      </div>

      {isError && (
        <div className="flex items-start gap-3 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg text-sm">
          <svg className="h-4 w-4 shrink-0 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
          {error?.message ?? 'Failed to create shipment.'}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <FormField label="Shipper ID" error={errors.shipperId?.message}>
          <input {...register('shipperId')} placeholder="UUID" className={inputClass} />
        </FormField>
        <FormField label="Reference Number" error={errors.referenceNumber?.message}>
          <input {...register('referenceNumber')} placeholder="PO-2024-001" className={inputClass} />
        </FormField>
      </div>

      <fieldset className="border border-gray-200 rounded-lg p-4">
        <legend className="text-sm font-medium text-gray-700 px-2">Origin</legend>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3 mt-2">
          <FormField label="Address" error={errors.originAddress?.message} className="md:col-span-2">
            <input {...register('originAddress')} className={inputClass} />
          </FormField>
          <FormField label="City" error={errors.originCity?.message}>
            <input {...register('originCity')} className={inputClass} />
          </FormField>
          <FormField label="State" error={errors.originState?.message}>
            <input {...register('originState')} maxLength={2} placeholder="CA" className={inputClass} />
          </FormField>
          <FormField label="ZIP" error={errors.originZip?.message}>
            <input {...register('originZip')} placeholder="90001" className={inputClass} />
          </FormField>
        </div>
      </fieldset>

      <fieldset className="border border-gray-200 rounded-lg p-4">
        <legend className="text-sm font-medium text-gray-700 px-2">Destination</legend>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3 mt-2">
          <FormField label="Address" error={errors.destAddress?.message} className="md:col-span-2">
            <input {...register('destAddress')} className={inputClass} />
          </FormField>
          <FormField label="City" error={errors.destCity?.message}>
            <input {...register('destCity')} className={inputClass} />
          </FormField>
          <FormField label="State" error={errors.destState?.message}>
            <input {...register('destState')} maxLength={2} placeholder="AZ" className={inputClass} />
          </FormField>
          <FormField label="ZIP" error={errors.destZip?.message}>
            <input {...register('destZip')} placeholder="85001" className={inputClass} />
          </FormField>
        </div>
      </fieldset>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <FormField label="Weight (lbs)" error={errors.weightLbs?.message}>
          <input {...register('weightLbs')} type="number" placeholder="15000" className={inputClass} />
        </FormField>
        <FormField label="Linear Feet" error={errors.linearFeet?.message}>
          <input {...register('linearFeet')} type="number" placeholder="24" className={inputClass} />
        </FormField>
        <FormField label="Pallet Count" error={errors.palletCount?.message}>
          <input {...register('palletCount')} type="number" placeholder="12" className={inputClass} />
        </FormField>
        <FormField label="Commodity Type" error={errors.commodityType?.message} className="md:col-span-3">
          <input {...register('commodityType')} placeholder="Consumer Goods" className={inputClass} />
        </FormField>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <FormField label="Pickup Window Start" error={errors.pickupWindowStart?.message}>
          <input {...register('pickupWindowStart')} type="datetime-local" className={inputClass} />
        </FormField>
        <FormField label="Pickup Window End" error={errors.pickupWindowEnd?.message}>
          <input {...register('pickupWindowEnd')} type="datetime-local" className={inputClass} />
        </FormField>
        <FormField label="Delivery Window Start" error={errors.deliveryWindowStart?.message}>
          <input {...register('deliveryWindowStart')} type="datetime-local" className={inputClass} />
        </FormField>
        <FormField label="Delivery Window End" error={errors.deliveryWindowEnd?.message}>
          <input {...register('deliveryWindowEnd')} type="datetime-local" className={inputClass} />
        </FormField>
      </div>

      <div className="flex gap-6">
        <label className="flex items-center gap-2 text-sm text-gray-700 cursor-pointer">
          <input {...register('hazmat')} type="checkbox" className="rounded border-gray-300 text-blue-600" />
          Hazmat
        </label>
        <label className="flex items-center gap-2 text-sm text-gray-700 cursor-pointer">
          <input {...register('temperatureControlled')} type="checkbox" className="rounded border-gray-300 text-blue-600" />
          Temperature Controlled
        </label>
      </div>

      <button
        type="submit"
        disabled={isPending}
        className="w-full bg-blue-600 hover:bg-blue-700 disabled:opacity-60 disabled:cursor-not-allowed text-white font-semibold py-2.5 px-6 rounded-lg transition-colors shadow-sm shadow-blue-200 flex items-center justify-center gap-2"
      >
        {isPending ? (
          <><span className="h-4 w-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Submitting…</>
        ) : 'Submit Shipment'}
      </button>
    </form>
  );
}

const inputClass = 'w-full border border-gray-200 rounded-lg px-3 py-2 text-sm bg-gray-50 focus:bg-white focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-400 transition-colors';

function FormField({
  label, error, children, className = '',
}: { label: string; error?: string; children: React.ReactNode; className?: string }) {
  return (
    <div className={className}>
      <label className="block text-xs font-semibold text-gray-600 uppercase tracking-wide mb-1.5">{label}</label>
      {children}
      {error && <p className="mt-1 text-xs text-red-600 flex items-center gap-1">
        <svg className="h-3 w-3 shrink-0" fill="currentColor" viewBox="0 0 20 20"><path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" /></svg>
        {error}
      </p>}
    </div>
  );
}
