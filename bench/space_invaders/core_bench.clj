(ns space-invaders.core-bench
  (:require
   [criterium.core :as criterium]
   [space-invaders.constant :as constant]
   [space-invaders.core :as core]))

(defn -main []
  (println "Benchmarking detect-invaders.")
  (criterium/quick-bench (core/detect-invaders constant/known-invaders constant/radar-sample)))