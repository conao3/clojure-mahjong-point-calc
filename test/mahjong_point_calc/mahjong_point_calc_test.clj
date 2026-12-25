(ns mahjong-point-calc.mahjong-point-calc-test
  (:require
   [clojure.edn :as edn]
   [clojure.string :as str]
   [clojure.test :as t]
   [mahjong-point-calc.mahjong-point-calc :as c.mahjong-point-calc]))

(t/deftest add-test
  (t/testing "Adding 2 positive numbers"
    (t/is (= 3 (c.mahjong-point-calc/add 1 2)))))

(t/deftest analyze-command-test
  (t/is (= {:waits [:1m :4m]}
           (edn/read-string
            (with-out-str (c.mahjong-point-calc/-main "analyze" "23m456p789s11122z")))))
  (t/is (= {:shapes [{:pair :5z :kotsu [] :shuntsu [:1m :1m :4p :7s] :type :standard}]}
           (edn/read-string
            (with-out-str (c.mahjong-point-calc/-main "analyze" "112233m456p789s55z")))))
  (doseq [[args expected] [[[] "Usage: analyze <tiles>"]
                           [["13m" "1p"] "Usage: analyze <tiles>"]
                           [["1m"] "Expected 13 or 14 tiles"]
                           [["3m4"] "Missing suit"]]]
    (let [err (java.io.StringWriter.)]
      (binding [*err* err]
        (t/is (= 2 (apply c.mahjong-point-calc/cmd-analyze args))))
      (t/is (str/includes? (str err) expected)))))

(t/deftest run-status-test
  (doseq [[args status expected-err] [[[] 0 "Available commands:"]
                                      [["help"] 0 "Available commands:"]
                                      [["analyze" "3m4"] 2 "Missing suit"]
                                      [["bogus"] 2 "`bogus' is not a recognized command."]
                                      [[""] 2 "`' is not a recognized command."]]]
    (t/testing (pr-str args)
      (let [err (java.io.StringWriter.)]
        (binding [*err* err]
          (t/is (= status (apply c.mahjong-point-calc/run args))))
        (t/is (str/includes? (str err) expected-err)))))
  (with-out-str
    (t/is (= 0 (c.mahjong-point-calc/run "analyze" "23m456p789s11122z")))))
