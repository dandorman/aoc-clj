(ns aoc.y2026.d06-test
  (:require [aoc.util :as u]
            [aoc.y2026.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2026 6 "example"))

(def input (u/input 2026 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 6
                      input 603))

(deftest part-2-test
  (are [input coords id output] (= output (part-2 input coords id))
                                example-input {"1" [11 20] "2" [10 22] "3" [12 20]} "7" "12,22"
                                input {"1" [47 30] "2" [29 59] "3" [56 35]} "2026" "27,45"))
