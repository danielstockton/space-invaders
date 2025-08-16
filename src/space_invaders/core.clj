(ns space-invaders.core
  (:require
   [clj-commons.ansi :as ansi]
   [clojure.string :as str]
   [space-invaders.constant :as constant]))

;; Initial plan
;; - Create a function to diff one block with another and return a percentage
;; - Pass each invader in turn over the radar sample, and record where the difference
;;   is less than 10%
;; - Print the radar sample, with those locations colored red.

(defn compare-rows
  [row1 row2]
  (reduce + (mapv (fn [cell1 cell2]
                    (if (= cell1 cell2) 1 0))
                  row1 row2)))

(defn calculate-diff [rows-block1 rows-block2]
  (let [matches (reduce + (mapv compare-rows rows-block1 rows-block2))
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

(def detection-threshold 75.0)
(def min-block-size 5)

(defn valid-block? [block]
  (and (>= (count block) min-block-size)
       (>= (count (first block)) min-block-size)))

(defn extract-block
  "Extracts a block from the radar sample at the given position."
  [invader radar-sample row-offset col-offset]
  (let [invader-height (count invader)
        rows           (take invader-height (drop row-offset radar-sample))]
    (mapv (fn [row]
            (let [row-len (count row)]
              (if (< col-offset row-len)
                (subs row col-offset)
                "")))
          rows)))

(comment
  (extract-block constant/invader1 constant/radar-sample
                 (dec (count constant/radar-sample))
                 (dec (count (first constant/radar-sample))))
  (count (extract-block constant/invader1 constant/radar-sample 1 0)))

(defn detect-invader-at-position
  "Detects an invader at a given position in the radar sample."
  [invader radar-sample row-offset col-offset]
  (let [block (extract-block invader radar-sample row-offset col-offset)
        score (diff-blocks invader block)]
    (when (and (>= score detection-threshold)
               (valid-block? block))
      {:row     row-offset
       :col     col-offset
       :invader invader
       :block   block})))

(defn gather-detections
  "Looks for all the known invaders in the radar sample
   and records the locations where the certainty is more than a certain threshold."
  [known-invaders radar-sample]
  (let [radar-height (count radar-sample)
        radar-width  (apply max (map count radar-sample))]
    (->> known-invaders
         (mapcat (fn [invader]
                   (for [row-offset (range radar-height)
                         col-offset (range radar-width)]
                     (detect-invader-at-position invader radar-sample row-offset col-offset))))
         (remove nil?))))

(comment
  (gather-detections [["-oo-" "o-o-"]] ["-oo-----" "o-o-----"]))

(defn gather-red-cells
  "Given some detection data, return a set of row/col pairs that
   should be colored red."
  [detections]
  (->> detections
       (mapcat (fn [{:keys [row col invader block]}]
                 (for [i (range (count block))
                       j (range (min (count (first invader)) (count (first block))))]
                   [(+ row i) (+ col j)])))
       (set)))

(defn color-radar-sample
  "Colors the radar sample with the detections."
  [radar-sample red-cells]
  (map-indexed (fn [row-idx row]
                 (apply str
                        (map-indexed (fn [col-idx cell]
                                       (if (red-cells [row-idx col-idx])
                                         (ansi/compose [:red cell])
                                         cell))
                                     row)))
               radar-sample))

(defn detect-invaders [known-invaders radar-sample]
  (let [detections (gather-detections known-invaders radar-sample)
        red-cells  (gather-red-cells detections)]
    (color-radar-sample radar-sample red-cells)))

(defn pretty-print-radar-sample [radar-sample]
  (println (str/join "\n" radar-sample)))

(defn -main []
  (pretty-print-radar-sample (detect-invaders constant/known-invaders constant/radar-sample)))