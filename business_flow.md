# POS System — Business Workflow / Flow

Mermaid diagrams of the POS system's business and request flows. View them on GitHub or with a Mermaid renderer.

## 1. High-level business workflow (restaurant flow)

```mermaid
flowchart TD
    Start([Customer arrives at restaurant]) --> Decide{Customer dining in?}

    Decide -- "Yes" --> Assign[Assign a dining table<br/>via /api/table]
    Assign --> Occupy[Table status becomes OCCUPIED]

    Decide -- "No (take-away)" --> NoTable[Order with no table<br/>table_id omitted]

    Occupy --> TakeOrder[Cashier takes the order]
    NoTable --> TakeOrder

    TakeOrder --> SelectItems[Cashier picks products + qty + discount%]
    SelectItems --> PayInfo[Choose payment method (cash/card)]

    PayInfo --> Calc{Server-side calculation}
    Calc --> LineTotal[lineTotal = unitPrice x qty x (1 - discount%)<br/>HALF_UP scale 2]
    LineTotal --> Subtotal[Subtotal = sum of all lineTotals]

    Subtotal --> Save[OrderMapper.toEntity: resolve table + each product]
    Save --> Persist[Save Order + OrderDetails to DB<br/>via OrderRepository, cascade ALL]

    Persist --> Response[Return OrderResponseDTO<br/>with cashier name via JdbcTemplate]

    Response --> Done{Payment settled?}
    Done -- Yes --> Finish[Order complete - order history retained]
    Finish --> FreeTable{Was a table used?}
    FreeTable -- Yes --> Avail[Set table status back to AVAILABLE]
    FreeTable -- No --> End
    Avail --> End([End])

    Done -- No --> PayInfo
```

## 2. User registration & login flow (JWT auth)

```mermaid
sequenceDiagram
    autonumber
    participant C as Client (frontend)
    participant AC as AuthController
    participant US as UserService
    participant UR as UserRepository
    participant JS as JwtService
    participant DB as tb_users

    Note over C,DB: REGISTER — POST /api/auth/register (public)
    C->>AC: {email, password, confirmPassword}
    AC->>US: register(dto)
    US->>US: password == confirmPassword?
    US-->>C: Error "Password and Confirm Password do not match" if no
    US->>UR: existsByEmail(email)?
    US-->>C: Error "Email is already registered" if yes
    US->>US: userMapper.toEntity(dto)
    US->>US: passwordEncoder.encode(password) — BCrypt hash
    US->>UR: save(user)
    UR->>DB: INSERT tb_users
    US->>JS: generateToken(savedUser)
    JS-->>US: signed JWT (subject=email, claims: id, roles)
    US-->>C: {message, token, tokenType, id, email}

    Note over C,DB: LOGIN — POST /api/auth/login (public)
    C->>AC: {email, password}
    AC->>US: login(dto)
    US->>UR: findByEmail(email)
    alt User not found
        US-->>C: Error "Email or Password is incorrect" (no enumeration)
    else User found
        US->>US: passwordEncoder.matches(password, hash)
        alt Wrong password
            US-->>C: Error "Email or Password is incorrect"
        else Correct
            US->>JS: generateToken(user)
            JS-->>US: signed JWT
            US-->>C: {status, token, tokenType, id, email, roles}
        end
    end
```

## 3. Protected request flow (JwtInterceptor gate)

```mermaid
flowchart LR
    Req([Incoming HTTP request]) --> P{Path starts with /api/**?}

    P -- No --> Pub[Controller runs - no auth<br/>e.g. /cashier, /user]
    P -- Yes --> Excl{Excluded path?<br/>/api/auth/login, /api/auth/register,<br/>/swagger-ui/**, /v3/api-docs/**}
    Excl -- Yes --> Pub

    Excl -- No --> Hdr{Authorization: Bearer header present?}
    Hdr -- No --> Rej[reject - write JSON<br/>status:Error, HTTP 200]
    Hdr -- Yes --> Val{Token valid & not expired?<br/>JwtService.extractAllClaims}
    Val -- No --> Rej
    Val -- Yes --> Attach[Set request attribute 'claims']
    Attach --> Ctrl[Controller processes request<br/>e.g. Product, Table, Category, Orders, Me]
    Ctrl --> Resp([JSON response map - HTTP 200])
```

