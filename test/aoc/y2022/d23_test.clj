(ns aoc.y2022.d23-test
  (:require [aoc.util :as u]
            [aoc.y2022.d23 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 23 "example1"))

(def input (u/input 2022 23))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 110
                      input 4049))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 20
                      input 1021))
