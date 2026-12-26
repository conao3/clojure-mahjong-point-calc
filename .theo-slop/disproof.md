# Independent disproof

Reviewed `dd61f3f144e60a04499e27008d34ec36cd7d0689`.

## Audit findings

6 survived, 5 disproved and 2 vetoed. Disproved includes proposed changes that failed the evidence threshold. The two supplemental leads are counted separately.

make test passed 52 tests and 2360 assertions. The ten baseline runs are Stage 1 evidence. Independent probes used winning-shapes on parsed hands and supplied the winning tile to the standard shape.

Runtime ns-publics names matched all 81 entries across 12 namespaces. Preserve every public Var, signature, Malli annotation and require path. External consumers cannot be excluded.

No victim sleeps or fixed test delays were found. Keep the server's Long/MAX_VALUE sleep at mahjong_point_calc.clj:31. It keeps cmd-serve alive until shutdown.

### S1 Edge wait detection (survived)

`logic.clj:212-217`

Pair equality cannot identify an edge wait. (is-penchan :5m :5m) returned :5m even for a pair completion. Winning 3m on 12m with pair 5m gives nil, just like winning 3m on 45m. No test or production caller resolves that ambiguity. Keep the public two-tile contract intact. A correct classification needs sequence context.

### S2 Chanta accepts hands without honors or sequences (survived)

`yaku.clj:120-125`

The README offers individual yaku predicates. No scorer filters overlaps. Both positive Chanta examples at yaku_test.clj:105-116 have honors and a sequence. On 123999m78999p111s winning 1m, chanta? and junchan? both returned true despite no honor. On 999m99p111s111555z winning 9p, chanta? and honroutou? both returned true despite no sequence. Standalone Chanta requires both.

### S3 Junchan accepts all triplets (survived)

`yaku.clj:127-132`

999m11199p111999s winning 9p returned true for junchan? and chinroutou?. This is a legal all-terminal hand. The empty shuntsu passes every? but Junchan requires at least one sequence. The positive test at yaku_test.clj:156 has two. Using 9p avoids the absent 1m in the Chinroutou fixture.

### S4 Concealment is assumed (survived)

`yaku.clj:56-66`

Contract gap only. Even assuming a closed hand as documented, 11122m333p555s777z winning 7z returned true for suuankou?. With 456s replacing 555s, sanankou? returned true. In each case ron completes a triplet and leaves one too few concealed triplets, while tsumo qualifies. Neither method nor exposure is checked. Document the caller's responsibility to verify concealment. Preserve existing maps and arities. The CLI reports shapes and waits only.

### S5 Impossible concealed triplet examples (survived)

`test/yaku_test.clj:23-42`

At yaku_test.clj:23-42 the extra Sanankou positive expands to 17 tiles. Both extra positives and the two-triplet negative combine 44s with 444s and lack 7p. The loose map schema accepts these impossible hands. Preserve the two, three and four triplet boundaries with legal hands and a pair win. The assertions still test counts.

### S6 Arithmetic scaffold (vetoed)

`mahjong_point_calc.clj:13-14`

add is a public two-argument Var. Its only repository caller, add-test at mahjong_point_calc_test.clj:8-10, checks 1 + 2 and can fail. No evidence rules out external callers. Keep both.

### S7 Inactive scoring scaffold (survived)

`logic.clj:219-231`

Only the commented get-all-available-mentsu form at logic.clj:219-222 is dead. It defines no Var and references nonexistent schema/hand. Exclude calc from cleanup. Its zero-argument nil behavior is public and its comments describe intended scoring steps. cmd-analyze uses analysis directly.

### S8 Empty namespace (vetoed)

`core.clj:1`

Requiring mahjong-point-calc.core succeeded with zero public Vars. Removing the file would break that require for downstream code. The build artifact name alone does not establish usage and an empty in-tree caller search cannot establish safety.

### S9 Redundant update description (disproved)

`logic.clj:148-150`

The three adjacent lines explain how consuming the lowest remaining rank removes sequences. Deleting two lines has no demonstrated correctness or runtime benefit and separates the operation from its rationale.

### S10 Repeated sequence extraction (disproved)

`logic.clj:159-198`

Successful candidates do repeat sequence extraction. Failed candidates stop at filter second. logic_test.clj:70-97 checks the separate public results and analysis_test.clj checks reconstruction. No measured gain justifies restructuring lazy enumeration and ordering. The index benchmark changes a different operation.

### S11 Nine gates pattern (disproved)

`yaku.clj:162-214`

The shared nine-rank pattern is real, but the minimum counts and exact extra winning tile have different semantics. yaku_test.clj:190-232 covers the wrong win and all nine correct wins. No divergent pattern or measured benefit supports extraction.

### S12 Three-suit rank matching (disproved)

`yaku.clj:228-248`

Sequence starts range from 1 to 7 and triplets from 1 to 9. Both exclude honors correctly. yaku_test.clj:134-149 exercises both meld types. Parameterizing this short traversal has no demonstrated win.

### S13 Suit and tile collection (disproved)

`yaku.clj:101-118,134-155`

Honitsu requires honors and Chinitsu excludes them. The no-sequence predicates apply different terminal and honor rules. Their small common traversals show no defect or measured benefit from a helper. See yaku_test.clj:81-104 and 162-179.

## Supplemental leads

### 10wh (survived)

The four parsed hands in 10wh.md produced identical wait vectors. I replaced the raw map candidate in memory with (fn [x] (or (lookup x) (original x))). The fallback matters because uninstrumented tile-inxes on :8z returns {:type 3, :number 7} while the map returns nil. Retain the public function and validation. This measures only repeated winning-tiles queries on those hands.

OpenJDK 21.0.13, Clojure 1.12.8, 128 MiB heap, no dev instrumentation. Follow 10wh.md with six warmup pairs and 16 measured pairs, alternating AB and BA starting with AB in each phase. Each sample has 80 queries. The geometric mean of A/B was 1.884x. The approximate lower 95% endpoint was 1.752x using paired log ratios and t(15) = 2.13145. One JVM limits generalization. Raw pairs in disproof.json are ordered original, candidate in nanoseconds.

### ci-wins (disproved)

ci.yml caches Nix and invokes distinct lint and test targets. The local forced Maven resolution pair omits restore and save costs. No hosted net speedup is established. Cancellation and timeout limits do not accelerate completed jobs. All three action tags match actions.lock. No workflow or lock change is warranted.
