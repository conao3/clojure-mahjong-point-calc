(ns mahjong-point-calc.yaku-test
  (:require
   [clojure.test :as t]
   [mahjong-point-calc.yaku :as c.yaku]
   [mahjong-point-calc.logic :as c.logic]))

(t/deftest toitoi?-test
  (let [tiles (-> "111333m444z999s22s" c.logic/parse-tiles)
        win-tile :2s
        hand-composition {:pair :2s :kotsu [:1m :3m :9s :4z] :shuntsu []}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/toitoi? (assoc hand-composition :win-tile win-tile))))))

(t/deftest sanankou?-test
  (let [tiles (-> "333m777p222s123m44p" c.logic/parse-tiles)
        win-tile :4p
        hand-composition {:pair :4p :kotsu [:3m :7p :2s] :shuntsu [:1m]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/sanankou? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/sanankou? {:win-tile :7p
                                  :pair :7p
                                  :kotsu [:1m :4s :2z]
                                  :shuntsu [:2m]})))
  (t/is (false? (c.yaku/sanankou? {:win-tile :7p
                                   :pair :7p
                                   :kotsu [:1m :4s]
                                   :shuntsu [:2m :5s]}))))
(t/deftest suuankou?-test
  (let [tiles (-> "333m777p222s111z44p" c.logic/parse-tiles)
        win-tile :4p
        hand-composition {:pair :4p :kotsu [:3m :7p :2s :1z] :shuntsu []}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/suuankou? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/suuankou? {:win-tile :7p
                                  :pair :7p
                                  :kotsu [:1m :4s :2z :8p]
                                  :shuntsu []}))))
