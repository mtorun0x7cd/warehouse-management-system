# Security policy

## Scope

This repository is an archived academic project (TH Köln, Software-Praktikum, Summer 2019), retained for reference and portfolio purposes. It is **not under active development**, and no version receives functional or security updates. The application was written as a student exercise and predates any security review. It is intended to run only in a controlled local environment and must not be exposed to an untrusted network or operated against real data.

## What to report privately

- A secret, a credential or personal data committed to this repository by mistake, in a file or in the history.
- A weakness in the workflows under `.github/` or in the hook under `.githooks/` that could let someone change what this repository runs or publishes.

## How to report

Write to [info@mtorun0x7cd.com](mailto:info@mtorun0x7cd.com), naming the file, the problem and how to see it. The repository is archived and read-only, so a report goes by e-mail.

## Known limitations

Both persistence units in `src/WAWIDBModel/src/META-INF/persistence.xml` carry demo credentials (`root` / `wawipassword`), added for this repository in 2026 for a disposable local MySQL instance; the project itself used a database server of the university. The demo credentials are not secrets, and [`.gitleaks.toml`](.gitleaks.toml) documents the password as such. EclipseLink is configured with `drop-and-create-tables`, so each run drops and creates the tables when it first opens the database. The application performs no authentication: login is a user-ID lookup against the `kunde` table and the password field on the login form is never evaluated, so any user ID present in that table logs in as a customer. Do not reuse the demo credentials, expose the application to an untrusted network, or run it against a database whose contents must survive.

## What to expect

I will confirm receipt as soon as I have read your report. A fix is not guaranteed, because the project is archived.
