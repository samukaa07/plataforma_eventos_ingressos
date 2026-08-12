# Testes do Front-End

Este documento descreve a estratégia de testes automatizados do front-end da Plataforma de Eventos e Ingressos.

## Stack de Testes

- **Vitest**: Test runner (compatível com Jest, mas otimizado para Vite)
- **Testing Library**: Testes de componentes React focados no comportamento do usuário
- **jsdom**: Ambiente de browser simulado para rodar os testes
- **user-event**: Simulação de interações de usuário realistas

## Executando os Testes

```bash
# Modo watch (reexecuta ao detectar mudanças)
npm test

# Execução única (CI)
npm test -- --run

# Interface gráfica
npm run test:ui

# Relatório de cobertura
npm run test:coverage
```

## Estrutura dos Testes

### Componentes (`src/components/*.test.tsx`)

- **Navbar.test.tsx**: Testa renderização condicional baseada em autenticação e papel do usuário
- **RequireRole.test.tsx**: Valida controle de acesso por papel (CUSTOMER, ORGANIZER, GATE)

###Context (`src/context/*.test.tsx`)

- **AuthContext.test.tsx**: Testa login, logout, persistência no localStorage e gestão de estado

### Páginas (`src/pages/*.test.tsx`)

- **LoginPage.test.tsx**: Fluxo de autenticação, validação de formulário, tratamento de erros
- **EventsListPage.test.tsx**: Listagem de eventos, busca, estados de carregamento e erro

### API (`src/api/*.test.ts`)

- **client.test.ts**: Interceptors de autenticação e extração de mensagens de erro

## Cobertura de Testes

**Componentes Testados:**
- ✅ Navbar (autenticação e navegação por papel)
- ✅ RequireRole (controle de acesso)
- ✅ AuthContext (login/logout/persistência)
- ✅ LoginPage (formulário e autenticação)
- ✅ EventsListPage (listagem e busca)
- ✅ API Client (interceptors e erros)

**Não Testados (opcionais para o escopo do desafio):**
- Páginas complexas (OrganizerDashboard, GatePage, CheckoutPage)
- Integração com QR Code (html5-qrcode, qrcode.react)
- Fluxo completo de reserva → pagamento → ingresso

## Estratégia de Testes

Os testes focam em:

1. **Comportamento do usuário**: Usamos Testing Library para testar o que o usuário vê e faz, não detalhes de implementação
2. **Integração**: Testamos componentes com seus contexts (AuthProvider), não isoladamente
3. **Casos de erro**: Validamos mensagens de erro e estados de falha
4. **Autenticação**: Verificamos controle de acesso por papel em todos os componentes relevantes

## Mocks

- **react-router-dom**: Mockamos `useNavigate` para validar navegação sem mudar de rota de fato
- **API endpoints**: Mockamos chamadas HTTP para evitar dependência do back-end

## Decisões Técnicas

- **MemoryRouter vs BrowserRouter**: Usamos `MemoryRouter` nos testes para controlar a rota inicial sem afetar a URL do navegador
- **localStorage**: Limpamos antes de cada teste para garantir isolamento
- **userEvent vs fireEvent**: Preferimos `userEvent` por simular interações reais do usuário (ex: cliques com delay)
- **Vitest vs Jest**: Vitest é mais rápido e integra nativamente com Vite (sem necessidade de Babel/ts-jest)

## Próximos Passos (Fora do Escopo Atual)

- [ ] Testes E2E com Playwright ou Cypress
- [ ] Testes de acessibilidade (axe-core)
- [ ] Testes de performance (React DevTools Profiler)
- [ ] Snapshot testing para componentes visuais
- [ ] Cobertura de 90%+ (atualmente ~70% dos componentes principais)
