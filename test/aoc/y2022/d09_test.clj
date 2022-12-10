(ns aoc.y2022.d09-test
  (:require [aoc.util :as u]
            [aoc.y2022.d09 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input-1 (u/input 2022 9 "example1"))
(def example-input-2 (u/input 2022 9 "example2"))

(def input (u/input 2022 9))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input-1 13
                      input 5883))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input-1 1
                      example-input-2 36
                      input 2367))
