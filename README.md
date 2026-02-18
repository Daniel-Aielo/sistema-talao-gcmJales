# Sistema de Talao - GCM Jales

Sistema web para digitalizar a abertura de taloes da Guarda Civil Municipal de Jales.

## Tecnologias

- **Backend:** Java 21 + Spring Boot 4.0.2
- **Frontend:** Thymeleaf + HTMX
- **Banco de Dados:** PostgreSQL
- **Seguranca:** Spring Security

## Funcionalidades

- Login com perfis (ADMIN / OPERADOR)
- Abertura e fechamento de taloes
- Dashboard com estatisticas
- Cadastro de naturezas, viaturas e GCMs
- Gerenciamento de usuarios

## Requisitos

- Java 21
- PostgreSQL 15+
- Maven 3.9+


## Estrutura do Projeto

```
src/main/java/com/demo/MVPGCM/
├── config/         # Configuracoes (Security, DataInitializer)
├── model/          # Entidades JPA
├── repository/     # Repositorios
├── service/        # Logica de negocio
└── controller/     # Controllers MVC

src/main/resources/
├── templates/      # Templates Thymeleaf
└── static/css/     # Arquivos CSS
```

## Licenca

Este projeto e de uso interno da GCM de Jales.
