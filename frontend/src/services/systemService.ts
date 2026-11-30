import type { SystemStatus } from '../types/system'

export async function getSystemStatus(): Promise<SystemStatus> {
  const response = await fetch('/api/v1/system/status')

  if (!response.ok) {
    throw new Error(`Request failed with status ${response.status}`)
  }

  return (await response.json()) as SystemStatus
}