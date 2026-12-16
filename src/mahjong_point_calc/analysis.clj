(ns mahjong-point-calc.analysis
  (:require [mahjong-point-calc.logic :as logic]
            [mahjong-point-calc.schema :as schema]))

(def ^:private all-tiles (subvec schema/tile 1))
(def ^:private tile-set (set all-tiles))
(def ^:private orphans #{:1m :9m :1p :9p :1s :9s :1z :2z :3z :4z :5z :6z :7z})

(defn- validate-tiles
  [tiles expected-count]
  (when-not (and (sequential? tiles) (= expected-count (bounded-count (inc expected-count) tiles)))
    (throw (ex-info (str "Expected " expected-count " tiles") {:expected-count expected-count})))
  (doseq [[tile n] (frequencies tiles)]
    (when-not (tile-set tile)
      (throw (ex-info (str "Unknown tile: " (pr-str tile)) {:tile tile})))
    (when (> n 4)
      (throw (ex-info (str "More than four copies of " (name tile)) {:tile tile :copies n}))))
  (vec tiles))

(defn- shapes
  [tiles]
  (let [counts (frequencies tiles)
        standard (mapv #(assoc % :type :standard) (logic/hand-composition tiles))]
    (cond-> standard
      (and (= (count counts) 7) (every? #(= % 2) (vals counts)))
      (conj {:type :chiitoitsu :pairs (vec (filter counts all-tiles))})

      (= orphans (set (keys counts)))
      (conj {:type :kokushi-musou
             :pair (some #(when (= 2 (get counts %)) %) all-tiles)}))))

(defn winning-shapes
  "Return all standard, seven-pairs and thirteen-orphans shapes for 14 tiles.
  Return an empty vector for a valid tile collection that cannot win.
  Invalid tiles, counts or hand sizes throw ExceptionInfo."
  [tiles]
  (shapes (validate-tiles tiles 14)))

(defn winning-tiles
  "Return the tiles, in suit and rank order, that complete a shape from 13 tiles.
  Excludes fifth copies; does not account for other visible tiles, yaku or furiten."
  [tiles]
  (let [tiles (validate-tiles tiles 13)
        counts (frequencies tiles)]
    (filterv #(and (< (get counts % 0) 4)
                   (seq (shapes (conj tiles %))))
             all-tiles)))
