export interface Reserva {
  id_reserva: number
  data_reserva: string
  tipo_reserva: string
  finalidade: string | null
  status: string
  id_usuario: number
  id_espaco: number
  id_horario: number
  id_disciplina: number | null
}

export interface Espaco {
  id_espaco: number
  nome: string
  tipo_espaco: string
  capacidade: number
  bloco: string
}

export interface Horario {
  id_horario: number
  turno: string
  hora_inicio: string
  hora_fim: string
}

export interface Usuario {
  id_usuario: number
  nome: string
}

export interface Disciplina {
  id_disciplina: number
  codigo: string
  nome: string
}

export interface Equipamento {
  id_equipamento: number
  nome: string
  quantidade: number
  id_espaco: number
}

export interface ReservaInput {
  data_reserva: string
  tipo_reserva: string
  finalidade: string | null
  status: string
  id_usuario: number | null
  id_espaco: number | null
  id_horario: number | null
  id_disciplina: number | null
}

export type ResourceKey = 'usuario' | 'espaco' | 'equipamento' | 'horario' | 'disciplina' | 'reserva'
export type ResourceRow = Record<string, string | number | null>
export type ResourceField =
  | {
    name: string
    label: string
    type: 'select'
    options: string[]
    defaultValue?: string
  }
  | {
    name: string
    label: string
    type: 'text' | 'number' | 'date' | 'time'
  }

export const RESOURCE_DEFINITIONS: Record<ResourceKey, {
  title: string
  singular: string
  idField: string
  fields: ResourceField[]
}> = {
  usuario: {
    title: 'Usuários',
    singular: 'usuário',
    idField: 'id_usuario',
    fields: [
      { name: 'nome', label: 'Nome', type: 'text' },
      { name: 'email', label: 'E-mail', type: 'text' },
      { name: 'matricula_siape', label: 'Matrícula SIAPE', type: 'text' },
      {
        name: 'tipo_usuario',
        label: 'Tipo de usuário',
        type: 'select',
        options: ['Professor', 'Aluno', 'Tecnico'],
      },
    ],
  },
  espaco: {
    title: 'Espaços',
    singular: 'espaço',
    idField: 'id_espaco',
    fields: [
      { name: 'nome', label: 'Nome', type: 'text' },
      {
        name: 'tipo_espaco',
        label: 'Tipo de espaço',
        type: 'select',
        options: ['Sala de Aula', 'Laboratorio', 'Auditorio'],
      },
      { name: 'capacidade', label: 'Capacidade', type: 'number' },
      { name: 'bloco', label: 'Bloco', type: 'text' },
    ],
  },
  equipamento: {
    title: 'Equipamentos',
    singular: 'equipamento',
    idField: 'id_equipamento',
    fields: [
      { name: 'nome', label: 'Nome', type: 'text' },
      { name: 'quantidade', label: 'Quantidade', type: 'number' },
      { name: 'id_espaco', label: 'ID do espaço', type: 'number' },
    ],
  },
  horario: {
    title: 'Horários',
    singular: 'horário',
    idField: 'id_horario',
    fields: [
      { name: 'turno', label: 'Turno', type: 'select', options: ['Manha', 'Tarde', 'Noite'] },
      { name: 'hora_inicio', label: 'Início', type: 'time' },
      { name: 'hora_fim', label: 'Fim', type: 'time' },
    ],
  },
  disciplina: {
    title: 'Disciplinas',
    singular: 'disciplina',
    idField: 'id_disciplina',
    fields: [
      { name: 'codigo', label: 'Código', type: 'text' },
      { name: 'nome', label: 'Nome', type: 'text' },
      { name: 'semestre', label: 'Semestre', type: 'text' },
    ],
  },
  reserva: {
    title: 'Reservas',
    singular: 'reserva',
    idField: 'id_reserva',
    fields: [
      { name: 'data_reserva', label: 'Data', type: 'date' },
      {
        name: 'tipo_reserva',
        label: 'Tipo de reserva',
        type: 'select',
        options: ['Disciplina', 'Pontual'],
      },
      { name: 'finalidade', label: 'Finalidade', type: 'text' },
      {
        name: 'status',
        label: 'Status',
        type: 'select',
        options: ['Pendente', 'Confirmada', 'Cancelada'],
        defaultValue: 'Confirmada',
      },
      { name: 'id_usuario', label: 'ID do responsável', type: 'number' },
      { name: 'id_espaco', label: 'ID do espaço', type: 'number' },
      { name: 'id_horario', label: 'ID do horário', type: 'number' },
      { name: 'id_disciplina', label: 'ID da disciplina', type: 'number' },
    ],
  },
}

const resourcePaths: Record<ResourceKey, string> = {
  usuario: '/usuario',
  espaco: '/espaco',
  equipamento: '/equipamento',
  horario: '/horario',
  disciplina: '/disciplina',
  reserva: '/reserva',
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`/api${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...init?.headers,
    },
  })

  if (!response.ok) {
    const detail = await response.text()
    throw new Error(detail || `Erro ${response.status} ao acessar a API`)
  }

  return response.json() as Promise<T>
}

export const api = {
  listReservas: () => request<Reserva[]>('/reserva'),
  listEspacos: () => request<Espaco[]>('/espaco'),
  listEquipamentosPorEspaco: (idEspaco: number) =>
    request<Equipamento[]>(`/equipamento/espaco/${idEspaco}`),
  listHorarios: () => request<Horario[]>('/horario'),
  listUsuarios: () => request<Usuario[]>('/usuario'),
  listDisciplinas: () => request<Disciplina[]>('/disciplina'),
  createReserva: (reserva: ReservaInput) =>
    request<Reserva>('/reserva', {
      method: 'POST',
      body: JSON.stringify(reserva),
    }),
  updateReserva: (id: number, patch: Partial<Reserva>) =>
    request<Reserva>(`/reserva/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(patch),
    }),
  listResource: (resource: ResourceKey) =>
    request<ResourceRow[]>(resourcePaths[resource]),
  createResource: (resource: ResourceKey, data: Record<string, unknown>) =>
    request<ResourceRow>(resourcePaths[resource], {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  updateResource: (resource: ResourceKey, id: number, data: Record<string, unknown>) =>
    request<ResourceRow>(`${resourcePaths[resource]}/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(data),
    }),
  deleteResource: (resource: ResourceKey, id: number) =>
    request<ResourceRow>(`${resourcePaths[resource]}/${id}`, {
      method: 'DELETE',
    }),
}
