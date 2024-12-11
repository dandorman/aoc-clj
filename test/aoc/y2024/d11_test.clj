(ns aoc.y2024.d11-test
  (:require [aoc.util :as u]
            [aoc.y2024.d11 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 11 "example"))

(def input (u/input 2024 11))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 55312
                      input 191690))
