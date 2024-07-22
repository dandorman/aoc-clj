(ns aoc.y2019.d06-test
  (:require [aoc.util :as u]
            [aoc.y2019.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example1-input (u/input 2019 6 "example1"))
(def example2-input (u/input 2019 6 "example2"))

(def input (u/input 2019 6))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example1-input 42
                      input 241064))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example2-input 4
                      input 418))
