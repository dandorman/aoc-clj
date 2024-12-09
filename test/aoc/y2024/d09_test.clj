(ns aoc.y2024.d09-test
  (:require [aoc.util :as u]
            [aoc.y2024.d09 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def example-input (u/input 2024 9 "example"))

(def input (u/input 2024 9))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 1928
                      input 6519155389266))

(deftest part-2-test
  (is (= 2858 (part-2 example-input))))

(deftest ^:slow part-2-test-frd
  (is (= 6547228115826 (part-2 input))))
