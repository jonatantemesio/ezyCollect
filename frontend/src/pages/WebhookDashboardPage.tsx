import { FormEvent, useEffect, useState } from 'react'
import {
  listWebhookDeliveries,
  listWebhooks,
  registerWebhook,
  updateWebhookStatus,
} from '../api/webhookApi'
import type { WebhookDeliveryLogResponse, WebhookResponse } from '../types'
import { Toast } from '../components/Toast'

export function WebhookDashboardPage() {
  const [webhooks, setWebhooks] = useState<WebhookResponse[]>([])
  const [selectedWebhookId, setSelectedWebhookId] = useState<number | null>(null)
  const [deliveryLogs, setDeliveryLogs] = useState<WebhookDeliveryLogResponse[]>([])
  const [newWebhookUrl, setNewWebhookUrl] = useState('')
  const [loading, setLoading] = useState(false)
  const [notice, setNotice] = useState<{ type: 'success' | 'error'; message: string } | null>(null)

  const loadWebhooks = async () => {
    setLoading(true)
    try {
      const data = await listWebhooks()
      setWebhooks(data)
    } catch (error) {
      console.error(error)
      setNotice({ type: 'error', message: 'Failed to load webhooks.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void loadWebhooks()
  }, [])

  const handleRegister = async (event: FormEvent) => {
    event.preventDefault()
    if (!/^https?:\/\/.+/.test(newWebhookUrl)) {
      setNotice({ type: 'error', message: 'Webhook URL must start with http:// or https://.' })
      return
    }

    try {
      await registerWebhook({ url: newWebhookUrl })
      setNewWebhookUrl('')
      setNotice({ type: 'success', message: 'Webhook registered successfully.' })
      await loadWebhooks()
    } catch (error) {
      console.error(error)
      setNotice({ type: 'error', message: 'Failed to register webhook.' })
    }
  }

  const toggleWebhook = async (webhook: WebhookResponse) => {
    try {
      await updateWebhookStatus(webhook.id, !webhook.active)
      setNotice({ type: 'success', message: `Webhook ${webhook.active ? 'disabled' : 'enabled'}.` })
      await loadWebhooks()
    } catch (error) {
      console.error(error)
      setNotice({ type: 'error', message: 'Failed to update webhook status.' })
    }
  }

  const loadDeliveries = async (webhookId: number) => {
    setSelectedWebhookId(webhookId)
    try {
      const logs = await listWebhookDeliveries(webhookId)
      setDeliveryLogs(logs)
    } catch (error) {
      console.error(error)
      setNotice({ type: 'error', message: 'Failed to load webhook deliveries.' })
    }
  }

  return (
    <section className="animate-riseIn rounded-3xl bg-cloud p-6 shadow-panel md:p-8">
      <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
        <div>
          <h2 className="font-heading text-2xl text-ink">Webhook Dashboard</h2>
          <p className="mt-1 text-sm text-ink/70">Manage active endpoints and inspect delivery retries.</p>
        </div>
        <form className="flex w-full flex-col gap-2 md:w-auto md:flex-row" onSubmit={handleRegister}>
          <input
            className="w-full rounded-xl border border-ink/20 bg-white px-3 py-2 outline-none ring-accent/40 focus:ring md:w-96"
            placeholder="https://example.com/webhook"
            value={newWebhookUrl}
            onChange={(e) => setNewWebhookUrl(e.target.value)}
          />
          <button className="rounded-xl bg-accent px-4 py-2 font-semibold text-white hover:brightness-110" type="submit">
            Add
          </button>
        </form>
      </div>

      {notice && (
        <div className="mt-4">
          <Toast type={notice.type} message={notice.message} />
        </div>
      )}

      <div className="mt-6 overflow-hidden rounded-2xl border border-ink/10">
        <table className="w-full border-collapse text-left text-sm">
          <thead className="bg-ink text-white">
            <tr>
              <th className="px-4 py-3">URL</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td className="px-4 py-4" colSpan={3}>Loading webhooks...</td>
              </tr>
            ) : webhooks.length === 0 ? (
              <tr>
                <td className="px-4 py-4" colSpan={3}>No webhooks registered yet.</td>
              </tr>
            ) : (
              webhooks.map((webhook) => (
                <tr key={webhook.id} className="border-t border-ink/10 bg-white/70">
                  <td className="px-4 py-3">{webhook.url}</td>
                  <td className="px-4 py-3">
                    <span className={`rounded-full px-2 py-1 text-xs font-semibold ${webhook.active ? 'bg-accent/20 text-accent' : 'bg-coral/20 text-coral'}`}>
                      {webhook.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="flex gap-2 px-4 py-3">
                    <button
                      className="rounded-lg border border-ink/20 px-3 py-1 hover:bg-ink/5"
                      onClick={() => toggleWebhook(webhook)}
                    >
                      {webhook.active ? 'Disable' : 'Enable'}
                    </button>
                    <button
                      className="rounded-lg border border-ink/20 px-3 py-1 hover:bg-ink/5"
                      onClick={() => loadDeliveries(webhook.id)}
                    >
                      Logs
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selectedWebhookId && (
        <div className="mt-6 rounded-2xl border border-ink/10 bg-white/60 p-4">
          <h3 className="font-heading text-lg text-ink">Delivery Logs - Webhook #{selectedWebhookId}</h3>
          <div className="mt-3 max-h-64 overflow-auto">
            {deliveryLogs.length === 0 ? (
              <p className="text-sm text-ink/70">No deliveries logged yet.</p>
            ) : (
              <ul className="grid gap-2 text-sm">
                {deliveryLogs.map((log) => (
                  <li key={log.id} className="rounded-xl border border-ink/10 bg-white p-3">
                    <p>
                      <strong>Status:</strong> {log.status} | <strong>Attempt:</strong> {log.attemptCount} |{' '}
                      <strong>Payment:</strong> {log.paymentId}
                    </p>
                    {log.lastError && <p className="text-coral"><strong>Error:</strong> {log.lastError}</p>}
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      )}
    </section>
  )
}
