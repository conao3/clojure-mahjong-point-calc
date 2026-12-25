(ns mahjong-point-calc.mahjong-point-calc
  (:gen-class)
  (:require
   [clojure.tools.logging :as log]
   [com.stuartsierra.component :as component]
   [mahjong-point-calc.analysis :as analysis]
   [mahjong-point-calc.logic :as logic]
   [mahjong-point-calc.system :as c.system]
   [mahjong-point-calc.logging :as c.logging]))

(declare commands)

(defn add [a b]
  (+ a b))

(defn eprintln [& args]
  (binding [*out* *err*]
    (apply println args)))

(defn cmd-serve
  "Start the Mahjong Point Calc server"
  [& _args]
  (let [system (-> (c.system/new-system)
                   component/start-system)]
    (-> (Runtime/getRuntime)
        (.addShutdownHook (Thread. (fn []
                                     (log/info "Shutdown signal received")
                                     (component/stop-system system)
                                     (log/info "Shutdown hook completed")))))
    (loop [_ nil]
      (recur (Thread/sleep Long/MAX_VALUE)))))

(defn cmd-analyze
  "List winning shapes (14 tiles) or waiting tiles (13 tiles): analyze <tiles>"
  [& args]
  (try
    (when-not (= 1 (count args))
      (throw (ex-info "Usage: analyze <tiles>" {})))
    (let [tiles (logic/parse-tiles (first args))
          result (case (count tiles)
                   13 {:waits (analysis/winning-tiles tiles)}
                   14 {:shapes (analysis/winning-shapes tiles)}
                   (throw (ex-info "Expected 13 or 14 tiles" {})))]
      (prn result)
      0)
    (catch clojure.lang.ExceptionInfo e
      (eprintln (.getMessage e))
      2)))

(defn cmd-help
  "Help"
  [& _args]
  (eprintln "Available commands:")
  (doseq [[k v] commands]
    (-> (format "  %s - %s" (name k) (:doc (meta v)))
        eprintln)))

(def commands {:analyze #'cmd-analyze
               :serve #'cmd-serve
               :help #'cmd-help})

(defn run
  "Run a CLI command and return its exit status."
  [& args]
  (if-let [command (get commands (keyword (first args)))]
    (or (apply command (rest args)) 0)
    (do
      (when (first args)
        (eprintln (format "`%s' is not a recognized command." (first args))))
      (cmd-help)
      (if (first args) 2 0))))

(defn -main [& args]
  (c.logging/init-logging)
  (let [status (apply run args)]
    (when-not (zero? status)
      (System/exit status))))
