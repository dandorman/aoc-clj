(ns aoc.y2024.d06-test
  (:require [aoc.util :as u]
            [aoc.y2024.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def example-input (u/input 2024 6 "example"))

(def input (u/input 2024 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 41
                      input 4988))

(deftest part-2-test
  (is (= 6 (part-2 example-input))))

(deftest ^:slow part-2-test-frd
  (is (= 1697 (part-2 input))))
