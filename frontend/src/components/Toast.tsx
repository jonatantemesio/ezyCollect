type ToastProps = {
  type: 'success' | 'error'
  message: string
}

export function Toast({ type, message }: ToastProps) {
  const styles =
    type === 'success'
      ? 'border-accent/40 bg-accent/10 text-accent'
      : 'border-coral/40 bg-coral/10 text-coral'

  return (
    <div className={`animate-riseIn rounded-xl border px-4 py-3 text-sm font-medium ${styles}`}>
      {message}
    </div>
  )
}
