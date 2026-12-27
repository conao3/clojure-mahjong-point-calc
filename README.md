<p align="center"><img src="docs/assets/banner.png" alt="mahjong-point-calc: Calculate Riichi Mahjong hand scores by finding yaku and points" width="880"></p>
<p align="center"><strong>Calculate Riichi Mahjong hand scores by finding yaku and points</strong></p>
<p align="center"><a href="https://github.com/conao3/clojure-mahjong-point-calc/actions/workflows/ci.yml"><img src="https://github.com/conao3/clojure-mahjong-point-calc/actions/workflows/ci.yml/badge.svg?branch=master" alt="CI"></a> <a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-mahjong-point-calc" alt="License"></a> <a href="https://github.com/conao3/clojure-mahjong-point-calc/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-mahjong-point-calc?style=flat" alt="GitHub stars"></a></p>
<p align="center"><a href="#quick-start">Quick Start</a> | <a href="#example">Example</a> | <a href="#capabilities">Capabilities</a> | <a href="#current-scope">Current Scope</a> | <a href="#license">License</a></p>

Enumerating valid melds, pair decompositions, and winning waits for Riichi Mahjong hands requires careful backtracking over tile counts. `mahjong-point-calc` is a Clojure Riichi Mahjong hand analyzer with both a CLI (`analyze`) and an HTTP API server (`serve`).

## Quick Start

Clone the repository and analyze a hand from the command line or launch the HTTP server:

```bash
git clone https://github.com/conao3/clojure-mahjong-point-calc.git
cd clojure-mahjong-point-calc

# Analyze a 13-tile tenpai hand or 14-tile complete hand
clojure -M -m conao3.mahjong-point-calc analyze "123m456p789s1122z"

# Start the HTTP API server
clojure -M -m conao3.mahjong-point-calc serve
```

## Example

Passing 13 tiles returns an EDN map with `:waits`, while 14 tiles returns decomposed winning `:shapes`:

```edn
;; 13-tile hand output
{:waits [...]}

;; 14-tile hand output
{:shapes [...]}
```

## Capabilities

- **CLI analysis (`analyze <hand>`)**: Computes `:waits` for 13-tile hands and `:shapes` for 14-tile hands, including standard four-meld-plus-pair shapes, chiitoitsu (seven pairs), and thirteen orphans (kokushi musou).
- **Yaku predicates**: Includes Clojure predicates for evaluating yaku conditions over decomposed shapes.
- **HTTP API (`serve`)**: Exposes hand analysis over HTTP built with http-kit, Component, and Malli validation.

## Current Scope

Current functionality covers closed-hand shape analysis and yaku predicates. Open melds, kans, red fives (aka-dora), furiten detection, and full fu/han point totals are outside the current implementation.

## License

Apache-2.0. See [LICENSE](LICENSE) for details. Copyright (c) conao3.
