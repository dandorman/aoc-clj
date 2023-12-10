(ns aoc.y2023.d06-test
  (:require [aoc.util :as u]
            [aoc.y2023.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 6 "example"))

(def input (u/input 2023 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 288
                      input 4403592))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 71503
                      input 38017587))
