(ns aoc.y2026.d05-test
  (:require [aoc.util :as u]
            [aoc.y2026.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2026 5 "example"))

(def input (u/input 2026 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 4268
                      input 18798))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 35332647
                      input 41088027))
