interface Props { size?: 'sm' | 'md' | 'lg'; label?: string; }
const sizes = { sm: 'h-4 w-4 border-2', md: 'h-7 w-7 border-2', lg: 'h-10 w-10 border-[3px]' };

export function LoadingSpinner({ size = 'md', label = 'Loading…' }: Props) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-16" role="status">
      <div className={`${sizes[size]} animate-spin rounded-full border-gray-200 border-t-blue-600`} aria-hidden="true" />
      <span className="text-sm text-gray-400 font-medium">{label}</span>
    </div>
  );
}

export function TableSkeleton({ rows = 5, cols = 5 }: { rows?: number; cols?: number }) {
  return (
    <>
      {Array.from({ length: rows }).map((_, r) => (
        <tr key={r} className="border-b border-gray-100">
          {Array.from({ length: cols }).map((_, c) => (
            <td key={c} className="px-4 py-3.5">
              <div className="h-4 bg-gray-100 rounded animate-pulse" style={{ width: `${60 + (c * 11) % 30}%` }} />
            </td>
          ))}
        </tr>
      ))}
    </>
  );
}
