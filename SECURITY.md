# Security Policy

## Reporting a vulnerability

Please do not open a public issue for a security problem. Use the
repository's private security advisory feature (GitLab: **Security > Vulnerability
Report / private disclosure**; GitHub mirror: **Security > Report a
vulnerability**), or contact the maintainer directly.

You will get an initial response within a few days.

## Scope

This project is a test automation framework for the public SauceDemo practice
site. There is no production system, no database, and no user data behind it.

## A note on credentials in this repository

`config.properties` contains `standard_user` / `secret_sauce`. These are the
publicly documented credentials of the SauceDemo practice application - they
are printed on the application's own login page and are not a secret.

Real credentials for any other environment must never be committed. Use the
precedence chain in `ConfigReader` (system property or `AUT_URL` /
`AUT_USERNAME` / `AUT_PASSWORD` environment variables) and inject them as CI
variables. Secret Detection runs in CI to catch accidents.
