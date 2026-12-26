# CI execution time

## One measured opportunity

The Test job in `.github/workflows/ci.yml` caches the Nix store by flake lock. The Clojure CLI resolves Maven Central and Clojars dependencies separately. Cache only `~/.m2/repository` by runner OS and the hash of `deps.edn`. Keep settings outside the cache.

In Codex Cloud, `time clojure -Sforce -P -M:dev:test` took 7.014 s with an empty Maven repository (86 download messages) and 2.368 s with the same repository populated (8.9 MiB). Both resolutions succeeded using the VM proxy. Forced classpath resolution excludes reuse of the CLI classpath cache. The gross difference is **4.646 s per hit** for this pair. The net saving depends on cache transfer time and runner network speed. Queue wait is excluded. No hosted runner measurement is available here.

## Other checks

- The job invokes Nix separately for lint and test. Neither builds the native executable. No Cargo, forced serial builds, duplicate build steps or explicit tool compilation appear. Nix is unavailable in this VM, so shell startup savings are unmeasured.
- PR concurrency cancellation and a job timeout are absent. They can cap obsolete or stalled work. No savings are attributed to either for a completed run.
- All three action references use release tags and match the entries in `actions.lock`. The cache proposal is documentation only pending runner timing. No workflow or lock update is required.
