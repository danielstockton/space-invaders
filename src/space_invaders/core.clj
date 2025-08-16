(ns space-invaders.core
  (:require
   [clojure.string :as str]
   [space-invaders.constant :as constant]))

;; Initial plan
;; - Create a function to diff one block with another and return a percentage
;; - Pass each invader in turn over the radar sample, and record where the difference
;;   is less than 10%
;; - Print the radar sample, with those locations colored red.

(defn calculate-diff [rows-block1 rows-block2]
  (let [matches (reduce + (mapv (fn [row1 row2]
                                  (reduce + (mapv (fn [cell1 cell2]
                                                    (if (= cell1 cell2) 1 0))
                                                  row1 row2)))
                                rows-block1 rows-block2))
        total   (* (count rows-block1) (count (first rows-block1)))]
    {:matches matches :total total}))

(defn diff-blocks
  "Calculate the difference between two blocks as a percentage.
   Don't assume the blocks are the same size."
  [block1 block2]
  (let [overlap-height  (min (count block1) (count block2))
        rows-block1     (take overlap-height block1)
        rows-block2     (take overlap-height block2)
        {:keys [matches
                total]} (calculate-diff rows-block1 rows-block2)]
    (if (zero? total)
      0.0
      (* 100.0 (/ matches total)))))

(comment
  (diff-blocks ["-o" "o-"] ["--" "-o"])
  (diff-blocks constant/invader1 constant/invader1))

(defn detect-invaders [known-invaders radar-sample]
  (println (str/join "\n" radar-sample)))

(defn -main []
  (detect-invaders constant/known-invaders constant/radar-sample))