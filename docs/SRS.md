# Software Requirements Specification (SRS)

## 1. Introduction
AgencyOS is an offline-first business suite designed for digital agencies. It provides capabilities to manage leads, projects, clients, credentials, hosting, and invoicing within a single Android application.

## 2. General Description

### 2.1 Product Perspective
- Completely offline, self-contained Android client.
- No reliance on Firebase, Supabase, or external server APIs for core operations.
- Dynamic branding engine allows any agency to customize the UI.

### 2.2 Roles and Permissions
The application supports five default roles:
- **Super Admin**: Full access to settings, databases, audit logs, and payments.
- **Admin**: Complete business management except root system actions.
- **Sales**: Access to CRM, leads, quotations, and estimates.
- **Accounts**: Access to invoices, payments, tax settings, and reports.
- **Project Manager**: Access to projects, tasks, milestones, and design assets.

## 3. System Features

### 3.1 Authentication & Security
- **PIN/Biometric Login**: Password entry option as a fallback.
- **Data Encryption**: Cryptographic keys managed via Android Keystore.
- **Audit Logs**: Logs for user actions (e.g. "Invoice Created", "Credentials Viewed").

### 3.2 Company Settings & Branding
- Customizable agency profiles.
- Dynamic color themes applied throughout the application based on database values.
- Custom terms, conditions, and payment details (UPI/Bank) embedded in PDFs.

### 3.3 CRM (Leads & Clients)
- Status-based client pipeline.
- Notes tracker.
- Next follow-up reminders.

### 3.4 Invoicing & Estimates
- Multi-currency, discount, coupon, and tax calculations.
- Signature capture for digital receipts.
- Direct export of standard invoices to PDF and thermal receipts (ESC/POS).

### 3.5 Credentials Vault
- Encrypted table storing client passwords, tokens, FTP links, and SSH keys.

## 4. Technical Constraints
- Minimum Android SDK: 26 (Android 8.0)
- Target Android SDK: 34 (Android 14) or 35
- Storage limit bounded only by local device storage space.
