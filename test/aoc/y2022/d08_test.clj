(ns aoc.y2022.d08-test
  (:require [aoc.util :as u]
            [aoc.y2022.d08 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 8 "example"))

(def input (u/input 2022 8))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 21
                      input 1818))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 8
                      input 368368))
