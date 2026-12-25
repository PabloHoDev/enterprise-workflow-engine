import { render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { StateDiagram } from './StateDiagram'

const states = [
  { name: 'REQUESTED', type: 'INITIAL' as const },
  { name: 'PENDING_APPROVAL', type: 'INTERMEDIATE' as const },
  { name: 'APPROVED', type: 'TERMINAL' as const },
]
const transitions = [
  { action: 'submit', from: 'REQUESTED', to: 'PENDING_APPROVAL', requiredRole: null, rules: [] },
  { action: 'approve', from: 'PENDING_APPROVAL', to: 'APPROVED', requiredRole: null, rules: [] },
]

/** O jsdom não calcula layout: simula a largura do conteúdo e a do contêiner. */
function simulateWidths(scrollWidth: number, clientWidth: number) {
  vi.spyOn(HTMLElement.prototype, 'scrollWidth', 'get').mockReturnValue(scrollWidth)
  vi.spyOn(HTMLElement.prototype, 'clientWidth', 'get').mockReturnValue(clientWidth)
}

describe('StateDiagram', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('tells that the flow continues sideways when it is wider than the card', () => {
    // Reproduz a #153: o diagrama cortado não dava sinal de que havia mais fluxo para o lado.
    simulateWidths(956, 580)

    render(<StateDiagram states={states} transitions={transitions} />)

    expect(screen.getByText('Role para o lado para ver o fluxo inteiro.')).toBeInTheDocument()
  })

  it('shows no hint when the whole flow fits', () => {
    simulateWidths(900, 900)

    render(<StateDiagram states={states} transitions={transitions} />)

    expect(screen.queryByText('Role para o lado para ver o fluxo inteiro.')).not.toBeInTheDocument()
    expect(screen.getByRole('img', { name: /3 estados e 2 transições/ })).toBeInTheDocument()
  })
})
