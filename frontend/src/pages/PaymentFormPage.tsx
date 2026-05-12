import { FormEvent, useState } from 'react'
import { createPayment } from '../api/paymentApi'
import type { PaymentRequest, PaymentResponse } from '../types'
import { Toast } from '../components/Toast'

const initialState: PaymentRequest = {
  firstName: '',
  lastName: '',
  zipCode: '',
  cardNumber: '',
}

export function PaymentFormPage() {
  const [formData, setFormData] = useState<PaymentRequest>(initialState)
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState<PaymentResponse | null>(null)
  const [error, setError] = useState<string>('')

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()
    setError('')
    setResult(null)

    if (!/^\d{13,19}$/.test(formData.cardNumber)) {
      setError('Card number must contain 13 to 19 digits.')
      return
    }

    setLoading(true)
    try {
      const response = await createPayment(formData)
      setResult(response)
      setFormData(initialState)
    } catch (submitError) {
      setError('Failed to create payment. Please verify the data and try again.')
      console.error(submitError)
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="animate-riseIn rounded-3xl bg-cloud p-6 shadow-panel md:p-8">
      <h2 className="font-heading text-2xl text-ink">Create Payment</h2>
      <p className="mt-1 text-sm text-ink/70">Card data is encrypted server-side before storage.</p>

      <form className="mt-6 grid gap-4 md:grid-cols-2" onSubmit={onSubmit}>
        <label className="grid gap-2 text-sm">
          <span className="font-semibold text-ink">First Name</span>
          <input
            className="rounded-xl border border-ink/20 bg-white px-3 py-2 outline-none ring-accent/40 focus:ring"
            value={formData.firstName}
            onChange={(e) => setFormData((prev) => ({ ...prev, firstName: e.target.value }))}
            required
          />
        </label>

        <label className="grid gap-2 text-sm">
          <span className="font-semibold text-ink">Last Name</span>
          <input
            className="rounded-xl border border-ink/20 bg-white px-3 py-2 outline-none ring-accent/40 focus:ring"
            value={formData.lastName}
            onChange={(e) => setFormData((prev) => ({ ...prev, lastName: e.target.value }))}
            required
          />
        </label>

        <label className="grid gap-2 text-sm">
          <span className="font-semibold text-ink">ZIP Code</span>
          <input
            className="rounded-xl border border-ink/20 bg-white px-3 py-2 outline-none ring-accent/40 focus:ring"
            value={formData.zipCode}
            onChange={(e) => setFormData((prev) => ({ ...prev, zipCode: e.target.value }))}
            required
          />
        </label>

        <label className="grid gap-2 text-sm">
          <span className="font-semibold text-ink">Card Number</span>
          <input
            className="rounded-xl border border-ink/20 bg-white px-3 py-2 outline-none ring-accent/40 focus:ring"
            value={formData.cardNumber}
            onChange={(e) => setFormData((prev) => ({ ...prev, cardNumber: e.target.value.replace(/\D/g, '') }))}
            maxLength={19}
            required
          />
        </label>

        <div className="md:col-span-2">
          <button
            type="submit"
            disabled={loading}
            className="rounded-xl bg-accent px-5 py-2.5 font-semibold text-white transition hover:brightness-110 disabled:cursor-not-allowed disabled:opacity-70"
          >
            {loading ? 'Processing...' : 'Create Payment'}
          </button>
        </div>
      </form>

      <div className="mt-4 grid gap-3">
        {error && <Toast type="error" message={error} />}
        {result && (
          <Toast
            type="success"
            message={`Payment #${result.paymentId} created successfully (${result.maskedCardNumber}).`}
          />
        )}
      </div>
    </section>
  )
}
