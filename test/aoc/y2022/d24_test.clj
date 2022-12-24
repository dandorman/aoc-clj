(ns aoc.y2022.d24-test
  (:require [aoc.util :as u]
            [aoc.y2022.d24 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 24 "example2"))

(def input (u/input 2022 24))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 18
                      input 260))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 54
                      input 747))
