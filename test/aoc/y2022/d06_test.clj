(ns aoc.y2022.d06-test
  (:require [aoc.util :as u]
            [aoc.y2022.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example1 (u/input 2022 6 "example1"))
(def example2 (u/input 2022 6 "example2"))
(def example3 (u/input 2022 6 "example3"))
(def example4 (u/input 2022 6 "example4"))
(def example5 (u/input 2022 6 "example5"))

(def input (u/input 2022 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example1 7
                      example2 5
                      example3 6
                      example4 10
                      example5 11
                      input 1929))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example1 19
                      example2 23
                      example3 23
                      example4 29
                      example5 26
                      input 3298))
