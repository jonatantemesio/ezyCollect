import client from './client'
import type { PaymentRequest, PaymentResponse } from '../types'

export async function createPayment(payload: PaymentRequest): Promise<PaymentResponse> {
  const response = await client.post<PaymentResponse>('/api/v1/payments', payload)
  return response.data
}
