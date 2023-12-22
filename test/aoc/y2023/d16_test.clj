(ns aoc.y2023.d16-test
  (:require [aoc.util :as u]
            [aoc.y2023.d16 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 16 "example"))

(def input (u/input 2023 16))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 46
                      input 7979))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 51
                      input 8437))
