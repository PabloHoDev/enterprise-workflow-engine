import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { segment, workflowsApi } from './endpoints'

describe('segment', () => {
  it('keeps ordinary values readable', () => {
    expect(segment('3f2b8c1e-0000-4000-8000-000000000001')).toBe('3f2b8c1e-0000-4000-8000-000000000001')
    expect(segment('ana.silva')).toBe('ana.silva')
  })

  it('never lets a value add path segments', () => {
    expect(segment('../users')).toBe('..%2Fusers')
    expect(segment('a/b?c#d')).toBe('a%2Fb%3Fc%23d')
    expect(segment('..')).toBe('%2E%2E')
    expect(segment('.')).toBe('%2E')
  })
})

describe('workflowsApi', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => vi.stubGlobal('fetch', fetchMock))
  afterEach(() => {
    fetchMock.mockReset()
    vi.unstubAllGlobals()
  })

  it('encodes the workflow id taken from the page URL', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response('{}', { status: 200, headers: { 'Content-Type': 'application/json' } }),
    )

    await workflowsApi.get('../users')

    expect(fetchMock.mock.calls[0]![0]).toBe('/api/v1/workflows/..%2Fusers')
  })
})
