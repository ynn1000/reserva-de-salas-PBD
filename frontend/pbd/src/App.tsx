import { useCallback, useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { api } from './api'
import { RESOURCE_DEFINITIONS } from './api'
import type { Disciplina, Equipamento, Espaco, Horario, Reserva, ResourceKey, ResourceRow, Usuario } from './api'
import './App.css'

type Section = 'calendario' | ResourceKey

const SECTIONS: { id: Section; label: string }[] = [
  { id: 'calendario', label: 'Calendário' },
  { id: 'reserva', label: 'Reservas' },
  { id: 'espaco', label: 'Espaços' },
  { id: 'equipamento', label: 'Equipamentos' },
  { id: 'horario', label: 'Horários' },
  { id: 'disciplina', label: 'Disciplinas' },
  { id: 'usuario', label: 'Usuários' },
]

const MESES = [
  'janeiro', 'fevereiro', 'março', 'abril', 'maio', 'junho',
  'julho', 'agosto', 'setembro', 'outubro', 'novembro', 'dezembro',
]
const DIAS_SEMANA = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom']

function dataKey(year: number, month: number, day: number) {
  return `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}

function monthCells(year: number, month: number) {
  const offset = (new Date(year, month, 1).getDay() + 6) % 7
  const days = new Date(year, month + 1, 0).getDate()
  const cells: (number | null)[] = Array.from({ length: offset }, () => null)

  for (let day = 1; day <= days; day += 1) cells.push(day)
  while (cells.length % 7 !== 0) cells.push(null)
  return cells
}

function fetchCalendarData() {
  return Promise.all([
    api.listReservas(),
    api.listEspacos(),
    api.listHorarios(),
    api.listUsuarios(),
    api.listDisciplinas(),
  ])
}

type CalendarData = Awaited<ReturnType<typeof fetchCalendarData>>

function App() {
  const [visibleMonth, setVisibleMonth] = useState(() => {
    const now = new Date()
    return new Date(now.getFullYear(), now.getMonth(), 1)
  })
  const [reservas, setReservas] = useState<Reserva[]>([])
  const [espacos, setEspacos] = useState<Espaco[]>([])
  const [horarios, setHorarios] = useState<Horario[]>([])
  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [disciplinas, setDisciplinas] = useState<Disciplina[]>([])
  const [equipamentosEspaco, setEquipamentosEspaco] = useState<Equipamento[]>([])
  const [equipamentosLoading, setEquipamentosLoading] = useState(false)
  const [equipamentosError, setEquipamentosError] = useState('')
  const [activeSection, setActiveSection] = useState<Section>('calendario')
  const [resourceRows, setResourceRows] = useState<ResourceRow[]>([])
  const [resourceLoading, setResourceLoading] = useState(true)
  const [resourceFormOpen, setResourceFormOpen] = useState(false)
  const [resourceEditing, setResourceEditing] = useState<ResourceRow | null>(null)
  const [selectedDate, setSelectedDate] = useState('')
  const [activeReserva, setActiveReserva] = useState<Reserva | null>(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  function reportError(message: string, error: unknown) {
    console.error(message, error)
    setError(message)
  }

  const applyData = useCallback(([reservationData, spaceData, scheduleData, userData, subjectData]: CalendarData) => {
    setError('')
    setReservas(reservationData)
    setEspacos(spaceData)
    setHorarios(scheduleData)
    setUsuarios(userData)
    setDisciplinas(subjectData)
  }, [])

  const loadData = useCallback(async () => {
    try {
      applyData(await fetchCalendarData())
    } catch (loadError) {
      reportError('Não foi possível carregar os dados do servidor.', loadError)
    } finally {
      setLoading(false)
    }
  }, [applyData])

  function navigate(section: Section) {
    if (section === activeSection) return
    setActiveSection(section)
    setError('')
    setResourceLoading(section !== 'calendario')
    setResourceRows([])
    setShowForm(false)
    setActiveReserva(null)
    setResourceFormOpen(false)
    setResourceEditing(null)
  }

  async function refreshResource() {
    if (activeSection === 'calendario') return
    setResourceLoading(true)
    try {
      setResourceRows(await api.listResource(activeSection))
      setError('')
    } catch (loadError) {
      reportError('Não foi possível carregar os dados.', loadError)
    } finally {
      setResourceLoading(false)
    }
  }

  function openResourceForm(row: ResourceRow | null = null) {
    setResourceEditing(row)
    setResourceFormOpen(true)
    setError('')
  }

  async function saveResource(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (activeSection === 'calendario') return

    const definition = RESOURCE_DEFINITIONS[activeSection]
    const form = new FormData(event.currentTarget)
    const payload = Object.fromEntries(definition.fields.map((field) => {
      const value = String(form.get(field.name) ?? '')
      return [
        field.name,
        field.type === 'number' ? (value ? Number(value) : null) : (value || null),
      ]
    }))

    setSaving(true)
    setError('')
    try {
      if (resourceEditing) {
        await api.updateResource(
          activeSection,
          Number(resourceEditing[definition.idField]),
          payload,
        )
      } else {
        await api.createResource(activeSection, payload)
      }
      setResourceFormOpen(false)
      setResourceEditing(null)
      await refreshResource()
    } catch (saveError) {
      reportError('Não foi possível salvar.', saveError)
    } finally {
      setSaving(false)
    }
  }

  async function deleteResource(row: ResourceRow) {
    if (activeSection === 'calendario') return
    const definition = RESOURCE_DEFINITIONS[activeSection]
    setSaving(true)
    setError('')
    try {
      await api.deleteResource(activeSection, Number(row[definition.idField]))
      await refreshResource()
    } catch (deleteError) {
      reportError('Não foi possível excluir.', deleteError)
    } finally {
      setSaving(false)
    }
  }

  useEffect(() => {
    let active = true
    void fetchCalendarData()
      .then((data) => {
        if (active) applyData(data)
      })
      .catch((loadError: unknown) => {
        if (active) reportError('Não foi possível carregar os dados do servidor.', loadError)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [applyData])

  useEffect(() => {
    if (activeSection === 'calendario') return

    let active = true
    void api.listResource(activeSection)
      .then((rows) => {
        if (active) {
          setResourceRows(rows)
          setError('')
        }
      })
      .catch((loadError: unknown) => {
        if (active) reportError('Não foi possível carregar os dados.', loadError)
      })
      .finally(() => {
        if (active) setResourceLoading(false)
      })

    return () => {
      active = false
    }
  }, [activeSection])

  useEffect(() => {
    if (!activeReserva) {
      setEquipamentosEspaco([])
      setEquipamentosLoading(false)
      setEquipamentosError('')
      return
    }

    let active = true
    setEquipamentosLoading(true)
    setEquipamentosEspaco([])
    setEquipamentosError('')

    void api.listEquipamentosPorEspaco(activeReserva.id_espaco)
      .then((equipamentos) => {
        if (active) setEquipamentosEspaco(equipamentos)
      })
      .catch((loadError: unknown) => {
        if (active) {
          console.error('Não foi possível carregar os equipamentos do espaço.', loadError)
          setEquipamentosError('Não foi possível carregar os equipamentos do espaço.')
        }
      })
      .finally(() => {
        if (active) setEquipamentosLoading(false)
      })

    return () => {
      active = false
    }
  }, [activeReserva])

  const filteredReservas = reservas

  const reservasPorData = useMemo(() => {
    return filteredReservas.reduce<Record<string, Reserva[]>>((grouped, reserva) => {
      grouped[reserva.data_reserva] ??= []
      grouped[reserva.data_reserva].push(reserva)
      return grouped
    }, {})
  }, [filteredReservas])

  const cells = monthCells(visibleMonth.getFullYear(), visibleMonth.getMonth())
  const today = new Date()
  const todayKey = dataKey(today.getFullYear(), today.getMonth(), today.getDate())
  const monthTitle = `${MESES[visibleMonth.getMonth()]} ${visibleMonth.getFullYear()}`

  function moveMonth(amount: number) {
    setVisibleMonth((current) => new Date(current.getFullYear(), current.getMonth() + amount, 1))
  }

  function startCreate(date = selectedDate || todayKey) {
    setSelectedDate(date)
    setActiveReserva(null)
    setError('')
    setShowForm(true)
  }

  async function createReserva(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const tipoReserva = String(form.get('tipo_reserva') ?? '')
    const disciplinaValue = String(form.get('id_disciplina') || '')
    const numberField = (name: string) => {
      const value = String(form.get(name) || '')
      return value ? Number(value) : null
    }

    setSaving(true)
    setError('')
    try {
      await api.createReserva({
        data_reserva: String(form.get('data_reserva')),
        tipo_reserva: tipoReserva,
        finalidade: String(form.get('finalidade') || '') || null,
        status: String(form.get('status') ?? ''),
        id_usuario: numberField('id_usuario'),
        id_espaco: numberField('id_espaco'),
        id_horario: numberField('id_horario'),
        id_disciplina: tipoReserva === 'Disciplina' && disciplinaValue
          ? Number(disciplinaValue)
          : null,
      })
      setShowForm(false)
      await loadData()
    } catch (saveError) {
      reportError('Não foi possível criar a reserva.', saveError)
    } finally {
      setSaving(false)
    }
  }

  async function cancelReserva() {
    if (!activeReserva) return
    setSaving(true)
    setError('')
    try {
      await api.updateReserva(activeReserva.id_reserva, { status: 'Cancelada' })
      setActiveReserva(null)
      await loadData()
    } catch (cancelError) {
      reportError('Não foi possível cancelar a reserva.', cancelError)
    } finally {
      setSaving(false)
    }
  }

  function eventTitle(reserva: Reserva) {
    if (reserva.tipo_reserva === 'Disciplina') {
      return disciplinas.find((item) => item.id_disciplina === reserva.id_disciplina)?.nome
        || 'Reserva de disciplina'
    }
    return reserva.finalidade || 'Reserva pontual'
  }

  function eventSubtitle(reserva: Reserva) {
    const space = espacos.find((item) => item.id_espaco === reserva.id_espaco)?.nome
    const schedule = horarios.find((item) => item.id_horario === reserva.id_horario)
    return [space, schedule ? `${schedule.hora_inicio.slice(0, 5)}–${schedule.hora_fim.slice(0, 5)}` : '']
      .filter(Boolean)
      .join(' · ')
  }

  const activeSpace = activeReserva
    ? espacos.find((item) => item.id_espaco === activeReserva.id_espaco)?.nome
    : ''
  const activeSchedule = activeReserva
    ? horarios.find((item) => item.id_horario === activeReserva.id_horario)
    : undefined
  const activeUser = activeReserva
    ? usuarios.find((item) => item.id_usuario === activeReserva.id_usuario)?.nome
    : ''
  const currentResource = activeSection === 'calendario'
    ? null
    : RESOURCE_DEFINITIONS[activeSection]

  return (
    <div className="app-shell">
      <header className="topbar">
        <nav className="main-nav" aria-label="Navegação principal">
          {SECTIONS.map((section) => (
            <button
              aria-current={activeSection === section.id ? 'page' : undefined}
              className={`nav-item ${activeSection === section.id ? 'nav-item-active' : ''}`}
              key={section.id}
              onClick={() => navigate(section.id)}
              type="button"
            >
              {section.label}
            </button>
          ))}
        </nav>
      </header>
      <main className="page-content">
        {activeSection === 'calendario' ? (
        <section className="calendar-card" aria-label="Calendário de reservas">
          <div className="calendar-tools">
            <div className="month-controls">
              <button className="today-button" onClick={() => setVisibleMonth(new Date(today.getFullYear(), today.getMonth(), 1))} type="button">
                Hoje
              </button>
              <button className="month-arrow" onClick={() => moveMonth(-1)} type="button" aria-label="Mês anterior">‹</button>
              <h2>{monthTitle}</h2>
              <button className="month-arrow" onClick={() => moveMonth(1)} type="button" aria-label="Próximo mês">›</button>
            </div>
            <button
              aria-label="Nova reserva"
              className="icon-button"
              onClick={() => startCreate()}
              title="Nova reserva"
              type="button"
            >
              +
            </button>
          </div>

          {error && (
            <div className="error-banner" role="alert">
              <span>{error}</span>
              <button type="button" onClick={() => {
                setLoading(true)
                void loadData()
              }}>Tentar novamente</button>
            </div>
          )}
          {loading && reservas.length === 0 ? (
            <div className="calendar-loading" role="status">Carregando calendário...</div>
          ) : (
            <div className="calendar-grid">
              {DIAS_SEMANA.map((day) => (
                <div className="weekday" key={day}>{day}</div>
              ))}
              {cells.map((day, index) => {
                if (day === null) {
                  return <div className="calendar-cell calendar-cell-empty" key={`empty-${index}`} />
                }

                const date = dataKey(visibleMonth.getFullYear(), visibleMonth.getMonth(), day)
                const dayEvents = reservasPorData[date] || []
                return (
                  <div
                    className={`calendar-cell ${date === selectedDate ? 'calendar-cell-selected' : ''}`}
                    key={date}
                    onClick={() => setSelectedDate(date)}
                  >
                    <button
                      className={`day-number ${date === todayKey ? 'day-number-today' : ''}`}
                      onClick={() => setSelectedDate(date)}
                      type="button"
                      aria-label={`Selecionar ${day} de ${MESES[visibleMonth.getMonth()]}`}
                    >
                      {day}
                    </button>
                    <div className="day-events">
                      {dayEvents.map((reserva) => (
                        <button
                          className={`calendar-event ${reserva.status === 'Cancelada' ? 'calendar-event-cancelled' : ''}`}
                          key={reserva.id_reserva}
                          onClick={(event) => {
                            event.stopPropagation()
                            setActiveReserva(reserva)
                          }}
                          type="button"
                          title={`${eventTitle(reserva)} — ${eventSubtitle(reserva)}`}
                        >
                          <span className="event-dot" />
                          <span className="event-copy">
                            <span className="event-title">{eventTitle(reserva)}</span>
                            <span className="event-time">{eventSubtitle(reserva)}</span>
                          </span>
                        </button>
                      ))}
                    </div>
                    <button className="add-day-event" onClick={() => startCreate(date)} type="button" aria-label={`Nova reserva em ${day} de ${MESES[visibleMonth.getMonth()]}`}>
                      +
                    </button>
                  </div>
                )
              })}
            </div>
          )}

          <div className="calendar-footer">
            <span><span className="legend-dot" /> Reserva ativa</span>
            <span className="reservation-count">
              {filteredReservas.filter((reserva) => reserva.status !== 'Cancelada').length} reservas ativas
            </span>
          </div>
        </section>
        ) : currentResource && (
          <section className="calendar-card" aria-label={currentResource.title}>
            <div className="calendar-heading">
              <div>
                <h1>{currentResource.title}</h1>
              </div>
              <button
                aria-label="Novo registro"
                className="icon-button"
                onClick={() => openResourceForm()}
                title="Novo registro"
                type="button"
              >
                +
              </button>
            </div>

            {error && (
              <div className="error-banner" role="alert">
                <span>{error}</span>
                <button type="button" onClick={() => void refreshResource()}>Tentar novamente</button>
              </div>
            )}

            {resourceLoading ? (
              <div className="calendar-loading" role="status">Carregando...</div>
            ) : (
              <div className="resource-table-wrap">
                <table className="resource-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      {currentResource.fields.map((field) => <th key={field.name}>{field.label}</th>)}
                      <th>Ações</th>
                    </tr>
                  </thead>
                  <tbody>
                    {resourceRows.map((row) => (
                      <tr key={String(row[currentResource.idField])}>
                        <td>{String(row[currentResource.idField] ?? '')}</td>
                        {currentResource.fields.map((field) => (
                          <td key={field.name}>{String(row[field.name] ?? '')}</td>
                        ))}
                        <td className="resource-actions">
                          <button className="table-action" onClick={() => openResourceForm(row)} type="button">
                            Editar
                          </button>
                          <button className="table-action" disabled={saving} onClick={() => void deleteResource(row)} type="button">
                            Excluir
                          </button>
                        </td>
                      </tr>
                    ))}
                    {resourceRows.length === 0 && (
                      <tr>
                        <td className="resource-empty" colSpan={currentResource.fields.length + 2}>
                          Nenhum registro.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )}
      </main>

      {resourceFormOpen && activeSection !== 'calendario' && (
        <div className="modal-backdrop" onMouseDown={(event) => {
          if (event.target === event.currentTarget && !saving) setResourceFormOpen(false)
        }}>
          <section className="modal-card" aria-labelledby="resource-modal-title" role="dialog" aria-modal="true">
            <div className="modal-heading">
              <div>
                <p className="eyebrow">{resourceEditing ? 'EDITAR REGISTRO' : 'NOVO REGISTRO'}</p>
                <h2 id="resource-modal-title">
                  {resourceEditing ? `Editar ${currentResource?.singular}` : `Novo ${currentResource?.singular}`}
                </h2>
              </div>
              <button className="close-button" onClick={() => setResourceFormOpen(false)} type="button" aria-label="Fechar">×</button>
            </div>
            <form className="reservation-form" onSubmit={saveResource}>
              {currentResource?.fields.map((field) => (
                <label key={field.name}>
                  {field.label}
                  {field.type === 'select' ? (
                    <select
                      defaultValue={String(resourceEditing?.[field.name] ?? field.defaultValue ?? '')}
                      name={field.name}
                    >
                      <option hidden value=""></option>
                      {field.options.map((option) => <option key={option} value={option}>{option}</option>)}
                    </select>
                  ) : (
                    <input
                      defaultValue={resourceEditing?.[field.name] ?? ''}
                      name={field.name}
                      step={field.type === 'number' ? 'any' : undefined}
                      type={field.type}
                    />
                  )}
                </label>
              ))}
              {error && <p className="form-note">{error}</p>}
              <div className="modal-actions form-field-wide">
                <button className="secondary-button" onClick={() => setResourceFormOpen(false)} type="button">Voltar</button>
                <button className="primary-button" disabled={saving} type="submit">
                  {saving ? 'Salvando...' : 'Salvar'}
                </button>
              </div>
            </form>
          </section>
        </div>
      )}

      {(showForm || activeReserva) && (
        <div className="modal-backdrop" onMouseDown={(event) => {
          if (event.target === event.currentTarget && !saving) {
            setShowForm(false)
            setActiveReserva(null)
          }
        }}>
          {showForm ? (
            <section className="modal-card" aria-labelledby="modal-title" role="dialog" aria-modal="true">
              <div className="modal-heading">
                <div>
                  <p className="eyebrow">NOVA SOLICITAÇÃO</p>
                  <h2 id="modal-title">Criar reserva</h2>
                </div>
                <button className="close-button" onClick={() => setShowForm(false)} type="button" aria-label="Fechar">×</button>
              </div>
              <form className="reservation-form" onSubmit={createReserva}>
                <label>
                  Data
                  <input defaultValue={selectedDate} name="data_reserva" type="date" />
                </label>
                <label>
                  Tipo de reserva
                  <select defaultValue="" name="tipo_reserva">
                    <option hidden value=""></option>
                    <option value="Disciplina">Disciplina</option>
                    <option value="Pontual">Pontual</option>
                  </select>
                </label>
                <label>
                  ID do responsável
                  <input name="id_usuario" step="any" type="number" />
                </label>
                <label>
                  ID do espaço
                  <input name="id_espaco" step="any" type="number" />
                </label>
                <label>
                  ID do horário
                  <input name="id_horario" step="any" type="number" />
                </label>
                <label>
                  ID da disciplina
                  <input name="id_disciplina" step="any" type="number" />
                </label>
                <label>
                  Status
                  <select defaultValue="Confirmada" name="status">
                    <option value="Pendente">Pendente</option>
                    <option value="Confirmada">Confirmada</option>
                    <option value="Cancelada">Cancelada</option>
                  </select>
                </label>
                <label className="form-field-wide">
                  Finalidade
                  <textarea name="finalidade" rows={3} />
                </label>
                {error && <p className="form-note" role="alert">{error}</p>}
                <div className="modal-actions form-field-wide">
                  <button className="secondary-button" onClick={() => setShowForm(false)} type="button">Voltar</button>
                  <button className="primary-button" disabled={saving} type="submit">
                    {saving ? 'Salvando...' : 'Salvar reserva'}
                  </button>
                </div>
              </form>
            </section>
          ) : activeReserva && (
            <section className="modal-card detail-card" aria-labelledby="detail-title" role="dialog" aria-modal="true">
              <div className="modal-heading">
                <div>
                  <p className="eyebrow">DETALHES DA RESERVA</p>
                  <h2 id="detail-title">{eventTitle(activeReserva)}</h2>
                </div>
                <button className="close-button" onClick={() => setActiveReserva(null)} type="button" aria-label="Fechar">×</button>
              </div>
              <dl className="reservation-details">
                <div><dt>Data</dt><dd>{new Date(`${activeReserva.data_reserva}T12:00:00`).toLocaleDateString('pt-BR')}</dd></div>
                <div><dt>Espaço</dt><dd>{activeSpace || '—'}</dd></div>
                <div><dt>Horário</dt><dd>{activeSchedule ? `${activeSchedule.hora_inicio.slice(0, 5)}–${activeSchedule.hora_fim.slice(0, 5)}` : '—'}</dd></div>
                <div><dt>Responsável</dt><dd>{activeUser || '—'}</dd></div>
                <div><dt>Tipo</dt><dd>{activeReserva.tipo_reserva}</dd></div>
                <div><dt>Status</dt><dd>{activeReserva.status}</dd></div>
                {activeReserva.finalidade && <div><dt>Finalidade</dt><dd>{activeReserva.finalidade}</dd></div>}
                <div className="equipment-detail">
                  <dt>Equipamentos disponíveis</dt>
                  <dd>
                    {equipamentosLoading ? (
                      'Carregando...'
                    ) : equipamentosEspaco.length > 0 ? (
                      <ul className="equipment-list">
                        {equipamentosEspaco.map((equipamento) => (
                          <li key={equipamento.id_equipamento}>
                            <span>{equipamento.nome}</span>
                            <strong>{equipamento.quantidade}</strong>
                          </li>
                        ))}
                      </ul>
                    ) : (
                      'Nenhum equipamento cadastrado'
                    )}
                    {equipamentosError && (
                      <span className="equipment-error">{equipamentosError}</span>
                    )}
                  </dd>
                </div>
              </dl>
              {error && <p className="form-note" role="alert">{error}</p>}
              <div className="modal-actions">
                <button className="secondary-button" onClick={() => setActiveReserva(null)} type="button">Fechar</button>
                {activeReserva.status !== 'Cancelada' && (
                  <button className="secondary-button" disabled={saving} onClick={() => void cancelReserva()} type="button">
                    {saving ? 'Atualizando...' : 'Cancelar reserva'}
                  </button>
                )}
              </div>
            </section>
          )}
        </div>
      )}
    </div>
  )
}

export default App
