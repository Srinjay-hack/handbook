# Continuous integration

This repository tests all nine Maven sample projects on Java 17, 21 and 25 with GitHub Actions. The examples use `--release 17` or Spring Boot's `java.version=17`; Java 17 is therefore the **minimum source/bytecode target** for these sample projects. Running the same bytecode on 21 and 25 is a runtime compatibility check, not a claim that every snippet elsewhere in the handbook works on Java 17 (modern-feature snippets in Chapter 07 have higher version requirements).

- Workflow: [Java Maven CI](.github/workflows/maven-ci.yml)
- Builds: ch08-spring-boot, ch09-transactions-jpa, ch10-reliability-lab, ch11-java-coding, ch12-system-design, ch13-hld-order-invoice, ch14-dsa, ch15-design-patterns, ch16-spring-boot-deep-dive
- Trigger: pushes to main and PRs changing `examples/**` or the workflow; manually through `workflow_dispatch`
- Jobs: 9 projects × 3 JDK versions = 27 isolated test jobs; Maven `verify` includes compilation, Surefire JUnit tests and packaging.
- Failure evidence: Surefire XML/text reports uploaded for all jobs, including failures.

## Run locally

```bash
for project in ch08-spring-boot ch09-transactions-jpa ch10-reliability-lab ch11-java-coding ch12-system-design ch13-hld-order-invoice ch14-dsa ch15-design-patterns ch16-spring-boot-deep-dive; do
  mvn -B -ntp -f "examples/$project/pom.xml" verify || exit 1
done
```

The CI checks only the actual Maven projects. It does not compile every independent snippet in markdown, run PostgreSQL/Kafka/Artemis integration tests, or validate Java 25 preview syntax. Those require separate harnesses and services.

**Build status** is established only by a GitHub Actions run (not by publishing this workflow). The workflow uses GitHub-hosted runners and needs Actions enabled for the repository. Current status: [Actions tab](https://github.com/Srinjay-hack/handbook/actions/workflows/maven-ci.yml).
