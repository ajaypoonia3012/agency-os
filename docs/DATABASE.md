# Database Schema & Storage Design

AgencyOS relies entirely on a local Room database to maintain its offline-first data model. To secure user data, sensitive text columns (like credentials and API keys) are encrypted via AES before storage using Room type converters.

## Entities Overview

```mermaid
erDiagram
    COMPANY ||--o{ USER : contains
    COMPANY ||--o{ CLIENT : manages
    CLIENT ||--o{ LEAD : converts_from
    CLIENT ||--o{ PROJECT : has
    CLIENT ||--o{ INVOICE : billed_to
    PROJECT ||--o{ TASK : contains
    PROJECT ||--o{ CONTRACT : binds
    INVOICE ||--o{ INVOICE_ITEM : contains
    INVOICE ||--o{ PAYMENT : collects
    USER ||--o{ AUDIT_LOG : triggers
```

### 1. `companies`
Represents different agency branches or entities.
- `id` (Long, PK)
- `name` (String)
- `logo_path` (String)
- `phone` (String)
- `email` (String)
- `address` (String)
- `gst_number` (String)
- `website` (String)
- `bank_name` (String)
- `bank_account_number` (String)
- `bank_ifsc` (String)
- `upi_id` (String)
- `invoice_prefix` (String)
- `brand_colors_json` (String)
- `terms_and_conditions` (String)

### 2. `users`
Supports unlimited multi-user login.
- `id` (Long, PK)
- `company_id` (Long, FK)
- `username` (String, Unique)
- `password_hash` (String)
- `role` (String: SUPER_ADMIN, ADMIN, SALES, ACCOUNTS, PM)
- `display_name` (String)
- `is_active` (Boolean)

### 3. `clients` & `leads`
CRM details.
- `id` (Long, PK)
- `company_id` (Long, FK)
- `name` (String)
- `company_name` (String)
- `email` (String)
- `phone` (String)
- `address` (String)
- `status` (String: LEAD, ACTIVE, INACTIVE)

### 4. `projects` & `tasks`
Delivery tracking.
- `id` (Long, PK)
- `client_id` (Long, FK)
- `title` (String)
- `description` (String)
- `status` (String)
- `start_date` (Long)
- `end_date` (Long)

### 5. `invoices`, `invoice_items` & `payments`
Billing engine.
- `id` (Long, PK)
- `company_id` (Long, FK)
- `client_id` (Long, FK)
- `invoice_number` (String, Unique)
- `date` (Long)
- `due_date` (Long)
- `discount_amount` (Double)
- `tax_rate` (Double)
- `grand_total` (Double)
- `balance_due` (Double)
- `status` (String: DRAFT, SENT, PAID, PARTIALLY_PAID, OVERDUE)

### 6. `credentials`
Encrypted credentials vault.
- `id` (Long, PK)
- `client_id` (Long, FK)
- `service_name` (String)
- `username` (String)
- `encrypted_password` (String) - *AES Encrypted*
- `encrypted_api_key` (String) - *AES Encrypted*
- `notes` (String)

## Security & Encryption
For tables containing sensitive details (such as the `credentials` table), we will use an encryption wrapper built on the Android Keystore. Standard database queries will remain fast as only sensitive columns are encrypted using Room `@TypeConverter` mappings.
