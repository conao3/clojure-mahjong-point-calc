(ns mahjong-point-calc.logic
  (:require
   [mahjong-point-calc.schema :as c.schema]
   [mahjong-point-calc.util :as c.util]
   [malli.experimental :as mx]))

(def tile-types
  [{:char \m :value c.schema/tile-type-manzu}
   {:char \p :value c.schema/tile-type-pinzu}
   {:char \s :value c.schema/tile-type-souzu}
   {:char \z :value c.schema/tile-type-jihai}])

(def number-types
  [{:char \1 :value 1}
   {:char \2 :value 2}
   {:char \3 :value 3}
   {:char \4 :value 4}
   {:char \5 :value 5}
   {:char \6 :value 6}
   {:char \7 :value 7}
   {:char \8 :value 8}
   {:char \9 :value 9}])

(mx/defn inx->tile :- c.schema/tile
  [t :- :int
   n :- :int]
  (keyword (str (inc n) (-> (nth tile-types t) :char))))

(mx/defn tile-info :- [:map
                       [:type c.schema/tile-type]
                       [:number :int]]
  [tile :- c.schema/tile]
  (let [[n t] (name tile)]
    {:type (-> (c.util/find-value tile-types :char t) :value)
     :number (-> (c.util/find-value number-types :char n) :value)}))

(defn- compute-tile-inxes [tile]
  (let [[n t] (name tile)]
    {:type (-> (c.util/find-value-index tile-types :char t) first)
     :number (-> (c.util/find-value-index number-types :char n) first)}))

(def ^:private tile-indices
  (let [tiles (rest c.schema/tile)]
    (zipmap tiles (map compute-tile-inxes tiles))))

(mx/defn tile-inxes :- [:map
                        [:type :int]
                        [:number :int]]
  [tile :- c.schema/tile]
  (or (tile-indices tile) (compute-tile-inxes tile)))

(mx/defn sort-tiles :- [:seqable c.schema/tile]
  [tiles :- [:seqable c.schema/tile]]
  (let [type-order {c.schema/tile-type-manzu 0
                    c.schema/tile-type-pinzu 1
                    c.schema/tile-type-souzu 2
                    c.schema/tile-type-jihai 3}]
    (->> tiles
         (sort-by #(let [info (tile-info %)]
                     [(type-order (:type info)) (:number info)])))))

(defn- invalid-notation
  [notation offset message]
  (throw (ex-info (str message " (character " (inc offset) ")")
                  {:notation notation :offset offset})))

