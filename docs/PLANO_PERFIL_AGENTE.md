# Plano: Ajustar Sistema para Perfil AGENTE

## Resumo do Problema

O sistema atual bloqueia `/efetivo/**` para AGENTE via SecurityConfig, mas agentes precisam de acesso limitado a:
- Sua própria escala (quando trabalham)
- Suas trocas de plantão (solicitar e responder)
- Seu banco de horas (ver saldo)

## Definições

- **Trocas**: Agente pode SOLICITAR e RESPONDER trocas
- **Escala**: Apenas seus dias (lista simples, não calendário completo)
- **Frota**: Apenas Checklists e Abastecimentos

## Solução Proposta

Criar rotas específicas "Meu/Minha" para agentes com acesso apenas aos seus próprios dados.

---

## Fase 1: Backend - Novas Rotas para Agentes

### 1.1 Modificar SecurityConfig.java
Adicionar permissões para rotas específicas de agentes:
```java
// ANTES de bloquear /efetivo/**
.requestMatchers("/efetivo/minha-escala/**").authenticated()
.requestMatchers("/efetivo/minhas-trocas/**").authenticated()
.requestMatchers("/efetivo/meu-banco-horas").authenticated()
```

### 1.2 Criar Endpoints em EscalaController
- `GET /efetivo/minha-escala` - Lista escala do mês atual do agente logado
- `GET /efetivo/minha-escala/{id}` - Ver detalhes (apenas se está na escala)

### 1.3 Criar Endpoints em TrocaPlantaoController
- `GET /efetivo/minhas-trocas` - Lista trocas onde é solicitante OU substituto
- `GET /efetivo/minhas-trocas/nova` - Formulário para solicitar troca
- `POST /efetivo/minhas-trocas/solicitar` - Criar solicitação de troca
- `POST /efetivo/minhas-trocas/{id}/aceitar` - Aceitar troca (se é substituto)
- `POST /efetivo/minhas-trocas/{id}/recusar` - Recusar troca (se é substituto)

### 1.4 Criar Endpoint em BancoHorasController
- `GET /efetivo/meu-banco-horas` - Ver apenas seu próprio saldo

---

## Fase 2: Frontend - Templates para Agentes

### 2.1 Criar Templates Simplificados
- `efetivo/minha-escala/lista.html` - Lista simples dos dias de serviço
- `efetivo/minhas-trocas/lista.html` - Lista de trocas pendentes/histórico
- `efetivo/minhas-trocas/form.html` - Formulário para solicitar troca
- `efetivo/meu-banco-horas/index.html` - Saldo resumido

---

## Fase 3: Ajustar Sidebar/Menu

### 3.1 Novo Menu "Meu Serviço" para AGENTE
```html
<!-- Menu exclusivo para AGENTE -->
<li class="has-submenu" sec:authorize="hasRole('AGENTE')">
    <a class="submenu-toggle">
        <i class="fas fa-user-clock"></i>
        <span>Meu Serviço</span>
    </a>
    <ul class="submenu">
        <li>
            <a th:href="@{/efetivo/minha-escala}">
                <i class="fas fa-calendar-alt"></i>
                <span>Minha Escala</span>
            </a>
        </li>
        <li>
            <a th:href="@{/efetivo/minhas-trocas}">
                <i class="fas fa-exchange-alt"></i>
                <span>Minhas Trocas</span>
            </a>
        </li>
        <li>
            <a th:href="@{/efetivo/meu-banco-horas}">
                <i class="fas fa-balance-scale-right"></i>
                <span>Meu Banco de Horas</span>
            </a>
        </li>
    </ul>
</li>
```

### 3.2 Esconder Menus de Gestão para AGENTE
- Gestão Operacional: `sec:authorize="!hasRole('AGENTE')"`
- Mapa de Calor, Templates: esconder
- Viaturas, Equipamentos, Manutenções: esconder

---

## Fase 4: Ajustar Páginas Existentes

### 4.1 Talões
- [x] Esconder KPIs para AGENTE
- [x] Esconder botões de exportação para AGENTE
- [ ] Verificar outros elementos

### 4.2 Outras Páginas
- Verificar se há elementos a esconder em páginas acessíveis

---

## Arquivos a Modificar

### Backend
| Arquivo | Ação |
|---------|------|
| `config/SecurityConfig.java` | Adicionar permissões para rotas /minha-*, /minhas-*, /meu-* |
| `controller/EscalaController.java` | Adicionar endpoints minha-escala |
| `controller/TrocaPlantaoController.java` | Adicionar endpoints minhas-trocas |
| `controller/BancoHorasController.java` | Adicionar endpoint meu-banco-horas |

### Frontend
| Arquivo | Ação |
|---------|------|
| `templates/fragments/layout.html` | Ajustar sidebar com novo menu |
| `templates/efetivo/minha-escala/lista.html` | Criar (novo) |
| `templates/efetivo/minhas-trocas/lista.html` | Criar (novo) |
| `templates/efetivo/minhas-trocas/form.html` | Criar (novo) |
| `templates/efetivo/meu-banco-horas/index.html` | Criar (novo) |

---

## Resumo Visual do Menu por Perfil

| Menu Item | AGENTE | INSPETOR+ | ADMIN |
|-----------|:------:|:---------:|:-----:|
| **Operacional** | | | |
| └ Talões | ✅ (seus) | ✅ | ✅ |
| └ Clima | ✅ | ✅ | ✅ |
| └ Mapa de Calor | ❌ | ✅ | ✅ |
| └ Templates | ❌ | ✅ | ✅ |
| **Frota** | | | |
| └ Checklists | ✅ | ✅ | ✅ |
| └ Abastecimentos | ✅ | ✅ | ✅ |
| └ Viaturas | ❌ | ✅ | ✅ |
| └ Equipamentos | ❌ | ✅ | ✅ |
| └ Manutenções | ❌ | ✅ | ✅ |
| **Meu Serviço** | | | |
| └ Minha Escala | ✅ | ❌ | ❌ |
| └ Minhas Trocas | ✅ | ❌ | ❌ |
| └ Meu Banco Horas | ✅ | ❌ | ❌ |
| **Gestão Operacional** | ❌ | ✅ | ✅ |
| **Efetivo** | ❌ | ✅ | ✅ |
| **Corregedoria** | ❌ | ❌ | ✅ |

---

## Ordem de Implementação

### Etapa 1: Ajustar Sidebar (rápido)
1. Esconder itens para AGENTE no layout.html
2. Adicionar novo menu "Meu Serviço" visível só para AGENTE

### Etapa 2: Backend - Rotas do Agente
1. Modificar SecurityConfig.java
2. Criar endpoints em EscalaController (minha-escala)
3. Criar endpoints em TrocaPlantaoController (minhas-trocas)
4. Criar endpoint em BancoHorasController (meu-banco-horas)

### Etapa 3: Frontend - Templates
1. Criar template minha-escala (lista simples de dias)
2. Criar template minhas-trocas (solicitar + listar)
3. Criar template meu-banco-horas (saldo resumido)

---

## Notas de Segurança

- Todas as rotas `/minha-*`, `/minhas-*`, `/meu-*` devem validar que o usuário logado está acessando apenas seus próprios dados
- Usar `@AuthenticationPrincipal` para obter o GCM vinculado ao usuário
- Verificar se o GCM existe e está ativo antes de permitir acesso