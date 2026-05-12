import { useState } from 'react'
import { PaymentFormPage } from './pages/PaymentFormPage'
import { WebhookDashboardPage } from './pages/WebhookDashboardPage'

type Tab = 'payments' | 'webhooks'

function App() {
  const [activeTab, setActiveTab] = useState<Tab>('payments')

  return (
    <main className="min-h-screen bg-canvas px-4 py-8 font-body text-ink md:px-8">
      <div className="mx-auto max-w-5xl">
        <header className="mb-6 rounded-3xl bg-gradient-to-r from-accent to-ink p-6 text-white shadow-panel md:p-8">
          <h1 className="font-heading text-3xl md:text-4xl">EzyCollect Payments</h1>
          <p className="mt-2 text-sm text-white/90 md:text-base">
            Secure card tokenization and resilient webhook dispatch.
          </p>
          <div className="mt-5 flex flex-wrap gap-3">
            <button
              className={`rounded-xl px-4 py-2 text-sm font-semibold transition ${
                activeTab === 'payments' ? 'bg-white text-ink' : 'bg-white/20 text-white hover:bg-white/30'
              }`}
              onClick={() => setActiveTab('payments')}
            >
              Payment Form
            </button>
            <button
              className={`rounded-xl px-4 py-2 text-sm font-semibold transition ${
                activeTab === 'webhooks' ? 'bg-white text-ink' : 'bg-white/20 text-white hover:bg-white/30'
              }`}
              onClick={() => setActiveTab('webhooks')}
            >
              Webhook Dashboard
            </button>
          </div>
        </header>

        {activeTab === 'payments' ? <PaymentFormPage /> : <WebhookDashboardPage />}
      </div>
    </main>
  )
}

export default App
