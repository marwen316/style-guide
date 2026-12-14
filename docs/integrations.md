# Provider configuration
- OPENAI_API_KEY: server-side secret. OPENAI_MODEL: configurable vision-capable Responses API model.
- STYLEGUIDE_CATALOG_PATH: local JSON array exported from an authorized merchant feed. Fields: id, category (top/bottom/shoes), name, merchant, productUrl, imageUrl, price, currency (EUR), colors, styles. Only import verified products and refresh before use. Current adapter does not automatically fetch Awin or verify stock.
- STYLEGUIDE_TRENDS_PATH: local JSON document with source URLs, dates, season and palettes. No automatic trend ingestion yet.
- Photo analysis sends two images to OpenAI only after separate explicit consent. Review processor terms, retention, privacy notice and cost limits before enabling in production.
- No secrets or personal images in Git.
