# AGENTS.md

Follow these tenets for all work in this repository:

1. **No code comments.** Write clear, self-explanatory code instead of adding comments.
2. **No hand-written documentation.** Do not create markdown or manual documentation files. Instead, use established documentation generation tooling (such as Swagger/OpenAPI).  The ONE exception to this is for files suffixed with _PLAN.md - those are temporary and ignored by git.  You can update the README.md targeted for HUMAN readers, no em-dashes, don't tell us what the project isn't. 
3. **Idiomatic code.** Always follow idiomatic patterns, conventions, and standard practices for the programming language in use.
4. **Prefer established packages.** Use well-established, reputable libraries and SDKs rather than hand-rolling integrations (such as AWS or GCP clients).
5. **Minimal shell scripting.** Use shell scripting sparingly.
6. **Type-safe compiled SQL.** When incorporating SQL or a database, write SQL that compiles to the target programming language (for example, `sqlc` for Go).
7. **Meaningful tests only.** Do not write trivial or meaningless tests. Tests should verify real behavior and important edge cases.
8. **Provide a `Makefile`.** Always include a `Makefile` with targets for building, running tests, and general project maintenance.
9. **Minimalist static marketing sites.** Any marketing websites must be minimalist and built with static HTML generation tools such as Hugo.
10. **Containerized local development.** Always provide `Dockerfile`s and a `docker-compose`/`podman-compose` setup so the project can be run locally in containers.
