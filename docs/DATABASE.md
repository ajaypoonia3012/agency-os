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

### 4. `projects` & `tasks` (Upgraded)
- **`projects`**:
  - Adds financial tracking: `estimated_cost`, `actual_cost`, `estimated_revenue`, `actual_revenue`, `profit`, `margin`, `currency`, `tax_rate`, `discount`, `budget_remaining`.
  - Adds recurrence support: `is_recurring`, `recurrence_interval`, `recurrence_end_date`, `last_recurred_at`.
- **`tasks`**:
  - Adds time tracking fields: `estimated_hours`, `actual_hours`, `is_timer_running`, `timer_started_at`, `billable_hours`, `non_billable_hours`, `started_at`, `stopped_at`, `completed_at`.

### 5. `project_files`
Replaces generic deliverables. Stores categorized file attachments.
- `id` (Long, PK)
- `project_id` (Long, FK)
- `task_id` (Long, FK, Nullable)
- `name` (String)
- `file_uri` (String)
- `category` (String: LOGO, DESIGN, SOURCE_CODE, APK, AAB, INVOICE, CONTRACT, etc.)
- `file_size` (Long)
- `uploaded_at` (Long)
- `is_client_visible` (Boolean)

### 6. `credentials` (Upgraded)
Linked to `credential_types` instead of raw strings.
- `id` (Long, PK)
- `project_id` (Long, FK)
- `credential_type_id` (Long, FK)
- `label` (String)
- `encrypted_username` (String)
- `encrypted_password` (String)
- `encrypted_notes` (String, Nullable)

### 7. New Workspace Tables
- **`project_templates`**, **`project_template_milestones`**, **`project_template_tasks`**, & **`project_template_checklists`**: Holds reusable project template blueprints.
- **`time_logs`**: Tracks timers and hours against tasks.
- **`task_dependencies`**: Maps predecessor-successor task IDs.
- **`workflow_rules`**: Extensible trigger-condition-action workflow rules.
- **`credential_types`**: Stores standard and custom master credential types (e.g. FTP, SSH, Shopify).

### 8. Billing & Finance Tables (Phase 5)
- **`quotations`** & **`quotation_items`**: Handles client quotations, estimates, approvals, and conversions.
- **`invoices`** & **`invoice_items`**: Main invoicing ledger containing line items, discount configurations, and CGST/SGST/IGST breakdown columns.
- **`payments`** & **`payment_allocations`**: Tracks partial and complete invoice payment records.
- **`receipts`**: Holds ESC/POS print-ready details for 58mm/80mm receipt printing.
- **`sequences`**: Configurable document sequence keys for generation rules.
- **`financial_ledgers`**: General ledger posting records for overall dashboard tracking.

### 9. Service & Package Catalog Tables (Phase 5)
- **`service_categories`**: Service catalog grouping (e.g., SEO, Development).
- **`services`**: Normalized master services table containing default price, taxes, and timeline metrics.
- **`packages`**, **`package_items`**, & **`package_pricings`**: Grouped bundle plans mapped to services for standardized client pitching.

## Security & Encryption
For tables containing sensitive details (such as the `credentials` table), we will use an encryption wrapper built on the Android Keystore. Standard database queries will remain fast as only sensitive columns are encrypted in the repository using the `:core:security` package before insertion.
