# Searchable Java SDE II Handbook Website

The site uses **Material for MkDocs** and deploys through GitHub Pages. The original 486 question answers, chapters, HLD diagrams and Java examples remain the single source of truth.

## Features

- Built-in full-text search, highlighted results and searchable questions.
- [My Study Progress](https://srinjay-hack.github.io/handbook/study-progress/): per-question **Not Started / In Progress / Completed**, topic and overall progress, last-question resume, JSON backup and restore.
- Optional [secure account setup](AUTH_SETUP.md): Supabase email magic-link authentication and per-user PostgreSQL RLS; cross-device syncing is disabled until configured by the owner.
- Navigation through 16 chapters and 15 HLD systems.
- Rendering of Mermaid architecture, sequence, ER and failure/state diagrams (60 in HLD alone).
- Responsive layout, light/dark themes, syntax highlighting and code-copy tools.
- GitHub source/edit links, descriptive titles, sitemap and Java project reading guides.
- Validation on pull requests and continuous deployment of changes to `main`.

## Local development

```bash
python -m pip install -r site/requirements.txt
python site/prepare_docs.py
mkdocs build --strict
mkdocs serve
```

MkDocs will display the local preview URL, normally `http://127.0.0.1:8000/handbook/`.

The build creates `.site-docs` and `.site-out` locally, and these are ignored by git.

## GitHub Pages setup

1. Open [Settings → Pages](https://github.com/Srinjay-hack/handbook/settings/pages).
2. Under **Build and deployment → Source**, select **GitHub Actions**.
3. Check [Publish Handbook Website](https://github.com/Srinjay-hack/handbook/actions/workflows/publish-site.yml). If the first deployment was blocked while Pages was disabled, re-run it from the Actions interface.
4. After **deploy** succeeds, the expected address is `https://srinjay-hack.github.io/handbook/`. It is a destination configured in `mkdocs.yml`, not confirmation that hosting is active.
5. Optionally set the actual live URL in GitHub repository About → Website after verifying it loads.

The build can succeed even when Pages deployment is blocked by repository settings or environment restrictions. The connected app can edit GitHub files and check Actions results, but cannot necessarily change Settings → Pages.

## Architecture

```mermaid
flowchart LR
  Markdown[GitHub Markdown + Java examples] --> Stage[prepare_docs.py]
  Stage --> MkDocs[MkDocs Material + search index]
  MkDocs --> Artifact[Pages artifact]
  Artifact --> Deploy[GitHub Actions deploy-pages]
  Deploy --> Public[GitHub Pages website]
```

No personal access token or custom secret is needed: the build has read-only repository permissions, while the deploy job has `pages: write` and `id-token: write`.

## Caveats

Material Mermaid diagrams render client-side; the browser must load the renderer. The static site contains educational design assumptions and sample code, not production credentials or private invoice data. Use actual deployed URL to configure any custom domain and Search Console.
