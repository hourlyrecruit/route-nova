# Route Nova – Secrets Management

- Never commit secrets. .env gitignored. .env.example committed with dummy values.
- Local: .env file.
- CI: repository secrets.
- Production: cloud secret manager (AWS Secrets Manager / GCP Secret Manager / Vault).
- JWT private key only in User Service.
- Rotate keys periodically; support multiple active keys via key_id.
- Webhook secrets per environment.
