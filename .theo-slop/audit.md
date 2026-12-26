# Stage 1 audit

Base `40290f401aa8d13911de610d0999be0e60e96737`

Full review of all 21 tracked Clojure files including 12 src, 5 test, 2 dev, build and the imported lint hook. API snapshot covers 81 public Vars from ns-publics across 12 src namespaces, including record constructors.

No unfailable test found. The exhaustive honor checks mirror production counting but compare independently computed expectations to real calls.

No fixed test sleeps or victim sleeps. Thread/sleep at mahjong_point_calc.clj:31 keeps the server alive until shutdown.

## 13 findings for independent verification

Locations are relative to `src/mahjong_point_calc/`. The `test/` prefix denotes `test/mahjong_point_calc/`. Public Vars may have external users.

### S1 Edge wait detection

`logic.clj:212-217` (bug)

(is-penchan :5m :5m) returns :5m. Completing a pair is tanki. Penchan needs a sequence completed by 3 after 12 or 7 before 89. The arguments lack sequence context. No production caller uses this helper.

### S2 Chanta accepts hands without honors or sequences

`yaku.clj:120-125` (bug)

Direct probes return true for the Junchan fixture (pair 9p, triplets 1s 9m, starts 1m 7p) and for Honroutou (pair 9p, triplets 1s 9m 1z 5z). Require both an honor and a sequence for standalone Chanta.

### S3 Junchan accepts all triplets

`yaku.clj:127-132` (bug)

With pair 9p, triplets 1s 9m 1p 9s and no sequences, both junchan? and chinroutou? return true. The empty sequence collection passes every?. Junchan requires a sequence.

### S4 Concealment is assumed

`yaku.clj:56-66` (contract)

sanankou? and suuankou? only count triplets. For 111m333p555s777z22m won on 7z, ron and tsumo have identical inputs but only tsumo qualifies for Suuankou. Establish caller preconditions or supply win method and open meld information before scoring.

### S5 Impossible concealed triplet examples

`test/yaku_test.clj:23-42` (fixture)

The second positive Sanankou example has five melds and five copies of 4s. The extra Suuankou example also uses 4s as both a triplet and pair. Neither contains the winning 7p. Preserve the count boundaries with legal fixtures.

### S6 Arithmetic scaffold

`mahjong_point_calc.clj:13-14` (wrapper)

add forwards to +. Its only in-tree caller is add-test at test/mahjong_point_calc_test.clj:8-10. The assertion can fail but covers no Mahjong behavior. Check external usage before removal.

### S7 Inactive scoring scaffold

`logic.clj:219-231` (dead code)

The commented get-all-available-mentsu stub references an undefined schema/hand. Public calc takes no arguments and returns nil. Neither is on the analyze path.

### S8 Empty namespace

`core.clj:1` (dead code)

The file declares a namespace with no Vars. No source requires it. Check external require compatibility.

### S9 Redundant update description

`logic.clj:148-150` (comment)

The first two lines restate zeroing a count and subtracting it from the next two ranks. The third explains the sequence extraction purpose.

### S10 Repeated sequence extraction

`logic.clj:159-198` (duplication)

get-available-kotsu subtracts triplets and computes sequences, then keeps only successful triplet lists. hand-composition subtracts those triplets again and recomputes the same sequences. A private helper could retain both results while preserving public output order.

### S11 Nine gates pattern

`yaku.clj:162-214` (duplication)

Both predicates expand the hand, count tiles, select one suit and construct identical 311111113 rank counts. Keep the minimum-count and exact winning-tile checks distinct.

### S12 Three-suit rank matching

`yaku.clj:228-248` (duplication)

Both predicates collect suit types for each rank and exclude honors. Only the meld collection and rank range differ.

### S13 Suit and tile collection

`yaku.clj:101-118,134-155` (duplication)

honitsu? and chinitsu? derive identical suit sets. honroutou?, chinroutou? and tsuuiisou? repeat the no-sequence guard and pair plus triplet traversal. Keep their terminal and honor rules separate.