(mx/defn parse-tiles :- [:seqable c.schema/tile]
  "Parse compact tile groups such as \"123m 456p 77z\". Whitespace may
  separate groups. Malformed notation throws ExceptionInfo."
  [inpt :- :string]
  (loop [result []
         digits []
         chars (seq inpt)
         offset 0]
    (if-let [cur (first chars)]
      (cond
        (#{\1 \2 \3 \4 \5 \6 \7 \8 \9} cur)
        (recur result (conj digits cur) (next chars) (inc offset))

        (#{\m \p \s \z} cur)
        (do
          (when (empty? digits)
            (invalid-notation inpt offset "A suit must follow one or more tile numbers"))
          (when (and (= cur \z) (some #{\8 \9} digits))
            (invalid-notation inpt offset "Honor tiles must be numbered 1 through 7"))
          (recur (into result (map #(keyword (str % cur))) digits)
                 [] (next chars) (inc offset)))

        (Character/isWhitespace (char cur))
        (if (empty? digits)
          (recur result [] (next chars) (inc offset))
          (invalid-notation inpt offset "A suit must follow the tile numbers"))

        :else
        (invalid-notation inpt offset (str "Invalid tile notation: " (pr-str cur))))
      (if (empty? digits)
        result
        (invalid-notation inpt offset "Missing suit after the tile numbers")))))

(def tile-counts `[:tuple ~@(repeat 9 :int)])

(mx/defn tiles->matrix :- `[:tuple ~@(repeat 4 tile-counts)]
  [tiles :- [:seqable c.schema/tile]]
  (->> tiles
       (reduce (fn [acc val]
                 (let [inxes (tile-inxes val)]
                   (update-in acc ((juxt :type :number) inxes) inc)))
               (vec (repeat 4 (vec (repeat 9 0)))))))

(mx/defn matrix->tiles :- [:seqable c.schema/tile]
  [matrix :- `[:tuple ~@(repeat 4 tile-counts)]]
  (for [[i counts] (map-indexed vector matrix)
        [j count] (map-indexed vector counts)
        _ (range count)]
    (inx->tile i j)))

(defn- meldable-suit?
  "For each rank, consume triplets and carry its remaining tiles into sequences."
  [counts]
  (loop [counts counts
         j 0]
    (if (< j 7)
      (let [n (get counts j)]
        (when-not (neg? n)
          (let [sequences (mod n 3)]
            (recur (-> counts
                       (update (inc j) - sequences)
                       (update (+ j 2) - sequences))
                   (inc j)))))
      (every? #(and (not (neg? %)) (zero? (mod % 3)))
              (subvec counts 7)))))

(mx/defn get-available-pair :- [:seqable c.schema/tile]
  [tiles :- [:seqable c.schema/tile]]
  (let [matrix (tiles->matrix tiles)]
    (for [[tile n] (frequencies tiles)
          :when (>= n 2)
          :let [{:keys [type number]} (tile-inxes tile)
                remaining (update-in matrix [type number] - 2)]
          :when (and (every? meldable-suit? (subvec remaining 0 3))
                     (every? #(zero? (mod % 3)) (peek remaining)))]
      tile)))

(mx/defn get-available-shuntsu :- [:maybe [:seqable c.schema/tile]]
  [tiles :- [:seqable c.schema/tile]]
  (-> tiles
      tiles->matrix
      ((fn [matrix]
         (->> (for [i (range 3) j (range 7)] [i j])
              (reduce (fn [[acc mat] [i j]]
                        (let [cnt (get-in mat [i j])]
                          [(cond-> acc
                             (pos? cnt) (into (repeat cnt (inx->tile i j))))
                           (cond-> mat
                             ;; まず対象の牌を0にする
                             ;; その数を次と次の次の牌から引く
                             ;; 順子を抜き出す操作に相当する
                             (pos? cnt) (-> (assoc-in [i j] 0)
                                            (update-in [i (inc j)] - cnt)
                                            (update-in [i (inc (inc j))] - cnt)))]))
                      [[] matrix]))))
      ((fn [[shuntsu matrix]]
         (when (->> matrix (every? (partial every? zero?)))
           shuntsu)))))

(mx/defn get-available-kotsu :- [:seqable [:seqable c.schema/tile]]
  [tiles :- [:seqable c.schema/tile]]
  (->> tiles
       frequencies
       (keep (fn [[k v]] (when (<= 3 v) [k (quot v 3)])))
       (mapcat (fn [[k n]] (repeat n k)))
       sort-tiles
       c.util/power-set
       distinct
       (map (fn [candidate-lst]
              [candidate-lst
               (->> candidate-lst
                    (reduce
                     (fn [acc val]
                       (-> acc (update-in ((juxt :type :number) (tile-inxes val)) - 3)))
                     (tiles->matrix tiles))
                    matrix->tiles
                    get-available-shuntsu)]))
       (filter second)
       (map first)))

(mx/defn hand-composition :- [:seqable
                              [:map
                               [:pair c.schema/tile]
                               [:kotsu [:seqable c.schema/tile]]
                               [:shuntsu [:seqable c.schema/tile]]]]
  [tiles :- [:seqable c.schema/tile]]
  (for [pair (-> tiles get-available-pair sort-tiles)
        :let [tiles (-> tiles
                        tiles->matrix
                        (update-in ((juxt :type :number) (tile-inxes pair)) - 2)
                        matrix->tiles)]
        kotsu (-> tiles get-available-kotsu)
        :let [tiles (->> kotsu
                         (reduce (fn [acc val]
                                   (-> acc
                                       (update-in ((juxt :type :number) (tile-inxes val)) - 3)))
                                 (-> tiles tiles->matrix))
                         matrix->tiles)]]
    {:pair pair :kotsu kotsu :shuntsu (-> tiles get-available-shuntsu)}))

(mx/defn is-kanchan :- [:maybe c.schema/tile]
  [win-tile :- c.schema/tile
   shuntsu-start-tiles :- [:seqable c.schema/tile]]
  (->> shuntsu-start-tiles
       (some (fn [s]
               (when (= (-> win-tile
                            tile-inxes
                            (select-keys [:type :number])
                            (update :number dec))
                        (-> s tile-inxes (select-keys [:type :number])))
                 s)))))

(mx/defn is-penchan :- [:maybe c.schema/tile]
  "Legacy pair match. A match does not establish an edge wait.
  Check the completed sequence for a 3 added to 12 or a 7 added to 89."
  [win-tile :- c.schema/tile
   pair-tile :- c.schema/tile]
  (when (= (-> win-tile tile-inxes (select-keys [:type :number]))
           (-> pair-tile tile-inxes (select-keys [:type :number])))
    pair-tile))

(defn calc []
  ;; 成立可能な全ての面子構成を列挙する
  ;; それぞれに対し、以下の計算を行い、それぞれの面子構成での基本点を求める
  ;;   - 符の計算
  ;;   - 飜数の計算
  ;; 最大の基本点をその牌姿の基本点として採用する
  ;; 各自の負担点を計算する
  )
