(ns mahjong-point-calc.logic-test
  (:require
   [clojure.test :as t]
   [mahjong-point-calc.logic :as c.logic]
   [mahjong-point-calc.schema :as c.schema]
   [malli.core :as m]))

(t/deftest tile-info-test
  (t/is (= {:number 1
            :type c.schema/tile-type-manzu}
           (c.logic/tile-info :1m)))

  (t/is (= {:number 4
            :type c.schema/tile-type-jihai}
           (c.logic/tile-info :4z))))

(t/deftest sort-tiles-test
  (t/is (= [:5m :6m :6m :7m :2p :3p :4p :6p :6p :5s :6s :7s :1z :4z]
           (c.logic/sort-tiles [:5s :4z :3p :6p :6p :5m :1z :7m :2p :4p :6m :6m :7s :6s]))))

(t/deftest parse-tiles
  (t/is (= [:5m :2s :8m]
           (c.logic/parse-tiles "5m2s8m")))

  (t/is (= [:5m :2s :8m :1m :5m :1z]
           (c.logic/parse-tiles "5m2s815m1z"))))

(t/deftest tiles->matrix-test
  (t/is (= [[0 0 0 0 2 2 2 0 0]
            [0 1 1 1 0 2 0 0 0]
            [0 0 0 0 1 1 1 0 0]
            [0 0 0 0 0 0 0 0 0]]
           (-> "55677m23466p567s6m"
               c.logic/parse-tiles
               c.logic/tiles->matrix))))

(t/deftest matrix->tiles-test
  (t/is (= (-> "55677m23466p567s6m"
               c.logic/parse-tiles
               c.logic/sort-tiles)
           (-> [[0 0 0 0 2 2 2 0 0]
                [0 1 1 1 0 2 0 0 0]
                [0 0 0 0 1 1 1 0 0]
                [0 0 0 0 0 0 0 0 0]]
               c.logic/matrix->tiles
               c.logic/sort-tiles))))

(t/deftest get-available-pairs-test
  (t/is (= [:6p]
           (-> "55677m23466p567s6m"
               c.logic/parse-tiles
               c.logic/get-available-pair)))

  (t/is (= [:2m :5m]
           (-> "2234455m234s234p3m"
               c.logic/parse-tiles
               c.logic/get-available-pair
               c.logic/sort-tiles)))

  (t/is (= [:2s]
           (-> "111333m444z22999s"
               c.logic/parse-tiles
               c.logic/get-available-pair
               c.logic/sort-tiles))))

(t/deftest get-available-kotsu-test
  (t/is (= [[]]
           (-> "55677m234p567s6m"
               c.logic/parse-tiles
               c.logic/get-available-kotsu)))

  (t/is (= [[:5m :6m]]
           (-> "55677m234p567s6m555m666m"
               c.logic/parse-tiles
               c.logic/get-available-kotsu)))

  (t/is (= [[:5m :5m :6m]]
           (-> "55677m234p567s6m555m666m555m"
               c.logic/parse-tiles
               c.logic/get-available-kotsu)))

  (t/is (= [[:2p]]
           (-> "233444556m222p"
               c.logic/parse-tiles
               c.logic/get-available-kotsu))))

(t/deftest hand-composition-test
  (t/is (= [{:pair :6p :kotsu [] :shuntsu [:5m :5m :2p :5s]}]
           (-> "55677m23466p567s6m"
               c.logic/parse-tiles
               c.logic/hand-composition)))

  (t/is (= [{:pair :2m :kotsu [] :shuntsu [:3m :3m :2p :2s]}
            {:pair :5m :kotsu [] :shuntsu [:2m :2m :2p :2s]}]
           (-> "2234455m234s234p3m"
               c.logic/parse-tiles
               c.logic/hand-composition))))

(t/deftest parse-tiles-validation-test
  (t/is (= [:1m :2m :3m :4p :7z] (c.logic/parse-tiles " 123m  4p\t7z\n")))
  (t/is (= [] (c.logic/parse-tiles "")))
  (doseq [notation ["m" "123" "123m45" "0m" "8z" "9z" "12q" "12 m" "1m,2p"]]
    (t/testing (pr-str notation)
      (t/is (thrown? clojure.lang.ExceptionInfo (c.logic/parse-tiles notation)))))
  (t/is (= {:notation "1m2x" :offset 3}
           (try (c.logic/parse-tiles "1m2x")
                (catch clojure.lang.ExceptionInfo e (ex-data e))))))

(t/deftest pair-must-not-borrow-missing-tiles-test
  (t/is (empty? (c.logic/get-available-pair (c.logic/parse-tiles "699m11z")))))

(t/deftest repeated-sequences-test
  (t/is (= [:1m :1m :4p] (c.logic/get-available-shuntsu (c.logic/parse-tiles "112233m456p"))))
  (t/is (nil? (c.logic/get-available-shuntsu (c.logic/parse-tiles "11223m"))))
  (t/is (= [{:pair :5z :kotsu [] :shuntsu [:1m :1m :4p :7s]}]
           (c.logic/hand-composition (c.logic/parse-tiles "112233m456p789s55z")))))

(t/deftest winning-hand-schema-test
  (let [hand {:melds [[:1m :2m :3m] [:4p :5p :6p] [:7s :8s :9s] [:5z :5z :5z]]
              :pair [:1z :1z]
              :win-tile :1m}]
    (t/is (m/validate c.schema/win-hand hand))
    (t/is (not (m/validate c.schema/win-hand (dissoc hand :pair))))
    (t/is (not (m/validate c.schema/win-hand (assoc hand :win-tile :8z))))))
