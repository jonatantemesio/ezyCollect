import client from './client'
import type { WebhookDeliveryLogResponse, WebhookRequest, WebhookResponse } from '../types'

export async function registerWebhook(payload: WebhookRequest): Promise<WebhookResponse> {
  const response = await client.post<WebhookResponse>('/api/v1/webhooks', payload)
  return response.data
}

export async function listWebhooks(): Promise<WebhookResponse[]> {
  const response = await client.get<WebhookResponse[]>('/api/v1/webhooks')
  return response.data
}

export async function updateWebhookStatus(id: number, active: boolean): Promise<WebhookResponse> {
  const response = await client.put<WebhookResponse>(`/api/v1/webhooks/${id}/toggle`, { active })
  return response.data
}

export async function listWebhookDeliveries(id: number): Promise<WebhookDeliveryLogResponse[]> {
  const response = await client.get<WebhookDeliveryLogResponse[]>(`/api/v1/webhooks/${id}/deliveries`)
  return response.data
}
