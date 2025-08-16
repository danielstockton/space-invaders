(ns space-invaders.core-test
  (:require
   [clojure.test :refer [deftest is]]
   [space-invaders.constant :as constant]
   [space-invaders.core :as core]))

(deftest test-diff-blocks
  (is (= (core/diff-blocks constant/invader1 constant/invader1) 100.0))
  (is (= (core/diff-blocks constant/invader1 []) 0.0))
  (is (= (core/diff-blocks constant/invader1
                           (mapv
                            (fn [row]
                              (vec (take 4 row)))
                            constant/invader1))
         50.0))
  (is (= (core/diff-blocks ["-o" "o-"] ["--" "-o"]) 25.0)))