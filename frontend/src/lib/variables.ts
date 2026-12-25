/** Linha editável de variável: chave + valor digitado. */
export interface VariableRow {
  key: string
  value: string
}

/**
 * Converte o texto digitado no tipo JSON mais adequado: números e booleanos viram número/booleano,
 * o resto permanece texto. As Rules do backend comparam pelo tipo JSON (BR-053): número por valor, texto
 * exatamente.
 *
 * Com zero à esquerda ("007", CEP, matrícula) o valor é um identificador e continua texto, assim como
 * inteiros grandes demais para um número do JavaScript, que perderiam dígitos.
 */
export function parseValue(raw: string): unknown {
  const text = raw.trim()
  if (text === 'true' || text === 'false') {
    return text === 'true'
  }
  if (/^-?(0|[1-9]\d*)(\.\d+)?$/.test(text)) {
    const number = Number(text)
    if (!Number.isInteger(number) || Number.isSafeInteger(number)) {
      return number
    }
  }
  return raw
}

export function rowsToVariables(rows: VariableRow[]): Record<string, unknown> {
  const variables: Record<string, unknown> = {}
  for (const row of rows) {
    const key = row.key.trim()
    if (key) {
      variables[key] = parseValue(row.value)
    }
  }
  return variables
}

export function formatValue(value: unknown): string {
  if (value === null || value === undefined) {
    return '—'
  }
  if (typeof value === 'object') {
    return JSON.stringify(value)
  }
  return String(value)
}