(t/deftest tanyao?-test
  (let [tiles (-> "345m555s333p678p22m" c.logic/parse-tiles)
        win-tile :2m
        hand-composition {:pair :2m :kotsu [:3p :5s] :shuntsu [:3m :6p]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/tanyao? (assoc hand-composition :win-tile win-tile)))))

  (let [tiles (-> "345m555s333z678p22m" c.logic/parse-tiles)
        win-tile :2m
        hand-composition {:pair :2m :kotsu [:5s :3z] :shuntsu [:3m :6p]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (false? (c.yaku/tanyao? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/tanyao? {:win-tile :5p
                                :pair :4s
                                :kotsu [:3m :5s]
                                :shuntsu [:3m :6p]})))
  (t/is (false? (c.yaku/tanyao? {:win-tile :1p
                                 :pair :4s
                                 :kotsu [:3m :5s]
                                 :shuntsu [:2m :1p]}))))
(t/deftest pinfu?-test
  (let [tiles (-> "345m456s789p234p11m" c.logic/parse-tiles)
        win-tile :2p
        hand-composition {:pair :1m :kotsu [] :shuntsu [:3m :2p :7p :4s]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/pinfu? (assoc hand-composition
                                       :win-tile win-tile
                                       :yakuhai? #{:1z :2z :3z :4z :5z :6z :7z})))))

  (t/is (true? (c.yaku/pinfu? {:win-tile :6p
                               :pair :4s
                               :kotsu []
                               :shuntsu [:2m :6p :3s :1m]
                               :yakuhai? #{:1z :2z :3z :4z :5z :6z :7z}}))))
(t/deftest honitsu?-test
  (let [tiles (-> "123m666m789m111z22z" c.logic/parse-tiles)
        win-tile :2z
        hand-composition {:pair :2z :kotsu [:6m :1z] :shuntsu [:1m :7m]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/honitsu? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/honitsu? {:win-tile :1m
                                 :pair :2m
                                 :kotsu [:3m :5z]
                                 :shuntsu [:4m :7m]}))))
(t/deftest chinitsu?-test
  (let [tiles (-> "111p456p567p789p22p" c.logic/parse-tiles)
        win-tile :9p
        hand-composition {:pair :2p :kotsu [:1p] :shuntsu [:4p :5p :7p]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/chinitsu? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/chinitsu? {:win-tile :1m
                                  :pair :2m
                                  :kotsu [:3m :9m]
                                  :shuntsu [:4m :7m]}))))
(t/deftest chanta?-test
  (t/is (false? (c.yaku/chanta? {:win-tile :1m :pair :9p
                                 :kotsu [:1s :9m] :shuntsu [:1m :7p]})))
  (t/is (false? (c.yaku/chanta? {:win-tile :9p :pair :9p
                                 :kotsu [:9m :1s :1z :5z] :shuntsu []})))
  (let [tiles (-> "123m789p999s11z666z" c.logic/parse-tiles)
        win-tile :6z
        hand-composition {:pair :1z :kotsu [:9s :6z] :shuntsu [:1m :7p]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/chanta? (assoc hand-composition :win-tile win-tile)))))

  (t/is (true? (c.yaku/chanta? {:win-tile :1m
                                :pair :9p
                                :kotsu [:1s :9m :5z]
                                :shuntsu [:1m]}))))

(t/deftest iipeikou?-test
  (t/is (true? (c.yaku/iipeikou? {:win-tile :1m
                                  :pair :2m
                                  :kotsu []
                                  :shuntsu [:1m :1m :4s :7p]}))))

(t/deftest ryanpeikou?-test
  (t/is (true? (c.yaku/ryanpeikou? {:win-tile :1m
                                    :pair :9s
                                    :kotsu []
                                    :shuntsu [:1m :1m :4s :4s]})))
  (t/is (false? (c.yaku/ryanpeikou? {:win-tile :1m
                                     :pair :9s
                                     :kotsu [:7p]
                                     :shuntsu [:1m :1m :4s]}))))

(t/deftest sanshoku-doujun?-test
  (t/is (true? (c.yaku/sanshoku-doujun? {:win-tile :1m
                                         :pair :2m
                                         :kotsu [:9m]
                                         :shuntsu [:1m :1s :1p]}))))

(t/deftest sanshoku-doukou?-test
  (t/is (true? (c.yaku/sanshoku-doukou? {:win-tile :1m
                                         :pair :9s
                                         :kotsu [:3m :3p :3s :7z]
                                         :shuntsu []})))
  (t/is (false? (c.yaku/sanshoku-doukou? {:win-tile :1m
                                          :pair :9s
                                          :kotsu [:3m :3p :5s]
                                          :shuntsu [:1m]}))))

(t/deftest ikkitsuukan?-test
  (t/is (true? (c.yaku/ikkitsuukan? {:win-tile :5s
                                     :pair :5s
                                     :kotsu [:9s]
                                     :shuntsu [:1m :4m :7m]}))))

(t/deftest junchan?-test
  (t/is (false? (c.yaku/junchan? {:win-tile :9p :pair :9p
                                  :kotsu [:9m :1p :1s :9s] :shuntsu []})))
  (t/is (true? (c.yaku/junchan? {:win-tile :1m
                                 :pair :9p
                                 :kotsu [:1s :9m]
                                 :shuntsu [:1m :7p]}))))

(t/deftest honroutou?-test
  (t/is (true? (c.yaku/honroutou? {:win-tile :1m
                                   :pair :9p
                                   :kotsu [:1s :9m :1z :5z]
                                   :shuntsu []}))))

(t/deftest chinroutou?-test
  (t/is (true? (c.yaku/chinroutou? {:win-tile :1m
                                    :pair :9p
                                    :kotsu [:1s :9m :1p :9s]
                                    :shuntsu []}))))

(t/deftest tsuuiisou?-test
  (t/is (true? (c.yaku/tsuuiisou? {:win-tile :1z
                                   :pair :2z
                                   :kotsu [:3z :5z :6z :7z]
                                   :shuntsu []}))))

(t/deftest ryuuiisou?-test
  (t/is (true? (c.yaku/ryuuiisou? {:win-tile :2s
                                   :pair :6z
                                   :kotsu [:3s :6s :8s]
                                   :shuntsu [:2s]})))
  (t/is (false? (c.yaku/ryuuiisou? {:win-tile :3s
                                    :pair :6z
                                    :kotsu [:2s :6s :8s]
                                    :shuntsu [:3s]}))))

(t/deftest chuurenpoutou?-test
  (let [tiles (-> "11122345678999m" c.logic/parse-tiles)
        win-tile :2m
        hand-composition {:pair :2m :kotsu [:1m :9m] :shuntsu [:3m :6m]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/chuurenpoutou? (assoc hand-composition :win-tile win-tile)))))
  (t/is (false? (c.yaku/chuurenpoutou? {:win-tile :5m
                                        :pair :5m
                                        :kotsu [:2m]
                                        :shuntsu [:3m]}))))

(t/deftest junsei-chuurenpoutou?-test
  (let [tiles (-> "11112345678999m" c.logic/parse-tiles)
        win-tile :1m
        hand-composition {:pair :9m :kotsu [:1m] :shuntsu [:1m :4m :7m]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (true? (c.yaku/junsei-chuurenpoutou? (assoc hand-composition :win-tile win-tile)))))
  (t/is (false? (c.yaku/junsei-chuurenpoutou? {:win-tile :5m
                                               :pair :5m
                                               :kotsu [:2m]
                                               :shuntsu [:3m]})))
  (let [tiles (-> "11123455678999m" c.logic/parse-tiles)
        win-tile :9m
        hand-composition {:pair :5m :kotsu [:1m :9m] :shuntsu [:2m :6m]}]
    (t/is (= (-> hand-composition vector)
             (-> tiles c.logic/hand-composition)))
    (t/is (false? (c.yaku/junsei-chuurenpoutou? (assoc hand-composition :win-tile win-tile)))))
  (t/is (false? (c.yaku/junsei-chuurenpoutou? {:win-tile :9m
                                               :pair :5m
                                               :kotsu [:1m]
                                               :shuntsu [:2m :5m :7m]}))))

(t/deftest junsei-chuurenpoutou?-any-win-tile-test
  (doseq [n (range 1 10)]
    (let [win-tile (keyword (str n "m"))
          compositions (-> (str "1112345678999" n "m") c.logic/parse-tiles c.logic/hand-composition)]
      (t/testing (str "win on " (name win-tile))
        (t/is (seq compositions))
        (doseq [composition compositions]
          (t/is (true? (c.yaku/junsei-chuurenpoutou? (assoc composition :win-tile win-tile))))
          (t/is (true? (c.yaku/chuurenpoutou? (assoc composition :win-tile win-tile)))))))))

(t/deftest shousuushii?-test
  (t/is (true? (c.yaku/shousuushii? {:win-tile :5m
                                     :pair :1z
                                     :kotsu [:2z :3z :4z]
                                     :shuntsu [:5m]}))))

(t/deftest daisuushii?-test
  (t/is (true? (c.yaku/daisuushii? {:win-tile :5m
                                    :pair :5m
                                    :kotsu [:1z :2z :3z :4z]
                                    :shuntsu []}))))

(t/deftest shousangen?-test
  (t/is (true? (c.yaku/shousangen? {:win-tile :1m
                                    :pair :5z
                                    :kotsu [:6z :7z :1m]
                                    :shuntsu [:2m]}))))

(t/deftest daisangen?-test
  (t/is (true? (c.yaku/daisangen? {:win-tile :1m
                                   :pair :1m
                                   :kotsu [:5z :6z :7z :2m]
                                   :shuntsu []}))))

(t/deftest pinfu-wait-test
  (let [composition {:pair :4z
                     :kotsu []
                     :shuntsu [:1m :4p :7s :5m]
                     :yakuhai? #{:1z :2z :3z :5z :6z :7z}}]
    (doseq [tile [:1m :4p :6p :9s]]
      (t/is (true? (c.yaku/pinfu? (assoc composition :win-tile tile))) (str tile)))
    (doseq [tile [:1p :2m :3m :5p :7s :4z]]
      (t/is (false? (c.yaku/pinfu? (assoc composition :win-tile tile))) (str tile)))
    (t/is (false? (c.yaku/pinfu? (assoc composition :win-tile :1m :pair :5z))))))

(t/deftest toitoi-and-ryanpeikou-regressions-test
  (let [composition {:win-tile :1m :pair :5p :kotsu [] :shuntsu [:1m :1m :1m :1m]}]
    (t/is (false? (c.yaku/toitoi? composition)))
    (t/is (true? (c.yaku/ryanpeikou? composition)))))

(defn- subsets-of-size
  [n coll]
  (cond
    (zero? n) [[]]
    (empty? coll) []
    :else (concat (map #(into [(first coll)] %) (subsets-of-size (dec n) (rest coll)))
                  (subsets-of-size n (rest coll)))))

(t/deftest honor-group-yaku-exhaustive-test
  (let [honors [:1z :2z :3z :4z :5z :6z :7z]
        winds #{:1z :2z :3z :4z}
        dragons #{:5z :6z :7z}]
    (doseq [honor-kotsu (mapcat #(subsets-of-size % honors) (range 5))
            pair (cons :9m (remove (set honor-kotsu) honors))
            :let [composition {:win-tile pair
                               :pair pair
                               :kotsu honor-kotsu
                               :shuntsu (vec (take (- 4 (count honor-kotsu)) [:1m :2p :3s :4p]))}
                  wind-kotsu (count (filter winds honor-kotsu))
                  dragon-kotsu (count (filter dragons honor-kotsu))]]
      (t/testing (pr-str composition)
        (t/is (= (and (= 3 wind-kotsu) (contains? winds pair))
                 (c.yaku/shousuushii? composition)))
        (t/is (= (= 4 wind-kotsu)
                 (c.yaku/daisuushii? composition)))
        (t/is (= (and (= 2 dragon-kotsu) (contains? dragons pair))
                 (c.yaku/shousangen? composition)))
        (t/is (= (= 3 dragon-kotsu)
                 (c.yaku/daisangen? composition)))))))

(t/deftest pinfu-wait-exhaustive-test
  (let [ryanmen-wins {1 #{1} 2 #{2 4} 3 #{3 5} 4 #{4 6} 5 #{5 7} 6 #{6 8} 7 #{9}}]
    (doseq [suit ["m" "p" "s"]
            [start wins] ryanmen-wins
            win (range 1 10)
            :let [start-tile (keyword (str start suit))
                  win-tile (keyword (str win suit))]]
      (t/is (= (contains? wins win)
               (c.yaku/pinfu? {:win-tile win-tile
                               :pair :4z
                               :kotsu []
                               :shuntsu (vec (repeat 4 start-tile))
                               :yakuhai? #{:5z :6z :7z}}))
            (str "sequence from " (name start-tile) ", win on " (name win-tile))))))
