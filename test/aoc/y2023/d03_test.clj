(ns aoc.y2023.d03-test
  (:require [aoc.util :as u]
            [aoc.y2023.d03 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 3 "example"))

(def input (u/input 2023 3))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 4361
                      input 521601))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 467835
                      input 80694070))
