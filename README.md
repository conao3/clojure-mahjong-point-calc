<p align="center"><img src="docs/assets/banner.png" alt="mahjong-point-calc: Calculate Riichi Mahjong hand scores by finding yaku and points" width="880"></p>

<p align="center"><strong>Calculate Riichi Mahjong hand scores by finding yaku and points</strong></p>

<p align="center"><a href="https://github.com/conao3/clojure-mahjong-point-calc/actions/workflows/ci.yml"><img src="https://github.com/conao3/clojure-mahjong-point-calc/actions/workflows/ci.yml/badge.svg?branch=master" alt="CI"></a> <a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-mahjong-point-calc" alt="License"></a> <a href="https://github.com/conao3/clojure-mahjong-point-calc/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-mahjong-point-calc?style=flat" alt="GitHub stars"></a></p>

<p align="center"><a href="#features">Features</a> | <a href="#getting-started">Getting Started</a> | <a href="#usage">Usage</a> | <a href="#license">License</a></p>

<h1>mahjong-point-calc</h1>

A Clojure toolkit for analyzing Japanese Mahjong (Riichi Mahjong) hands. It finds winning shapes and structural waits and provides predicates for individual yaku (winning patterns).

## Features

- Hand parsing and tile representation
- Offline analysis of winning shapes and waits, including seven pairs and thirteen orphans
- Individual yaku predicates including:
  - Basic patterns: Toitoi, Sanankou, Suuankou
  - Full-hand patterns: Tanyao, Pinfu, Honitsu, Chinitsu, Chanta, Junchan
  - Adjacent patterns: Iipeikou, Ryanpeikou, Sanshoku Doujun, Sanshoku Doukou, Ikkitsuukan
  - Honor patterns: Shousangen, Daisangen, Shousuushii, Daisuushii
  - Special patterns: Honroutou, Chinroutou, Tsuuiisou, Ryuuiisou, Chuurenpoutou
- Schema validation with Malli
- Native binary compilation via GraalVM

## Requirements

- Clojure 1.12+
- Java 11+
- GraalVM (for native compilation)

## Getting Started

Clone the repository and start a REPL:

```bash
make repl
```

Run tests:

```bash
make test
```

## Building

Create an uberjar:

```bash
make uber
```

Compile to native binary:

```bash
make native
```

## Usage

Analyze a 14-tile hand to see every winning shape, or a 13-tile hand to see
which tiles would complete it. The command prints EDN, a text format for
Clojure data:

```bash
clojure -M -m mahjong-point-calc.mahjong-point-calc analyze 23m456p789s11122z
# {:waits [:1m :4m]}

java -jar target/mahjong-point-calc-standalone.jar analyze 1122m3344p5566s77z
# {:shapes [{:type :chiitoitsu, :pairs [:1m :2m :3p :4p :5s :6s :7z]}]}
```

Use `m`, `p`, `s` for the numbered suits (1–9) and `z` for honors (1–7).
Quote the whole hand if you include whitespace between groups. The analyzer
rejects malformed notation, incorrect hand sizes, and more than four copies
of a tile. Invalid input and unknown commands exit with status 2. A valid hand
with no matching result returns an empty vector under `:waits` or `:shapes`.

In Clojure, combine `mahjong-point-calc.logic/parse-tiles` with
`mahjong-point-calc.analysis/winning-tiles` or `winning-shapes`. Standard
shapes report their pair, triplet tiles, and sequence starts. Seven-pairs shapes
report all seven pairs, and thirteen-orphans shapes report the duplicate tile.
This is shape analysis only: it does not account for called melds or kans,
red fives, other visible tiles, furiten, yaku eligibility, or point totals.

Start the server:

```bash
java -jar target/mahjong-point-calc-standalone.jar serve
```

Or with the native binary:

```bash
./target/mahjong-point-calc serve
```

## Development

Lint the codebase:

```bash
make lint
```

Fetch lint configurations:

```bash
make fetch-lint-config
```

## License

Apache License 2.0
