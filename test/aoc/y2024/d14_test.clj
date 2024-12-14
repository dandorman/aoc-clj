(ns aoc.y2024.d14-test
  (:require [aoc.util :as u]
            [aoc.y2024.d14 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def example-input (u/input 2024 14 "example"))

(def input (u/input 2024 14))

(deftest part-1-test
  (are [input dims output] (= output (part-1 input dims))
                           example-input {:height 7 :width 11} 12
                           input {:height 103 :width 101} 226548000))

(deftest part-2-test
  (is (= 7753 (part-2 input {:height 103 :width 101}))))