## 4. Checkout / order placement flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client (cashier frontend)
    participant I as JwtInterceptor
    participant OC as OrderController
    participant OS as OrderService
    participant OM as OrderMapper
    participant TR as TableRepository
    participant PR as ProductRepository
    participant OR as OrderRepository
    participant JT as JdbcTemplate

    Note over C,JT: POST /api/orders {table_id, cashier_id, queue_no, payment_method, items[]}
    C->>I: request + Bearer token
    I->>I: validate JWT (rejects if missing/invalid)
    I->>OC: forward
    OC->>OS: create(OrderRequestDTO)
    OS->>OM: toEntity(dto)
    OM->>TR: resolveTable(table_id)
    OM->>PR: resolve each product by product_id
    OM->>OM: compute lineTotal per item + subtotal (server-side, never from client)
    OM-->>OS: Order entity with OrderDetails
    OS->>OR: save(order) — cascades OrderDetails to tb_order_details
    OR-->>OS: saved order
    OS->>OM: toResponseDTO(saved)
    OM->>JT: SELECT fullname FROM tb_cashiers WHERE id = ?
    OM-->>OS: OrderResponseDTO (with table_name, cashier_name, items)
    OS-->>OC: {message, data}
    OC-->>C: JSON response (HTTP 200)

    Note over C,JT: GET /api/orders/{id} — read single order<br/>PUT - replaces all items & recalculates<br/>DELETE - removes order
```

## 5. Product / category management flow (reference layered pattern)

```mermaid
flowchart TD
    A([Client sends request]) --> B{Which resource?}

    B -- "/api/products" --> C[ProductController<br/>JPA + DTO + Mapper]
    C --> C1[ProductMapper toEntity<br/>resolves category_id via CategoryRepository]
    C1 --> C2{category exists?}
    C2 -- No --> C3[Error: EntityNotFoundException message]
    C2 -- Yes --> C4[ProductRepository CRUD]
    C4 --> C5[ProductMapper toResponseDTO<br/>flat fields, no lazy entity leak]
    C5 --> C6[Response map]

    B -- "/api/category" --> D[CategoryController<br/>JdbcTemplate + BeanPropertyRowMapper]
    D --> D1[Direct SQL on tb_categories]
    D1 --> C6

    B -- "/api/table" --> E[TableController<br/>Spring Data JPA - entity direct, no DTO]
    E --> E1[TableRepository CRUD on tb_table]
    E1 --> C6

    B -- "/cashier" --> F[CashiersController<br/>JdbcTemplate + raw Map body]
    F --> F1[Direct SQL on tb_cashiers - no entity]
    F1 --> C6

    B -- "/api/me" --> G[MeController<br/>reads Bearer token claims]
    G --> G1[UserService.me - email from subject -> UserRepository]
    G1 --> C6

    B -- "/api/orders" --> H[OrderController<br/>Service + DTO + Mapper + JPA]
    H --> H1[OrderService -> OrderMapper -> OrderRepository]
    H1 --> C6
```

## 6. Data model relations

```mermaid
erDiagram
    tb_categories ||--o{ tb_products : "category_id"
    tb_products ||--o{ tb_order_details : "product_id"
    tb_table ||--o{ tb_orders : "table_id (nullable)"
    tb_orders ||--o{ tb_order_details : "order_id"
    tb_orders }o--o| tb_cashiers : "cashier_id (by id, no FK)"

    tb_categories {
        bigint id PK
        varchar category_name UK
    }
    tb_products {
        bigint id PK
        varchar product_name
        bigint category_id FK
        decimal price
    }
    tb_table {
        bigint id PK
        varchar table_name
        enum status "AVAILABLE|OCCUPIED"
    }
    tb_orders {
        bigint id PK
        bigint table_id FK
        bigint cashier_id
        int queue_no
        datetime time_in
        datetime time_out
        varchar payment_method
        decimal subtotal
    }
    tb_order_details {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        int qty
        decimal unit_price
        decimal discount_percent
        decimal total
    }
    tb_cashiers {
        bigint id PK
        varchar fullname
        varchar phone
        varchar username
    }
    tb_users {
        bigint id PK
        varchar email UK
        varchar password "BCrypt hash"
        varchar roles
    }
```

> Note: `tb_cashiers` and `tb_order_details` are not managed by Hibernate DDL — `tb_cashiers` must be created manually, and `tb_order_details` is created via JPA cascade from `tb_orders`.
