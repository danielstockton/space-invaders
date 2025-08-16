(ns space-invaders.core
  (:require
   [clojure.string :as str]
   [space-invaders.constant :as constant]))

;; Initial plan
;; - Create a function to diff one block with another and return a percentage
;; - Pass each invader in turn over the radar sample, and record where the difference
;;   is less than 10%
;; - Print the radar sample, with those locations colored red.

(defn detect-invaders [known-invaders radar-sample]
  (println (str/join "\n" radar-sample)))

(defn -main []
  (detect-invaders constant/known-invaders constant/radar-sample))