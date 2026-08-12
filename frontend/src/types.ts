export type Papel = 'ORGANIZER' | 'CUSTOMER' | 'GATE';

export interface DadosDoUsuarioLogado {
  id: string;
  nome: string;
  email: string;
  papel: Papel;
}

export interface RespostaDeLogin {
  token: string;
  user: DadosDoUsuarioLogado;
}

export interface RespostaDeEvento {
  id: string;
  titulo: string;
  descricao: string | null;
  imagemUrl: string | null;
  local: string;
  dataHora: string;
  capacidade: number;
  ingressosDisponiveis: number;
  precoIngresso: number;
  status: 'DRAFT' | 'PUBLISHED' | 'CANCELLED' | 'FINISHED' | string;
  organizadorId: string;
}

export interface FilmeResumido {
  id: string;
  titulo: string;
  sinopse: string;
  imagemUrl: string;
  dataLancamento: string;
}

export interface RespostaDeReserva {
  id: string;
  eventoId: string;
  tituloEvento: string;
  quantidade: number;
  valorTotal: number;
  status: 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'EXPIRED' | string;
  expiraEm: string;
}

export interface RespostaDeIngresso {
  id: string;
  eventoId: string;
  tituloEvento: string;
  dataHoraEvento: string;
  localEvento: string;
  codigoSeguro: string;
  status: 'ACTIVE' | 'VALID' | 'USED' | 'CANCELLED' | string;
  usadoEm: string | null;
  urlCompartilhamento: string | null;
}

export interface RespostaDeIngressoCompartilhado {
  tituloEvento: string;
  dataHoraEvento: string;
  localEvento: string;
  codigoSeguro: string;
  status: string;
}

export type ResultadoDaValidacao = 'VALIDO' | 'INVALIDO' | 'JA_UTILIZADO' | 'EVENTO_ERRADO';

export interface RespostaDeValidacao {
  resultado: ResultadoDaValidacao;
  mensagem: string;
  tituloEvento: string | null;
}
