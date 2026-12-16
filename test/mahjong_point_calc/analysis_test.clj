(ns mahjong-point-calc.analysis-test
  (:require [clojure.test :as t]
            [mahjong-point-calc.analysis :as analysis]
            [mahjong-point-calc.logic :as logic]
            [mahjong-point-calc.yaku :as yaku]))

(t/deftest winning-shapes-test
  (t/is (= [{:type :chiitoitsu :pairs [:1m :2m :3p :4p :5s :6s :7z]}]
           (analysis/winning-shapes (logic/parse-tiles "1122m3344p5566s77z"))))
  (t/is (= [{:type :kokushi-musou :pair :1m}]
           (analysis/winning-shapes (logic/parse-tiles "119m19p19s1234567z"))))
  (t/is (= [] (analysis/winning-shapes (logic/parse-tiles "147m258p369s12345z"))))
  (t/is (not-any? #(= :chiitoitsu (:type %))
                  (analysis/winning-shapes (logic/parse-tiles "111122m3344p5566s"))))
  (let [tiles (logic/parse-tiles "11223344556677m")
        shapes (analysis/winning-shapes tiles)]
    (t/is (= #{:standard :chiitoitsu} (set (map :type shapes))))
    (t/is (= shapes (analysis/winning-shapes (reverse tiles))))
    (t/is (= (count shapes) (count (distinct shapes))))
    (doseq [{:keys [pair kotsu shuntsu]} (filter #(= :standard (:type %)) shapes)]
      (t/is (= (frequencies tiles)
               (frequencies (concat [pair pair]
                                    (mapcat #(repeat 3 %) kotsu)
                                    (mapcat yaku/expand-shuntsu shuntsu))))))))

(t/deftest winning-tiles-test
  (t/is (= [:1m :4m] (analysis/winning-tiles (logic/parse-tiles "23m456p789s11122z"))))
  (t/is (= [:7z] (analysis/winning-tiles (logic/parse-tiles "1122m3344p5566s7z"))))
  (t/is (= [:7z] (analysis/winning-tiles (logic/parse-tiles "119m19p19s123456z"))))
  (t/is (= [:1m :9m :1p :9p :1s :9s :1z :2z :3z :4z :5z :6z :7z]
           (analysis/winning-tiles (logic/parse-tiles "19m19p19s1234567z"))))
  (t/is (= [] (analysis/winning-tiles (logic/parse-tiles "1111m222p333s444z"))))
  (t/is (= [] (analysis/winning-tiles (logic/parse-tiles "147m258p369s1234z")))))

(t/deftest invalid-hand-test
  (let [tiles (logic/parse-tiles "23m456p789s11122z")]
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"Expected 14 tiles"
                            (analysis/winning-shapes tiles)))
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"Expected 13 tiles"
                            (analysis/winning-tiles (conj tiles :1m))))
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"Expected 13 tiles"
                            (analysis/winning-tiles (repeat :1m))))
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"Unknown tile: :8z"
                            (analysis/winning-shapes (conj tiles :8z)))))
  (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"More than four copies of 1m"
                          (analysis/winning-shapes (logic/parse-tiles "11111m222p333s444z")))))
