# GitHub Repository Discoverability & SEO Checklist

This project is a **Java SDE II interview handbook** with 263 authored Q&As across 12 chapters. This document records concrete discovery improvements and identifies metadata that cannot be edited through the current connected GitHub file tools.

## Repository About metadata (set in GitHub UI)

**Suggested description (copy into About → Description):**

> Java SDE 2 interview handbook: 263 questions and answers on Core Java, Spring Boot, Kafka, concurrency, JVM, SQL, LLD and system design.

**Suggested repository topics** (accurate to the existing chapters; use 8–12 rather than stuffing unrelated tags):

`java`, `java-interview-questions`, `spring-boot`, `spring-boot-interview`, `sde2`, `system-design`, `low-level-design`, `multithreading`, `kafka`, `microservices`, `data-structures`, `interview-preparation`.

GitHub admins can add these under the repository's **About** gear → **Topics**. Avoid a generic homepage URL unless you publish an actual public landing page. The repository's name `handbook` is generic; **renaming it is not essential**, would change URLs, and should be evaluated separately.

## User-focused search phrases

These are content themes, not an invitation to repeat keywords artificially:

| Search need | Best page |
| --- | --- |
| Java SDE 2 interview questions and answers | [README](README.md), [question checklist](QUESTIONS.md) |
| Java Collections / HashMap internals interview | [Chapter 03](chapters/03-java-collections-internals.md) |
| Java multithreading and Java Memory Model questions | [Chapter 05](chapters/05-java-concurrency-memory-model.md) |
| JVM garbage collection and performance interview | [Chapter 06](chapters/06-jvm-gc-performance.md) |
| Spring Boot interview questions for 3–5 years | [Chapter 08](chapters/08-spring-core-spring-boot.md) |
| Spring transactions, Hibernate and SQL interview | [Chapter 09](chapters/09-transactions-jpa-sql.md) |
| Kafka and microservices interview questions | [Chapter 10](chapters/10-messaging-distributed-security.md) |
| Java coding output questions / Java Streams | [Chapters 11](chapters/11-java-coding-output-drills.md) and [04](chapters/04-java-functional-programming-streams.md) |
| LLD design patterns and system design interview | [Chapter 12](chapters/12-low-level-system-design.md) |

## Improvements implemented

- Descriptive root H1 and natural-language opening that states audience, topics and content.
- A chapter directory with 12 descriptive anchors, question ranges and real destinations.
- Learning-path section for SDE II preparation, including hands-on Maven/JUnit projects.
- A short FAQ addressing version ranges, roles, Spring Boot/Kafka and source provenance.
- Direct links to CI, runnable examples, roadmap, primary standards and documentation.

## What GitHub Markdown does **not** control

GitHub controls the page's HTML `<title>`, canonical URL, rendered metadata and much of the social preview. Raw `<meta name="description">` or schema.org JSON-LD embedded in README Markdown is **not** a reliable way to customize GitHub's rendered document. Avoid adding speculative SEO meta tags to the README.

To control page-level meta description, sitemap.xml, robots, structured data and search-console ownership, publish a **separate public documentation site** using GitHub Pages/Jekyll or another static site generator. That would be a separate deployment with a real site URL; don't add a guessed sitemap URL before deployment.

## Measurement (not guaranteed rankings)

1. GitHub **About** gear: add accurate description/topics. GitHub docs: [classifying repository with topics](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/classifying-your-repository-with-topics).
2. Confirm repository is **public** and chapter links render on GitHub.
3. Check Google/Bing with the full repository URL or `site:github.com/Srinjay-hack/handbook`; absence in a search result is **not** definitive proof of non-indexing.
4. If a separate GitHub Pages site is deployed, verify domain in Google Search Console and submit its actual sitemap; use URL Inspection to determine indexing status.
5. Record monthly **GitHub traffic insights** (views, clones, referrers) and, for a verified docs site, Search Console impressions, queries and clicks. Google SEO does not guarantee traffic, indexing or ranking.
6. Prioritize content quality: fix incorrect answers, test code, add external references, maintain internal navigation and link from legitimate related projects or personal portfolio. Do not buy links or overstuff the README with keywords.

## Official references
- [Google Search Central SEO Starter Guide](https://developers.google.com/search/docs/fundamentals/seo-starter-guide)
- [Google Search Central: helpful, people-first content](https://developers.google.com/search/docs/fundamentals/creating-helpful-content)
- [GitHub Docs: classifying repository with topics](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/classifying-your-repository-with-topics)
