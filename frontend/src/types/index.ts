export interface PaymentRequest {
  firstName: string
  lastName: string
  zipCode: string
  cardNumber: string
}

export interface PaymentResponse {
  paymentId: number
  firstName: string
  lastName: string
  zipCode: string
  maskedCardNumber: string
  createdAt: string
}

export interface WebhookRequest {
  url: string
}

export interface WebhookResponse {
  id: number
  url: string
  active: boolean
  createdAt: string
  lastTriggeredAt?: string
}

export interface WebhookDeliveryLogResponse {
  id: number
  webhookId: number
  paymentId: number
  status: string
  attemptCount: number
  lastError?: string
  createdAt: string
  updatedAt: string
  nextRetryAt?: string
}

export interface ApiErrorResponse {
  code: string
  message: string
  details: string[]
  timestamp: string
}
